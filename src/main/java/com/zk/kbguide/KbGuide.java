package com.zk.kbguide;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;

public class KbGuide implements ClientModInitializer {
    private static final int W = 150, H = 184;
    private static final long CYCLE = 2600;
    private static boolean open = false;

    @Override
    public void onInitializeClient() {
        KeyBinding key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.kbguide.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K,
                KeyBinding.Category.create(Identifier.of("kbguide", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.wasPressed()) open = !open;
        });

        HudElementRegistry.addLast(Identifier.of("kbguide", "hud"), (ctx, tick) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.options.hudHidden) return;
            Keystrokes.draw(ctx, mc);
            if (open) draw(ctx, mc.textRenderer);
        });
    }

    private static void draw(DrawContext c, TextRenderer f) {
        int x = c.getScaledWindowWidth() - W - 6;
        int y = (c.getScaledWindowHeight() - H) / 2;
        long now = Util.getMeasuringTimeMs();
        boolean right = (now / CYCLE) % 2 == 0;
        int dir = right ? 1 : -1;
        float t = (now % CYCLE) / (float) CYCLE;

        c.fill(x, y, x + W, y + H, 0xCC101014);
        c.fill(x, y, x + W, y + 2, 0xFFFFC83D);
        text(c, f, "KB DISPLACEMENT", x + 8, y + 8, 0xFFFFC83D);
        text(c, f, right ? "Enemy ko RIGHT bhejo >>" : "<< Enemy ko LEFT bhejo", x + 8, y + 20, 0xFFFFFFFF);

        // Animation box
        int bx = x + 8, by = y + 32, bw = W - 16, bh = 64;
        c.fill(bx, by, bx + bw, by + bh, 0xFF1C1C24);
        int cx = bx + bw / 2;

        // Flick: 35% - 55%, click: 48%, enemy knockback: after the click
        float flick = ease(clamp((t - 0.35f) / 0.2f));
        float kb = ease(clamp((t - 0.50f) / 0.3f));
        boolean clicked = t >= 0.48f && t < 0.65f;

        // Enemy
        int ex = cx + Math.round(kb * 40) * dir;
        c.fill(ex - 6, by + 8, ex + 6, by + 20, 0xFFE0A878);
        c.fill(ex - 8, by + 21, ex + 8, by + 40, 0xFFD64545);
        c.fill(ex - 7, by + 41, ex - 1, by + 56, 0xFF3A4A8C);
        c.fill(ex + 1, by + 41, ex + 7, by + 56, 0xFF3A4A8C);

        // Crosshair with trail: starts near the centre, ends on the edge of the hitbox
        for (int i = 4; i >= 1; i--) {
            float old = ease(clamp((t - 0.35f - i * 0.025f) / 0.2f));
            int tx = cx + Math.round(old * 7) * dir;
            c.fill(tx - 1, by + 29, tx + 1, by + 31, (0x90 - i * 0x1C) << 24 | 0xFFFFFF);
        }
        int mx = cx + Math.round(flick * 7) * dir;
        int col = clicked ? 0xFF55FF55 : 0xFFFFFFFF;
        c.fill(mx - 5, by + 29, mx + 6, by + 30, col);
        c.fill(mx, by + 24, mx + 1, by + 35, col);

        // Mouse drawing that slides and left-clicks
        int my = y + 100;
        int px = x + W / 2 - 9 + Math.round(flick * 30) * dir;
        c.fill(x + 30, my + 30, x + W - 30, my + 31, 0xFF555560);
        c.fill(px, my, px + 18, my + 27, 0xFFCFCFD6);
        c.fill(px + 1, my + 1, px + 9, my + 11, clicked ? 0xFF55FF55 : 0xFFA8A8B2);
        c.fill(px + 9, my + 1, px + 10, my + 11, 0xFF55555E);
        c.fill(px + 8, my + 3, px + 11, my + 8, 0xFF55555E);

        String state = t < 0.35f ? "1. Aim enemy pe" : t < 0.48f ? "2. Flick!" : t < 0.65f ? "3. CLICK" : "Enemy side pe gaya";
        text(c, f, state, x + 8, y + 134, 0xFF55FF55);
        text(c, f, "- Pehle sprint (W-tap)", x + 8, y + 147, 0xFFBBBBBB);
        text(c, f, "- Crosshair hitbox pe rahe", x + 8, y + 158, 0xFFBBBBBB);
        text(c, f, "- Flick aur click saath", x + 8, y + 169, 0xFFBBBBBB);
    }

    private static void text(DrawContext c, TextRenderer f, String s, int x, int y, int color) {
        c.drawText(f, s, x, y, color, true);
    }

    private static float clamp(float v) { return Math.max(0f, Math.min(1f, v)); }

    private static float ease(float v) { return v * v * (3 - 2 * v); }
}
