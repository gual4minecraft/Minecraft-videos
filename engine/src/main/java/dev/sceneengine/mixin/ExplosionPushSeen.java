package dev.sceneengine.mixin;

import dev.sceneengine.SceneEngine;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The same as KnockbackSeen for explosions (TNT, creepers, ...), which push through a method of their own. */
@Mixin(Entity.class)
public abstract class ExplosionPushSeen {
	@Inject(method = "pushFromExplosion", at = @At("HEAD"))
	private void sceneengine$before(Vec3 push, CallbackInfo ci) {
		if ((Object) this instanceof LivingEntity e && push.lengthSqr() > 1e-4) SceneEngine.beforeKnock(e);
	}

	@Inject(method = "pushFromExplosion", at = @At("RETURN"))
	private void sceneengine$seen(Vec3 push, CallbackInfo ci) {
		if ((Object) this instanceof LivingEntity e && push.lengthSqr() > 1e-4) SceneEngine.blasted(e);
	}
}
