package com.edge.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.util.Identifier;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class EdgeClient implements ClientModInitializer {
	public static boolean zooming = false;
	public static boolean sprintToggled = false;
	public static boolean freeLook = false;
	public static float camYaw, camPitch;
	private static Perspective prevPerspective;

	private static KeyBinding menuKey, zoomKey, sprintKey, freeLookKey;

	@Override
	public void onInitializeClient() {
		Config.load();

		// 1.21.9+: category là KeyBinding.Category thay vì String
		KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("edgeclient", "main"));
		menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.edgeclient.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
		zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.edgeclient.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, category));
		sprintKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.edgeclient.sprint", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, category));

		freeLookKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.edgeclient.freelook", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, category));

		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			if (mc.player == null) return;
			CpsTracker.tick(mc);

			while (menuKey.wasPressed()) mc.setScreen(new ConfigScreen());
			while (sprintKey.wasPressed()) sprintToggled = !sprintToggled;
			zooming = zoomKey.isPressed();

			// Free Look: giữ phím để nhìn quanh mà không đổi hướng đi/đánh
			boolean want = freeLookKey.isPressed() && mc.currentScreen == null;
			if (want && !freeLook) {
				freeLook = true;
				camYaw = mc.player.getYaw();
				camPitch = mc.player.getPitch();
				prevPerspective = mc.options.getPerspective();
				mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
			} else if (!want && freeLook) {
				freeLook = false;
				mc.options.setPerspective(prevPerspective);
			}

			// Toggle sprint: tự chạy khi đang nhấn W
			if (Config.toggleSprint && sprintToggled && mc.options.forwardKey.isPressed()
					&& !mc.player.isSneaking() && !mc.player.horizontalCollision) {
				mc.player.setSprinting(true);
			}
		});

		HudElementRegistry.attachElementAfter(VanillaHudElements.MISC_OVERLAYS,
				Identifier.of("edgeclient", "hud"), (ctx, tick) -> Hud.render(ctx));
	}
}
