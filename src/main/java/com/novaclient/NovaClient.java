package com.novaclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.nio.file.*;
import java.util.Properties;

public class NovaClient implements ClientModInitializer {
    private static final String[] MODULES = {"FPS HUD", "Coordinates", "Direction", "Clock", "Crosshair", "Rainbow Accent"};
    private static final boolean[] enabled = {true, true, true, false, true, true};
    private static int selected = 0;
    private static KeyBinding menu, toggle, next;
    private static final KeyBinding.Category NOVA_CATEGORY =
    KeyBinding.Category.create(
        net.minecraft.util.Identifier.of("novaclient", "controls")
    );
    private static final Path CONFIG = Paths.get("config", "nova-client.properties");

    @Override public void onInitializeClient() {
        load();
        menu = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.nova.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, NOVA_CATEGORY ));
        toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.nova.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_ENTER, NOVA_CATEGORY ));
        next = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.nova.next", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_DOWN, NOVA_CATEGORY ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.wasPressed()) { showMenu = !showMenu; }
            while (next.wasPressed()) { if (showMenu) selected = (selected + 1) % MODULES.length; }
            while (toggle.wasPressed()) { if (showMenu) { enabled[selected] = !enabled[selected]; save(); } }
        });
        HudRenderCallback.EVENT.register((context, tickDelta) -> render(context));
    }
    private static boolean showMenu = false;
    private static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        int accent = enabled[5] ? java.awt.Color.HSBtoRGB((System.currentTimeMillis() % 6000) / 6000f, .75f, 1f) | 0xff000000 : 0xffaa66ff;
        int y = 8;
        ctx.fill(5, 5, 132, 21, 0xb9000818);
        ctx.drawTextWithShadow(mc.textRenderer, "NOVA  /  CLIENT", 11, 9, accent);
        y = 30;
        if (enabled[0]) { ctx.drawTextWithShadow(mc.textRenderer, "FPS  " + mc.getCurrentFps(), 9, y, 0xffeeeeff); y += 13; }
        if (enabled[1]) { ctx.drawTextWithShadow(mc.textRenderer, String.format("XYZ  %.0f / %.0f / %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ()), 9, y, 0xffeeeeff); y += 13; }
        if (enabled[2]) { ctx.drawTextWithShadow(mc.textRenderer, "Facing  " + mc.player.getHorizontalFacing().asString().toUpperCase(), 9, y, 0xffeeeeff); y += 13; }
        if (enabled[3]) { ctx.drawTextWithShadow(mc.textRenderer, "Time  " + java.time.LocalTime.now().withNano(0), 9, y, 0xffeeeeff); }
        if (enabled[4] && mc.currentScreen == null) {
            int x = ctx.getScaledWindowWidth() / 2, cy = ctx.getScaledWindowHeight() / 2;
            ctx.fill(x - 8, cy, x - 3, cy + 1, accent); ctx.fill(x + 4, cy, x + 9, cy + 1, accent);
            ctx.fill(x, cy - 8, x + 1, cy - 3, accent); ctx.fill(x, cy + 4, x + 1, cy + 9, accent);
        }
        if (showMenu) {
            int x = Math.max(8, ctx.getScaledWindowWidth() / 2 - 105), top = 35;
            ctx.fill(x, top, x + 210, top + 27 + MODULES.length * 18, 0xe9080c1c);
            ctx.fill(x, top, x + 210, top + 3, accent);
            ctx.drawTextWithShadow(mc.textRenderer, "NOVA SETTINGS", x + 12, top + 10, 0xffffffff);
            for (int i = 0; i < MODULES.length; i++) {
                int row = top + 29 + i * 18;
                if (i == selected) ctx.fill(x + 5, row - 3, x + 205, row + 13, 0x775b4ba0);
                ctx.drawTextWithShadow(mc.textRenderer, MODULES[i], x + 12, row, 0xffeeeeff);
                ctx.drawTextWithShadow(mc.textRenderer, enabled[i] ? "ON" : "OFF", x + 169, row, enabled[i] ? 0xff77ffcc : 0xffff8899);
            }
            ctx.drawTextWithShadow(mc.textRenderer, "DOWN select  ENTER toggle  RSHIFT close", x, top + 35 + MODULES.length * 18, 0xffbbbbcc);
        }
    }
    private static void load() {
        try { if (Files.exists(CONFIG)) { Properties p = new Properties(); try (var in = Files.newInputStream(CONFIG)) { p.load(in); } for (int i=0;i<MODULES.length;i++) enabled[i] = Boolean.parseBoolean(p.getProperty("module." + i, String.valueOf(enabled[i]))); } } catch (Exception ignored) {}
    }
    private static void save() {
        try { Files.createDirectories(CONFIG.getParent()); Properties p = new Properties(); for (int i=0;i<MODULES.length;i++) p.setProperty("module." + i, String.valueOf(enabled[i])); try (var out=Files.newOutputStream(CONFIG)) { p.store(out, "NOVA Client settings"); } } catch (Exception ignored) {}
    }
}
