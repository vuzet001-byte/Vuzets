package com.example.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public final class ExampleModClient implements ClientModInitializer {
    private static KeyMapping menuKey;

    @Override
    public void onInitializeClient() {
        ChinaHatRenderer.register();
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("example-mod", "main")
        );

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.example-mod.menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                client.setScreen(client.screen instanceof VuzetScreen
                        ? null : new VuzetScreen());
            }
        });
    }

    public static final class VuzetScreen extends Screen {
        private static final VuzetModules.Category[] CATEGORIES =
                VuzetModules.Category.values();
        private VuzetModules.Category selected = VuzetModules.Category.VISUAL;

        public VuzetScreen() {
            super(Component.literal("Vuzet Client"));
        }

        @Override
        public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
            g.fill(0, 0, width, height, 0x99000000);
            int x = width / 2 - 190;
            int y = height / 2 - 125;

            g.fill(x, y, x + 380, y + 250, 0xF0100D20);
            g.fill(x, y, x + 380, y + 2, 0xFFAA55FF);
            g.fill(x, y, x + 2, y + 250, 0xFFAA55FF);
            g.fill(x + 378, y, x + 380, y + 250, 0xFFAA55FF);
            g.fill(x, y + 248, x + 380, y + 250, 0xFFAA55FF);

            g.drawString(font, "VUZET CLIENT", x + 15, y + 13, 0xFFFFCCFF);
            g.drawString(font, "RIGHT SHIFT", x + 290, y + 13, 0xFFB98BFF);
            g.fill(x + 10, y + 35, x + 120, y + 235, 0xFF191426);

            for (int i = 0; i < CATEGORIES.length; i++) {
                int rowY = y + 47 + i * 30;
                boolean active = selected == CATEGORIES[i];
                if (active) {
                    g.fill(x + 15, rowY - 5, x + 115, rowY + 18, 0xFF512477);
                }
                g.drawString(font, label(CATEGORIES[i]), x + 23, rowY,
                        active ? 0xFFFFD6FF : 0xFFD0C5E8);
            }

            g.drawString(font, label(selected), x + 140, y + 47, 0xFFE4C6FF);
            List<VuzetModules.Module> modules = VuzetModules.getByCategory(selected);

            if (modules.isEmpty()) {
                g.drawString(font, "No modules yet", x + 145, y + 82, 0xFFAA88CC);
            }

            int count = Math.min(modules.size(), 6);
            for (int i = 0; i < count; i++) {
                VuzetModules.Module module = modules.get(i);
                int rowY = y + 72 + i * 27;
                g.fill(x + 135, rowY, x + 365, rowY + 23, 0xFF211A30);
                g.drawString(font, module.getName(), x + 145, rowY + 7, 0xFFFFFFFF);
                g.fill(x + 320, rowY + 4, x + 353, rowY + 19,
                        module.isEnabled() ? 0xFFAA44FF : 0xFF51465C);
                g.drawString(font, module.isEnabled() ? "ON" : "OFF",
                        x + 325, rowY + 7, 0xFFFFFFFF);
            }

            g.drawString(font, "Click a module to toggle it", x + 15, y + 235, 0xFFAA88CC);
            super.render(g, mouseX, mouseY, delta);
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
            double mx = click.x();
            double my = click.y();
            int x = width / 2 - 190;
            int y = height / 2 - 125;

            for (int i = 0; i < CATEGORIES.length; i++) {
                int rowY = y + 47 + i * 30;
                if (mx >= x + 15 && mx <= x + 115
                        && my >= rowY - 5 && my <= rowY + 18) {
                    selected = CATEGORIES[i];
                    return true;
                }
            }

            List<VuzetModules.Module> modules = VuzetModules.getByCategory(selected);
            int count = Math.min(modules.size(), 6);
            for (int i = 0; i < count; i++) {
                int rowY = y + 72 + i * 27;
                if (mx >= x + 135 && mx <= x + 365
                        && my >= rowY && my <= rowY + 23) {
                    modules.get(i).toggle();
                    return true;
                }
            }
            return super.mouseClicked(click, doubled);
        }

        private static String label(VuzetModules.Category category) {
            String value = category.name().toLowerCase();
            return Character.toUpperCase(value.charAt(0)) + value.substring(1);
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }
    }
}
