package com.smailmod.core;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/** Saves settings as JSON profiles: config/smailmod/profiles/<name>.json */
public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static String active = "default";

    private static Path dir() { return FabricLoader.getInstance().getConfigDir().resolve("smailmod"); }
    private static Path profiles() { return dir().resolve("profiles"); }
    private static Path file(String name) { return profiles().resolve(name + ".json"); }

    public static void load() {
        try {
            Files.createDirectories(profiles());
            Path a = dir().resolve("active.txt");
            if (Files.exists(a)) active = Files.readString(a).trim();
            if (active.isEmpty()) active = "default";
        } catch (IOException ignored) {}
        loadProfile(active);
    }

    public static void loadProfile(String name) {
        active = name;
        ModuleManager.resetAll();
        Path f = file(name);
        if (!Files.exists(f)) { save(); return; }
        try {
            JsonObject root = JsonParser.parseString(Files.readString(f)).getAsJsonObject();
            for (Module m : ModuleManager.ALL) {
                if (!root.has(m.id)) continue;
                JsonObject jm = root.getAsJsonObject(m.id);
                if (jm.has("enabled")) m.enabled = jm.get("enabled").getAsBoolean();
                if (jm.has("bind")) m.bind = jm.get("bind").getAsInt();
                for (Setting s : m.settings)
                    if (jm.has(s.key)) s.setValue(jm.get(s.key).getAsDouble());
            }
        } catch (Exception e) {
            System.err.println("[SmailMod] Failed to read profile " + name + ": " + e);
        }
    }

    public static void save() {
        try {
            Files.createDirectories(profiles());
            JsonObject root = new JsonObject();
            for (Module m : ModuleManager.ALL) {
                JsonObject jm = new JsonObject();
                jm.addProperty("enabled", m.enabled);
                jm.addProperty("bind", m.bind);
                for (Setting s : m.settings) jm.addProperty(s.key, s.value);
                root.add(m.id, jm);
            }
            Files.writeString(file(active), GSON.toJson(root));
            Files.writeString(dir().resolve("active.txt"), active);
        } catch (IOException e) {
            System.err.println("[SmailMod] Failed to save: " + e);
        }
    }

    public static List<String> listProfiles() {
        List<String> out = new ArrayList<>();
        try (var s = Files.list(profiles())) {
            s.map(p -> p.getFileName().toString()).filter(n -> n.endsWith(".json"))
                    .map(n -> n.substring(0, n.length() - 5)).sorted().forEach(out::add);
        } catch (IOException ignored) {}
        if (!out.contains(active)) out.add(active);
        return out;
    }

    public static void createProfile() {
        save();
        List<String> existing = listProfiles();
        int i = 2;
        while (existing.contains("profile" + i)) i++;
        active = "profile" + i;
        save();
    }

    public static void nextProfile() {
        save();
        List<String> l = listProfiles();
        loadProfile(l.get((l.indexOf(active) + 1) % l.size()));
        save();
    }

    public static void resetCurrent() { ModuleManager.resetAll(); save(); }

    private ConfigManager() {}
}
