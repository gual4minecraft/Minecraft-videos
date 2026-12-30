package dev.sceneengine;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Makes every hit and explosion in a scene push its target like in normal play. The game works out the push itself (attack type,
 * knockback resistance, sprint hits, enchantments); the mixins KnockbackSeen and ExplosionPushSeen report it here, and this class makes sure
 * it is actually seen:
 *   - "NoAI" mobs: the game gives them the push but never moves them, so they're moved here with the game's own physics
 *   - anyone walked by !walkmob, !path or !loop: the walk lets go while they fly (walkmob goes on once they land; a
 *     path or loop is over for them, since going back to it would be a jump)
 * Logged when they come to rest: "<label>.landed" with "pushed" = how far they went.
 */
final class Knockback {
	private static final class Knock {
		final LivingEntity e; final Vec3 from; final int t0; final boolean floating;
		Knock(LivingEntity e, int t0, boolean floating) { this.e = e; from = e.position(); this.t0 = t0; this.floating = floating; }
	}

	private static final Map<UUID, Knock> FLYING = new HashMap<>();
	private static final Set<UUID> OFF_PATH = new HashSet<>();

	static void reset() { FLYING.clear(); OFF_PATH.clear(); }

	static boolean flying(Entity e) { return FLYING.containsKey(e.getUUID()); }

	static boolean offPath(Entity e) { return OFF_PATH.contains(e.getUUID()); }

	/** From the mixin, just before the push: a "NoAI" mob never moves, so the game doesn't know it stands on the ground,
	 *  and would leave out the little hop that a hit gives anyone standing. */
	static void before(LivingEntity e) {
		if (e.level() instanceof ServerLevel l && e instanceof Mob m && m.isNoAi() && !flying(e) && Director.sceneRunning()
				&& !e.isNoGravity() && !l.noCollision(e, e.getBoundingBox().move(0, -0.2, 0))) e.setOnGround(true);
	}

	/** From the mixin, right after the game gave this entity a push. */
	static void seen(LivingEntity e) {
		if (!(e.level() instanceof ServerLevel l) || !Director.sceneRunning()) return;
		OFF_PATH.add(e.getUUID());
		if (FLYING.containsKey(e.getUUID())) return;   // the extra push of a sprint hit, or a combo in the air: same flight
		boolean floating = e.isNoGravity() || l.noCollision(e, e.getBoundingBox().move(0, -0.2, 0));
		FLYING.put(e.getUUID(), new Knock(e, Director.sceneTick(), floating));
	}

	/** From ExplosionPushSeen. The player's push reaches the client twice: in full with the explosion itself, and a moment
	 *  later as a speed the server has already slowed down. Which one wins is luck (0.7 to 2 blocks for the same creeper),
	 *  so only the full one is sent. */
	static void blast(LivingEntity e) {
		if (e instanceof ServerPlayer p && Director.sceneRunning() && !p.isSpectator() && !(p.isCreative() && p.getAbilities().flying)) p.syncVelocity = false;
		seen(e);
	}

	static void tick(int t) {
		for (Knock k : List.copyOf(FLYING.values())) {
			LivingEntity e = k.e;
			if (e.isRemoved()) { FLYING.remove(e.getUUID()); continue; }
			if (e instanceof Mob m && m.isNoAi()) {
				Vec3 v = e.getDeltaMovement();
				boolean ground = e.onGround();
				e.move(MoverType.SELF, v);
				double f = ground ? 0.546 : 0.91;      // the game's friction: 0.6 x 0.91 on most blocks, 0.91 in the air
				double vy = k.floating ? v.y * 0.91 : e.onGround() ? -0.0784 : (v.y - 0.08) * 0.98;
				e.setDeltaMovement(v.x * f, vy, v.z * f);
				e.needsSync = true;
			}
			// at rest: a player's own speed isn't known to the server, so judge by time and ground alone
			Vec3 v = e.getDeltaMovement();
			boolean still = e instanceof ServerPlayer || Math.hypot(v.x, v.z) < 0.03;
			if (t - k.t0 >= 6 && still && (e.onGround() || k.floating) || t - k.t0 > 60) {
				FLYING.remove(e.getUUID());
				if (e instanceof Mob m && m.isNoAi()) e.setDeltaMovement(Vec3.ZERO);
				String label = e instanceof ServerPlayer ? "player" : Director.labelOf(e);
				Director.event((label != null ? label : "entity") + ".landed", t,
					Map.of("pushed", Director.r3(Math.hypot(e.getX() - k.from.x, e.getZ() - k.from.z))));
			}
		}
	}

	private static LivingEntity who(ServerLevel l, ServerPlayer sp, String sel) {
		if (sel.equals("player")) return sp;
		for (Entity e : Specials.targets(l, sel)) if (e instanceof LivingEntity le) return le;
		return null;
	}

	/** !hit attacker target [damage] [sprint]: a real melee hit by anyone on anyone ("player", tag:bob, husk, husk#2). */
	static void hit(MinecraftServer s, ServerLevel l, ServerPlayer sp, String[] a, int t) {
		LivingEntity from = a.length > 2 ? who(l, sp, a[1]) : null, to = a.length > 2 ? who(l, sp, a[2]) : null;
		if (from == null || to == null || from == to) {
			SceneEngine.LOG.warn("SceneEngine: !hit: no such attacker or target: {}", String.join(" ", a));
			return;
		}
		float dmg = a.length > 3 ? Float.parseFloat(a[3]) : 1f;
		boolean sprint = a.length > 4 && a[4].equals("sprint");
		if (!(from instanceof ServerPlayer)) Specials.turn(from, Specials.yawTo(from.getX(), from.getZ(), to.getX(), to.getZ()));
		from.swing(InteractionHand.MAIN_HAND, from.getMainHandItem().getAttackAnimation(), true);
		var src = from instanceof ServerPlayer p ? l.damageSources().playerAttack(p) : l.damageSources().mobAttack(from);
		boolean landed = to.hurtServer(l, src, dmg);     // the game's own hit: red flash, hurt sound, normal knockback
		if (landed && sprint) {                          // what a sprinting player's hit adds in the game
			double yaw = Math.toRadians(Specials.yawTo(from.getX(), from.getZ(), to.getX(), to.getZ()));
			to.knockback(0.5, Math.sin(yaw), -Math.cos(yaw), src, dmg);
		}
		Director.cmdAbs(s, String.format(Locale.ROOT, "playsound minecraft:entity.player.attack.%s player @a %.2f %.2f %.2f 1 1",
			sprint ? "knockback" : "strong", from.getX(), from.getY() + 1, from.getZ()));
		Director.event("hit", t, Map.of("by", a[1], "on", a[2], "landed", landed ? 1 : 0, "dist", Director.r3(Math.sqrt(from.distanceToSqr(to)))));
	}

	private Knockback() {}
}
