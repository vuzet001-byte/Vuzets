
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class ExampleModClient implements ClientModInitializer {

    private static KeyMapping menuKey;

    @Override
    public void onInitializeClient() {

        KeyMapping.Category category =
            KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(
                    "example-mod", "main"
                )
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

    public static class VuzetScreen extends Screen {

        private String selected = "Visual";

        private static final String[] CATEGORIES = {
            "Visual", "HUD", "Utilities",
            "Movement", "Cosmetics", "Other"
        };

        private static final String[] MODULES = {
            "ChinaHat", "JumpCircle", "Trails"
        };

        private static final boolean[] enabled = {
            false, false, false
        };

        public VuzetScreen() {
            super(Component.literal("Vuzet Client"));
        }

        @Override
        public void render(
            GuiGraphics g, int mouseX,
            int mouseY, float delta
        ) {
            g.fill(0, 0, width, height, 0x99000000);

            int x = width / 2 - 180;
            int y = height / 2 - 115;

            // Main glass panel
            g.fill(x, y, x + 360, y + 230, 0xEE100D20);
            g.fill(x, y, x + 360, y + 2, 0xFFAA55FF);
            g.fill(x, y, x + 2, y + 230, 0xFFAA55FF);

            // Header
            g.drawString(
                font, "VUZET CLIENT",
                x + 15, y + 13, 0xFFDDAAFF
            );

            g.drawString(
                font, "1.21.11",
                x + 290, y + 13, 0xFFAA88FF
            );

            // Sidebar
            g.fill(
                x + 10, y + 35,
                x + 110, y + 215,
                0xFF191426
            );

            for (int i = 0; i < CATEGORIES.length; i++) {
                int cy = y + 45 + i * 28;

                int color = selected.equals(CATEGORIES[i])
                    ? 0xFF9B40FF : 0xFFD0C5E8;

                if (selected.equals(CATEGORIES[i])) {
                    g.fill(
                        x + 14, cy - 5,
                        x + 105, cy + 18,
                        0xFF432064
                    );
                }

                g.drawString(
                    font, CATEGORIES[i],
                    x + 22, cy, color
                );
            }

            // Content
            g.drawString(
                font, selected,
                x + 130, y + 47, 0xFFE4C6FF
            );

            if (selected.equals("Visual")) {
                for (int i = 0; i < MODULES.length; i++) {
                    int my = y + 78 + i * 42;

                    g.fill(
                        x + 125, my - 8,
                        x + 345, my + 23,
                        0xFF211A30
                    );

                    g.drawString(
                        font, MODULES[i],
                        x + 137, my + 2,
                        0xFFFFFFFF
                    );

                    g.fill(
                        x + 305, my - 1,
                        x + 333, my + 13,
                        enabled[i]
                            ? 0xFFAA44FF
                            : 0xFF51465C
                    );

                    g.drawString(
                        font, enabled[i] ? "ON" : "OFF",
                        x + 310, my + 2,
                        0xFFFFFFFF
                    );
                }
            } else {
                g.drawString(
                    font, "Coming soon...",
                    x + 135, y + 90, 0xFFAA88CC
                );
            }

            g.drawString(
                font, "RIGHT SHIFT  |  Vuzet Client",
                x + 15, y + 215, 0xFFAA88CC
            );

            super.render(g, mouseX, mouseY, delta);
        }

        @Override
        public boolean mouseClicked(
            double mouseX, double mouseY, int button
        ) {
            int x = width / 2 - 180;
            int y = height / 2 - 115;

            for (int i = 0; i < CATEGORIES.length; i++) {
                int cy = y + 45 + i * 28;

                if (mouseX >= x + 14 && mouseX <= x + 105
                    && mouseY >= cy - 5 && mouseY <= cy + 18) {
                    selected = CATEGORIES[i];
                    return true;
                }
            }

            if (selected.equals("Visual")) {
                for (int i = 0; i < MODULES.length; i++) {
                    int my = y + 78 + i * 42;

                    if (mouseX >= x + 125 && mouseX <= x + 345
                        && mouseY >= my - 8 && mouseY <= my + 23) {
                        enabled[i] = !enabled[i];
                        return true;
                    }
                }
            }

            return super.mouseClicked(mouseX, mouseY, button);
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }
    }
}
