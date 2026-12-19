package com.example.coldkit;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;

/** Shared mutable state for the HUD (client thread only, except target/combo writes which are harmless races). */
public final class HudState {
    private HudState() {}

    public static volatile boolean enabled = true;

    public static volatile LivingEntity target;
    public static volatile long targetTime;
    public static volatile int combo;

    private static final Deque<Long> LEFT = new ArrayDeque<>();
    private static final Deque<Long> RIGHT = new ArrayDeque<>();
    private static boolean leftDown, rightDown;
    private static int prevHurtTime;

    /** Called every client tick: resets combo when you take damage. */
    public static void tick(Minecraft mc) {
        if (mc.player == null) {
            combo = 0;
            target = null;
            return;
        }
        int hurt = mc.player.hurtTime;
        if (hurt > prevHurtTime) {
            combo = 0; // you got hit
        }
        prevHurtTime = hurt;
    }

    /** Called every rendered frame so fast clicks aren't missed. */
    public static void pollClicks(Minecraft mc) {
        long now = System.currentTimeMillis();
        long window = mc.getWindow().handle();

        boolean l = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean r = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        if (mc.screen == null) {
            if (l && !leftDown) LEFT.addLast(now);
            if (r && !rightDown) RIGHT.addLast(now);
        }
        leftDown = l;
        rightDown = r;

        while (!LEFT.isEmpty() && now - LEFT.peekFirst() > 1000) LEFT.removeFirst();
        while (!RIGHT.isEmpty() && now - RIGHT.peekFirst() > 1000) RIGHT.removeFirst();
    }

    public static int leftCps() { return LEFT.size(); }
    public static int rightCps() { return RIGHT.size(); }
}
