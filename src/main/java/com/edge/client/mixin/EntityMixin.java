package com.edge.client.mixin;

import com.edge.client.EdgeClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityMixin {
	// Free Look: chuột xoay camera thay vì xoay người chơi
	@Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
	private void edge$freeLook(double dx, double dy, CallbackInfo ci) {
		if (EdgeClient.freeLook && (Object) this == MinecraftClient.getInstance().player) {
			EdgeClient.camYaw += (float) dx * 0.15f;
			EdgeClient.camPitch = Math.max(-90f, Math.min(90f, EdgeClient.camPitch + (float) dy * 0.15f));
			ci.cancel();
		}
	}
}
