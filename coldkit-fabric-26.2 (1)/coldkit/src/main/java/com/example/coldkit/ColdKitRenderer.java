package com.example.coldkit;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Draws the icy PvP HUD. Colors are ARGB. */
public final class ColdKitRenderer {
    private ColdKitRenderer() {}

    // Ice palette
    private static final int BG        = 0x90101E2E;
    private static final int ACCENT    = 0xFF7FD4FF;
    private static final int TEXT      = 0xFFE8F6FF;
    private static final int DIM       = 0xFF8FB4CC;
    private static final int GOOD      = 0xFF6FF0C8;
    private static final int WARN      = 0xFFFFD166;
    private static final int BAD       = 0xFFFF6B7A;

    public static void render(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!HudState.enabled || mc.player == null || mc.level == null) return;

        HudState.pollClicks(mc);
        Font font = mc.font;

        drawStatsPanel(g, mc, font, 4, 4);
        drawEffects(g, mc, font, 4, 4 + 4 * 11 + 10);
        drawTarget(g, font);
        drawGear(g, mc, font);
        drawCounters(g, mc, font);
        drawCooldown(g, mc);
    }

    // ---- left: FPS / ping / CPS / combo -------------------------------------------------
    private static void drawStatsPanel(GuiGraphicsExtractor g, Minecraft mc, Font font, int x, int y) {
        int w = 84, h = 4 * 11 + 6;
        panel(g, x, y, w, h);

        int ping = 0;
        if (mc.getConnection() != null) {
            PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) ping = info.getLatency();
        }
        int fps = mc.getFps();

        row(g, font, x + 6, y + 4,      "FPS",   String.valueOf(fps), fps >= 60 ? GOOD : WARN);
        row(g, font, x + 6, y + 4 + 11, "PING",  ping + "ms",         ping <= 80 ? GOOD : ping <= 150 ? WARN : BAD);
        row(g, font, x + 6, y + 4 + 22, "CPS",   HudState.leftCps() + " | " + HudState.rightCps(), TEXT);
        row(g, font, x + 6, y + 4 + 33, "COMBO", String.valueOf(HudState.combo), HudState.combo >= 3 ? ACCENT : TEXT);
    }

    // ---- left: potion timers ------------------------------------------------------------
    private static void drawEffects(GuiGraphicsExtractor g, Minecraft mc, Font font, int x, int y) {
        int line = 0;
        for (MobEffectInstance e : mc.player.getActiveEffects()) {
            String name = e.getEffect().value().getDisplayName().getString();
            if (e.getAmplifier() > 0) name += " " + (e.getAmplifier() + 1);
            int secs = Math.max(0, e.getDuration() / 20);
            String time = e.isInfiniteDuration() ? "inf" : (secs / 60) + ":" + String.format("%02d", secs % 60);
            int color = (!e.isInfiniteDuration() && secs <= 10) ? BAD : TEXT;

            int w = font.width(name + "  " + time) + 12;
            panel(g, x, y + line * 13, w, 12);
            g.text(font, name, x + 6, y + line * 13 + 2, color, false);
            g.text(font, time, x + w - 6 - font.width(time), y + line * 13 + 2, DIM, false);
            line++;
        }
    }

    // ---- top center: target health --------------------------------------------------------
    private static void drawTarget(GuiGraphicsExtractor g, Font font) {
        LivingEntity t = HudState.target;
        if (t == null) return;
        if (!t.isAlive() || t.isRemoved() || System.currentTimeMillis() - HudState.targetTime > 5000) {
            HudState.target = null;
            return;
        }

        int w = 130, h = 26;
        int x = g.guiWidth() / 2 - w / 2;
        int y = 8;
        panel(g, x, y, w, h);

        String name = t.getName().getString();
        float hp = Math.max(0f, t.getHealth());
        float max = Math.max(1f, t.getMaxHealth());
        float pct = Math.min(1f, hp / max);

        g.text(font, name, x + 6, y + 4, TEXT, false);
        String hpText = String.format("%.1f", hp);
        g.text(font, hpText, x + w - 6 - font.width(hpText), y + 4, pct > 0.5f ? GOOD : pct > 0.25f ? WARN : BAD, false);

        int bx = x + 6, by = y + 16, bw = w - 12, bh = 4;
        g.fill(bx, by, bx + bw, by + bh, 0xFF0A141F);
        g.fill(bx, by, bx + Math.round(bw * pct), by + bh, pct > 0.5f ? ACCENT : pct > 0.25f ? WARN : BAD);
    }

    // ---- right: armor + held item durability -----------------------------------------------
    private static void drawGear(GuiGraphicsExtractor g, Minecraft mc, Font font) {
        EquipmentSlot[] slots = {
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                EquipmentSlot.FEET, EquipmentSlot.MAINHAND
        };
        int rowH = 19;
        int w = 58;
        int x = g.guiWidth() - w - 4;
        int y = g.guiHeight() / 2 - (slots.length * rowH) / 2;

        for (int i = 0; i < slots.length; i++) {
            ItemStack stack = mc.player.getItemBySlot(slots[i]);
            int ry = y + i * rowH;
            panel(g, x, ry, w, rowH - 2);
            if (stack.isEmpty()) continue;

            g.item(stack, x + 2, ry);

            if (stack.isDamageableItem()) {
                int left = stack.getMaxDamage() - stack.getDamageValue();
                float pct = (float) left / stack.getMaxDamage();
                String s = String.valueOf(left);
                int c = pct > 0.5f ? GOOD : pct > 0.2f ? WARN : BAD;
                g.text(font, s, x + w - 4 - font.width(s), ry + 4, c, false);
            } else if (stack.getCount() > 1) {
                String s = "x" + stack.getCount();
                g.text(font, s, x + w - 4 - font.width(s), ry + 4, TEXT, false);
            }
        }
    }

    // ---- bottom-left: PvP consumable counters (pot / crystal / UHC / SMP kits) ----------------
    private static final Item[] TRACKED = {
            Items.TOTEM_OF_UNDYING, Items.SPLASH_POTION, Items.END_CRYSTAL,
            Items.OBSIDIAN, Items.GOLDEN_APPLE, Items.ENDER_PEARL
    };
    private static ItemStack[] icons;

    private static void drawCounters(GuiGraphicsExtractor g, Minecraft mc, Font font) {
        if (icons == null) {
            icons = new ItemStack[TRACKED.length];
            for (int i = 0; i < TRACKED.length; i++) icons[i] = new ItemStack(TRACKED[i]);
        }

        int[] counts = new int[TRACKED.length];
        var inv = mc.player.getInventory();
        for (int slot = 0; slot < inv.getContainerSize(); slot++) {
            ItemStack st = inv.getItem(slot);
            if (st.isEmpty()) continue;
            for (int i = 0; i < TRACKED.length; i++) {
                if (st.is(TRACKED[i])) { counts[i] += st.getCount(); break; }
            }
        }

        int rowH = 19, w = 44;
        int x = 4;
        int y = g.guiHeight() - 4 - TRACKED.length * rowH;
        for (int i = 0; i < TRACKED.length; i++) {
            int ry = y + i * rowH;
            panel(g, x, ry, w, rowH - 2);
            g.item(icons[i], x + 3, ry);
            String s = String.valueOf(counts[i]);
            int c = counts[i] == 0 ? BAD : (i == 0 && counts[i] == 1 ? WARN : TEXT); // last totem warning
            g.text(font, s, x + w - 4 - font.width(s), ry + 4, c, false);
        }
    }

    // ---- under crosshair: attack cooldown (sword / axe / mace timing) ----------------------------
    private static void drawCooldown(GuiGraphicsExtractor g, Minecraft mc) {
        float scale = mc.player.getAttackStrengthScale(0.0f);
        if (scale >= 1.0f) return;
        int w = 24, h = 2;
        int x = g.guiWidth() / 2 - w / 2;
        int y = g.guiHeight() / 2 + 12;
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, BG);
        g.fill(x, y, x + Math.round(w * scale), y + h, scale > 0.9f ? GOOD : ACCENT);
    }

    // ---- helpers ------------------------------------------------------------------------------
    private static void panel(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, BG);
        g.fill(x, y, x + 2, y + h, ACCENT); // icy accent bar
    }

    private static void row(GuiGraphicsExtractor g, Font font, int x, int y, String label, String value, int valueColor) {
        g.text(font, label, x, y, DIM, false);
        g.text(font, value, x + 36, y, valueColor, false);
    }
}
