package com.edge.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** Menu cấu hình (Right Shift). */
public class ConfigScreen extends Screen {
	public ConfigScreen() {
		super(Text.literal("Edge Client"));
	}

	@Override
	protected void init() {
		int w = 200, h = 20, x = width / 2 - w / 2, y = height / 2 - 90;
		toggle(x, y, w, "FPS", () -> Config.showFps, v -> Config.showFps = v);
		toggle(x, y + 24, w, "CPS", () -> Config.showCps, v -> Config.showCps = v);
		toggle(x, y + 48, w, "Tọa độ", () -> Config.showCoords, v -> Config.showCoords = v);
		toggle(x, y + 72, w, "Keystrokes", () -> Config.showKeystrokes, v -> Config.showKeystrokes = v);
		toggle(x, y + 96, w, "Armor Status", () -> Config.showArmor, v -> Config.showArmor = v);
		toggle(x, y + 120, w, "Toggle Sprint", () -> Config.toggleSprint, v -> Config.toggleSprint = v);
		addDrawableChild(ButtonWidget.builder(Text.literal("Xong"), b -> close())
				.dimensions(x, y + 150, w, h).build());
	}

	private void toggle(int x, int y, int w, String name, BooleanSupplier get, Consumer<Boolean> set) {
		addDrawableChild(ButtonWidget.builder(label(name, get.getAsBoolean()), b -> {
			set.accept(!get.getAsBoolean());
			b.setMessage(label(name, get.getAsBoolean()));
			Config.save();
		}).dimensions(x, y, w, 20).build());
	}

	private static Text label(String name, boolean on) {
		return Text.literal(name + ": " + (on ? "BẬT" : "TẮT"));
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
		super.render(ctx, mouseX, mouseY, delta);
		ctx.drawCenteredTextWithShadow(textRenderer, "Edge Client", width / 2, height / 2 - 110, 0xFFFFFF);
	}
}
