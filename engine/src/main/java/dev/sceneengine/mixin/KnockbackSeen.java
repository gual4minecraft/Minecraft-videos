package dev.sceneengine.mixin;

import dev.sceneengine.SceneEngine;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tells Knockback.java whenever the game pushes someone, so walks let go and "NoAI" mobs move too. */
@Mixin(LivingEntity.class)
public abstract class KnockbackSeen {
	@Inject(method = "knockback(DDDLnet/minecraft/world/damagesource/DamageSource;FZ)V", at = @At("HEAD"))
	private void sceneengine$before(double strength, double x, double z, DamageSource source, float damage, boolean flag, CallbackInfo ci) {
		SceneEngine.beforeKnock((LivingEntity) (Object) this);
	}

	@Inject(method = "knockback(DDDLnet/minecraft/world/damagesource/DamageSource;FZ)V", at = @At("RETURN"))
	private void sceneengine$seen(double strength, double x, double z, DamageSource source, float damage, boolean flag, CallbackInfo ci) {
		SceneEngine.knocked((LivingEntity) (Object) this);
	}
}
