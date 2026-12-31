package com.zk.kbguide;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.Util;
import java.util.ArrayDeque;

final class Keystrokes {
    private static final ArrayDeque<Long> L = new ArrayDeque<>(), R = new ArrayDeque<>();
    private static boolean wasL, wasR;

    static void draw(DrawContext c, MinecraftClient mc) {
        var o = mc.options;
        long now = Util.getMeasuringTimeMs();
        boolean l = o.attackKey.isPressed(), r = o.useKey.isPressed();
        if (l && !wasL) L.add(now);
        if (r && !wasR) R.add(now);
        wasL = l;
        wasR = r;
        while (!L.isEmpty() && now - L.peek() > 1000) L.poll();
        while (!R.isEmpty() && now - R.peek() > 1000) R.poll();

        int x = 6, y = 6;
        key(c, mc, o.forwardKey, "W", x + 22, y, 20);
        key(c, mc, o.leftKey, "A", x, y + 22, 20);
        key(c, mc, o.backKey, "S", x + 22, y + 22, 20);
        key(c, mc, o.rightKey, "D", x + 44, y + 22, 20);
        key(c, mc, o.attackKey, "LMB " + L.size(), x, y + 44, 31);
        key(c, mc, o.useKey, "RMB " + R.size(), x + 33, y + 44, 31);
        key(c, mc, o.jumpKey, "SPACE", x, y + 66, 64);
    }

    private static void key(DrawContext c, MinecraftClient mc, KeyBinding k, String s, int x, int y, int w) {
        boolean down = k.isPressed();
        c.fill(x, y, x + w, y + 20, down ? 0xDDFFC83D : 0x99101014);
        int tx = x + (w - mc.textRenderer.getWidth(s)) / 2;
        c.drawText(mc.textRenderer, s, tx, y + 6, down ? 0xFF101014 : 0xFFFFFFFF, false);
    }
}
