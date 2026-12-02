package com.tagplus.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.tagplus.pet.PetType;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class TagPlusConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("tagplus.json");

    public boolean hdNametagEnabled = true;
    public boolean showHealthAndPing = true;
    public NametagEffect nametagEffect = NametagEffect.FIRE;
    public PetType shoulderPet = PetType.MINI_DRAGON;
    public boolean armorCracksEnabled = true;
    public boolean linearMipmapFiltering = true;

    private static TagPlusConfig instance;

    public static TagPlusConfig get() {
        if (instance == null) {
            instance = load();
        }
        return instance;
    }

    public static TagPlusConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                String json = Files.readString(CONFIG_PATH);
                TagPlusConfig loaded = GSON.fromJson(json, TagPlusConfig.class);
                if (loaded != null) {
                    if (loaded.nametagEffect == null) loaded.nametagEffect = NametagEffect.NONE;
                    if (loaded.shoulderPet == null) loaded.shoulderPet = PetType.NONE;
                    return loaded;
                }
            } catch (Exception ignored) {
            }
        }
        TagPlusConfig defaults = new TagPlusConfig();
        defaults.save();
        return defaults;
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(this));
        } catch (IOException ignored) {
        }
    }
}
