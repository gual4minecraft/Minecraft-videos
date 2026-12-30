package dev.sceneengine.mixin;

import com.mojang.blaze3d.platform.Window;
import dev.sceneengine.SceneEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** During a first-person export the HUD gets the scale the plan asks for, however small the game's window is. */
@Mixin(Window.class)
public abstract class PovHudScale {
	@Inject(method = "calculateScale", at = @At("HEAD"), cancellable = true)
	private void sceneengine$scale(int wanted, boolean unicode, CallbackInfoReturnable<Integer> cir) {
		int s = SceneEngine.povHudScale();
		if (s > 0) cir.setReturnValue(s);
	}
}
