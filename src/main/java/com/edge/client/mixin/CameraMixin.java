package com.edge.client.mixin;

import com.edge.client.EdgeClient;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
	@Shadow
	protected abstract void setRotation(float yaw, float pitch);

	@Inject(method = "update", at = @At("TAIL"))
	private void edge$freeLookCamera(CallbackInfo ci) {
		if (EdgeClient.freeLook) {
			setRotation(EdgeClient.camYaw, EdgeClient.camPitch);
		}
	}
}
