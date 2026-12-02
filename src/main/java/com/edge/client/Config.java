package com.edge.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** Cấu hình lưu tại config/edgeclient.json */
public class Config {
	public static boolean showFps = true;
	public static boolean showCps = true;
	public static boolean showCoords = true;
	public static boolean showKeystrokes = true;
	public static boolean showArmor = true;
	public static boolean toggleSprint = true;
	public static float zoomFactor = 4.0f;

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("edgeclient.json");

	private static class Data {
		boolean showFps = Config.showFps, showCps = Config.showCps, showCoords = Config.showCoords,
				showKeystrokes = Config.showKeystrokes, showArmor = Config.showArmor,
				toggleSprint = Config.toggleSprint;
		float zoomFactor = Config.zoomFactor;
	}

	public static void load() {
		try {
			if (!Files.exists(FILE)) { save(); return; }
			Data d = GSON.fromJson(Files.readString(FILE), Data.class);
			showFps = d.showFps; showCps = d.showCps; showCoords = d.showCoords;
			showKeystrokes = d.showKeystrokes; showArmor = d.showArmor;
			toggleSprint = d.toggleSprint; zoomFactor = d.zoomFactor;
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static void save() {
		try {
			Files.writeString(FILE, GSON.toJson(new Data()));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
