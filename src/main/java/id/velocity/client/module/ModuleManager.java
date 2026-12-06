package id.velocity.client.module;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir().resolve("velocityclient.json");
    private final List<Module> modules = new ArrayList<>();

    public ModuleManager() {
        register(new Module("fps", "FPS", "Displays the current frame rate", ModuleCategory.HUD, true));
        register(new Module("cps", "CPS", "Displays left and right clicks per second", ModuleCategory.HUD, true));
        register(new Module("coordinates", "Coordinates", "Displays your XYZ position", ModuleCategory.HUD, true));
        register(new Module("keystrokes", "Keystrokes", "Displays WASD and mouse button states", ModuleCategory.HUD, true));
        register(new Module("touch_button", "Touch GUI Button", "Shows the small on-screen Click GUI button", ModuleCategory.UTILITY, true));
        load();
    }

    private void register(Module module) { modules.add(module); }

    public List<Module> all() { return Collections.unmodifiableList(modules); }

    public List<Module> byCategory(ModuleCategory category) {
        return modules.stream().filter(module -> module.category() == category).toList();
    }

    public Module get(String id) {
        return modules.stream().filter(module -> module.id().equals(id)).findFirst().orElse(null);
    }

    public boolean enabled(String id) {
        Module module = get(id);
        return module != null && module.isEnabled();
    }

    public void save() {
        JsonObject root = new JsonObject();
        JsonObject states = new JsonObject();
        for (Module module : modules) states.addProperty(module.id(), module.isEnabled());
        root.add("modules", states);
        try {
            Files.createDirectories(CONFIG.getParent());
            Files.writeString(CONFIG, GSON.toJson(root), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            System.err.println("[Velocity] Could not save config: " + exception.getMessage());
        }
    }

    private void load() {
        if (!Files.isRegularFile(CONFIG)) return;
        try {
            JsonObject root = GSON.fromJson(Files.readString(CONFIG, StandardCharsets.UTF_8), JsonObject.class);
            if (root == null || !root.has("modules") || !root.get("modules").isJsonObject()) return;
            JsonObject states = root.getAsJsonObject("modules");
            for (Module module : modules) {
                JsonElement value = states.get(module.id());
                if (value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean()) {
                    module.setEnabled(value.getAsBoolean());
                }
            }
        } catch (Exception exception) {
            System.err.println("[Velocity] Could not read config: " + exception.getMessage());
        }
    }
}
