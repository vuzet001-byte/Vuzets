package com.example.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

/**
 * Vuzet Client - starter ClickGUI for Fabric.
 *
 * This first version implements:
 * - Right Shift menu key
 * - Visual / HUD / Utilities / Movement / Cosmetics / Other categories
 * - Clickable demo toggles for ChinaHat, JumpCircle and Trails
 *
 * The toggles are GUI state only; the visual effects are not implemented yet.
 */
public final class ExampleModClient implements ClientModInitializer {

    private static KeyMapping menuKey;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("example-mod", "main")
        );

        menuKey = KeyBindingHelper.registerKeyBinding(
                new KeyMapping(
                        "key.example-mod.menu",
                        InputConstants.Type.KEYSYM,
                        GLFW.GLFW_KEY_RIGHT_SHIFT,
                        category
                )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                if (client.screen instanceof VuzetScreen) {
                    client.setScreen(null);
                } else {
                    client.setScreen(new VuzetScreen());
                }
            }
        });
    }

    public static final class VuzetScreen extends Screen {
        private static final String[] CATEGORIES = {
                "Visual", "HUD", "Utilities", "Movement", "Cosmetics", "Other"
        };

        private static final String[] VISUAL_MODULES = {
                "ChinaHat", "JumpCircle", "Trails"
        };

        // Demo GUI states only. They do not activate in-game effects yet.
        private static final boolean[] VISUAL_ENABLED = {
                false, false, false
        };

        private String selectedCategory = "Visual";

        public VuzetScreen() {
            super(Component.literal("Vuzet Client"));
        }

        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
            // Dim the game world behind the ClickGUI.
            graphics.fill(0, 0, this.width, this.height, 0x99000000);

            int left = this.width / 2 - 180;
            int top = this.height / 2 - 115;

            // Main translucent panel and purple accent.
            graphics.fill(left, top, left + 360, top + 230, 0xEE100D20);
            graphics.fill(left, top, left + 360, top + 2, 0xFFAA55FF);
            graphics.fill(left, top, left + 2, top + 230, 0xFFAA55FF);
            graphics.fill(left + 358, top, left + 360, top + 230, 0xFFAA55FF);
            graphics.fill(left, top + 228, left + 360, top + 230, 0xFFAA55FF);

            // Header.
            graphics.drawString(this.font, "VUZET CLIENT", left + 15, top + 13, 0xFFDDAAFF);
            graphics.drawString(this.font, "1.21.11", left + 290, top + 13, 0xFFAA88FF);
            graphics.fill(left + 10, top + 35, left + 110, top + 215, 0xFF191426);

            // Sidebar categories.
            for (int i = 0; i < CATEGORIES.length; i++) {
                int categoryY = top + 45 + i * 28;
                boolean active = selectedCategory.equals(CATEGORIES[i]);

                if (active) {
                    graphics.fill(left + 14, categoryY - 5, left + 105, categoryY + 18, 0xFF432064);
                }

                graphics.drawString(
                        this.font,
                        CATEGORIES[i],
                        left + 22,
                        categoryY,
                        active ? 0xFFFFCCFF : 0xFFD0C5E8
                );
            }

            // Content area.
            graphics.drawString(this.font, selectedCategory, left + 130, top + 47, 0xFFE4C6FF);

            if ("Visual".equals(selectedCategory)) {
                for (int i = 0; i < VISUAL_MODULES.length; i++) {
                    int moduleY = top + 78 + i * 42;

                    graphics.fill(left + 125, moduleY - 8, left + 345, moduleY + 23, 0xFF211A30);
                    graphics.drawString(this.font, VISUAL_MODULES[i], left + 137, moduleY + 2, 0xFFFFFFFF);

                    int toggleColor = VISUAL_ENABLED[i] ? 0xFFAA44FF : 0xFF51465C;
                    graphics.fill(left + 305, moduleY - 1, left + 333, moduleY + 13, toggleColor);
                    graphics.drawString(
                            this.font,
                            VISUAL_ENABLED[i] ? "ON" : "OFF",
                            left + 310,
                            moduleY + 2,
                            0xFFFFFFFF
                    );
                }
            } else {
                graphics.drawString(this.font, "Coming soon...", left + 135, top + 90, 0xFFAA88CC);
            }

            graphics.drawString(
                    this.font,
                    "RIGHT SHIFT  |  Vuzet Client",
                    left + 15,
                    top + 215,
                    0xFFAA88CC
            );

            super.render(graphics, mouseX, mouseY, delta);
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
            double mouseX = click.x();
            double mouseY = click.y();

            int left = this.width / 2 - 180;
            int top = this.height / 2 - 115;

            for (int i = 0; i < CATEGORIES.length; i++) {
                int categoryY = top + 45 + i * 28;

                if (mouseX >= left + 14 && mouseX <= left + 105
                        && mouseY >= categoryY - 5 && mouseY <= categoryY + 18) {
                    selectedCategory = CATEGORIES[i];
                    return true;
                }
            }

            if ("Visual".equals(selectedCategory)) {
                for (int i = 0; i < VISUAL_MODULES.length; i++) {
                    int moduleY = top + 78 + i * 42;

                    if (mouseX >= left + 125 && mouseX <= left + 345
                            && mouseY >= moduleY - 8 && mouseY <= moduleY + 23) {
                        VISUAL_ENABLED[i] = !VISUAL_ENABLED[i];
                        return true;
                    }
                }
            }

            return super.mouseClicked(click, doubled);
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }
    }
}
