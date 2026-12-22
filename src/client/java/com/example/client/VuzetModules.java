package com.example.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Vuzet Client module registry.
 *
 * This class stores module names, categories and enabled states.
 * It does not implement the in-game visual effects yet.
 */
public final class VuzetModules {

    public enum Category {
        VISUAL,
        HUD,
        UTILITIES,
        MOVEMENT,
        COSMETICS,
        OTHER
    }

    public static final class Module {
        private final String name;
        private final Category category;
        private boolean enabled;

        private Module(String name, Category category) {
            this.name = name;
            this.category = category;
            this.enabled = false;
        }

        public String getName() {
            return name;
        }

        public Category getCategory() {
            return category;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public void toggle() {
            this.enabled = !this.enabled;
        }
    }

    private static final List<Module> MODULES = new ArrayList<>();

    static {
        // Visual
        register("ChinaHat", Category.VISUAL);
        register("JumpCircle", Category.VISUAL);
        register("Trails", Category.VISUAL);

        // HUD
        register("FPS", Category.HUD);
        register("Ping", Category.HUD);
        register("Coordinates", Category.HUD);
        register("Keystrokes", Category.HUD);

        // Utilities
        register("ArmorHUD", Category.UTILITIES);
        register("Crosshair", Category.UTILITIES);
        register("Notifications", Category.UTILITIES);

        // Movement (display/helper options only)
        register("SprintStatus", Category.MOVEMENT);
        register("JumpDisplay", Category.MOVEMENT);

        // Cosmetics
        register("Cape", Category.COSMETICS);
        register("Particles", Category.COSMETICS);

        // Other
        register("WelcomeMessage", Category.OTHER);
    }

    private VuzetModules() {
        // Utility class
    }

    private static void register(String name, Category category) {
        MODULES.add(new Module(name, category));
    }

    public static List<Module> getAll() {
        return Collections.unmodifiableList(MODULES);
    }

    public static List<Module> getByCategory(Category category) {
        List<Module> result = new ArrayList<>();

        for (Module module : MODULES) {
            if (module.getCategory() == category) {
                result.add(module);
            }
        }

        return Collections.unmodifiableList(result);
    }

    public static Module get(String name) {
        for (Module module : MODULES) {
            if (module.getName().equalsIgnoreCase(name)) {
                return module;
            }
        }

        return null;
    }

    public static void setEnabled(String name, boolean enabled) {
        Module module = get(name);

        if (module != null) {
            module.setEnabled(enabled);
        }
    }

    public static void toggle(String name) {
        Module module = get(name);

        if (module != null) {
            module.toggle();
        }
    }

    public static boolean isEnabled(String name) {
        Module module = get(name);
        return module != null && module.isEnabled();
    }
}
