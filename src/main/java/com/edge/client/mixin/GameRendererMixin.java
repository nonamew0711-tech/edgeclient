package com.edge.client.mixin;

import com.edge.client.Config;
import com.edge.client.EdgeClient;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
	// Zoom kiểu OptiFine: giảm FOV khi giữ phím zoom
	@Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
	private void edge$zoom(CallbackInfoReturnable<Float> cir) {
		if (EdgeClient.zooming) {
			cir.setReturnValue(cir.getReturnValueF() / Config.zoomFactor);
		}
	}
}
