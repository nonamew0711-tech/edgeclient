package com.edge.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public class Hud {
	private static final int BG = 0x90000000;
	private static final int ON = 0xB0FFFFFF;
	private static final int OFF = 0x60000000;

	public static void render(DrawContext ctx) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.player == null || mc.options.hudHidden || mc.getDebugHud().shouldShowDebugHud()) return;

		int y = 4;
		if (Config.showFps) y = line(ctx, mc, mc.getCurrentFps() + " FPS", y);
		if (Config.showCps) y = line(ctx, mc, "CPS: " + CpsTracker.leftCps() + " | " + CpsTracker.rightCps(), y);
		if (Config.showCoords) {
			y = line(ctx, mc, String.format("XYZ: %.1f %.1f %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ()), y);
		}
		if (Config.toggleSprint && EdgeClient.sprintToggled) y = line(ctx, mc, "[Sprint: Toggled]", y);

		if (Config.showKeystrokes) keystrokes(ctx, mc, 6, y + 6);
		if (Config.showArmor) armor(ctx, mc);
	}

	private static int line(DrawContext ctx, MinecraftClient mc, String text, int y) {
		int w = mc.textRenderer.getWidth(text);
		ctx.fill(4, y - 2, 4 + w + 6, y + 10, BG);
		ctx.drawTextWithShadow(mc.textRenderer, text, 7, y, 0xFFFFFF);
		return y + 14;
	}

	private static void keystrokes(DrawContext ctx, MinecraftClient mc, int x, int y) {
		GameOptions o = mc.options;
		int s = 22, g = 2;
		key(ctx, mc, o.forwardKey, "W", x + s + g, y, s, s);
		key(ctx, mc, o.leftKey, "A", x, y + s + g, s, s);
		key(ctx, mc, o.backKey, "S", x + s + g, y + s + g, s, s);
		key(ctx, mc, o.rightKey, "D", x + 2 * (s + g), y + s + g, s, s);
		int bw = (3 * s + 2 * g - g) / 2;
		key(ctx, mc, o.attackKey, "LMB " + CpsTracker.leftCps(), x, y + 2 * (s + g), bw, 18);
		key(ctx, mc, o.useKey, "RMB " + CpsTracker.rightCps(), x + bw + g, y + 2 * (s + g), bw, 18);
		key(ctx, mc, o.jumpKey, "SPACE", x, y + 2 * (s + g) + 20, 3 * s + 2 * g, 14);
	}

	private static void key(DrawContext ctx, MinecraftClient mc, KeyBinding kb, String label, int x, int y, int w, int h) {
		boolean down = kb.isPressed();
		ctx.fill(x, y, x + w, y + h, down ? ON : OFF);
		int color = down ? 0x000000 : 0xFFFFFF;
		int tw = mc.textRenderer.getWidth(label);
		ctx.drawText(mc.textRenderer, label, x + (w - tw) / 2, y + (h - 8) / 2, color, false);
	}

	private static void armor(DrawContext ctx, MinecraftClient mc) {
		int x = ctx.getScaledWindowWidth() - 22;
		int y = ctx.getScaledWindowHeight() / 2 - 40;
		EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET,
				EquipmentSlot.MAINHAND};
		for (EquipmentSlot slot : slots) {
			ItemStack st = mc.player.getEquippedStack(slot);
			if (!st.isEmpty()) {
				ctx.drawItem(st, x, y);
				ctx.drawStackOverlay(mc.textRenderer, st, x, y);
				if (st.isDamageable()) {
					String d = String.valueOf(st.getMaxDamage() - st.getDamage());
					ctx.drawTextWithShadow(mc.textRenderer, d, x - mc.textRenderer.getWidth(d) - 2, y + 4, 0xFFFFFF);
				}
			}
			y += 20;
		}
	}
}
