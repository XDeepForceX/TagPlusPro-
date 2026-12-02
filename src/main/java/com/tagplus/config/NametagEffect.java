package com.tagplus.config;

import net.minecraft.util.Identifier;

public enum NametagEffect {
    NONE("none", "None", null),
    FIRE("fire", "Fire", Identifier.of("tagplus", "textures/effects/effect_fire.png")),
    WATER("water", "Water", Identifier.of("tagplus", "textures/effects/effect_water.png")),
    SOUL_FIRE("soul_fire", "Soul Fire", Identifier.of("tagplus", "textures/effects/effect_soul_fire.png")),
    LIGHTNING("lightning", "Lightning", Identifier.of("tagplus", "textures/effects/effect_lightning.png")),
    MAGIC("magic", "Magic Aura", Identifier.of("tagplus", "textures/effects/effect_magic.png"));

    private final String id;
    private final String displayName;
    private final Identifier texture;

    NametagEffect(String id, String displayName, Identifier texture) {
        this.id = id;
        this.displayName = displayName;
        this.texture = texture;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public Identifier getTexture() { return texture; }

    public NametagEffect next() {
        NametagEffect[] vals = values();
        return vals[(this.ordinal() + 1) % vals.length];
    }
}
