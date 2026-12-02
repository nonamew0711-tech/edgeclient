package com.edge.client;

import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;

/** Đếm CPS bằng cách đọc trạng thái chuột GLFW mỗi tick (không cần mixin). */
public class CpsTracker {
	private static final Deque<Long> left = new ArrayDeque<>();
	private static final Deque<Long> right = new ArrayDeque<>();
	private static boolean lastLeft, lastRight;

	public static void tick(MinecraftClient mc) {
		long window = mc.getWindow().getHandle();
		boolean l = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
		boolean r = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
		long now = System.currentTimeMillis();
		if (l && !lastLeft) left.add(now);
		if (r && !lastRight) right.add(now);
		lastLeft = l;
		lastRight = r;
	}

	public static int leftCps() { return count(left); }
	public static int rightCps() { return count(right); }

	private static int count(Deque<Long> q) {
		long cutoff = System.currentTimeMillis() - 1000;
		while (!q.isEmpty() && q.peekFirst() < cutoff) q.pollFirst();
		return q.size();
	}
}
