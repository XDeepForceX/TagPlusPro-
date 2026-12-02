package com.tagplus.pet;

import net.minecraft.util.Identifier;

public enum PetType {
    NONE("none", "None", null, false, false, false),
    CAT("cat", "Cat", tex("pet_cat"), false, false, false),
    DOG("dog", "Dog", tex("pet_dog"), false, false, false),
    GHOST("ghost", "Ghost", tex("pet_ghost"), false, true, true),
    MINI_DRAGON("mini_dragon", "Mini Dragon", tex("pet_mini_dragon"), true, true, false),
    FOX("fox", "Fox", tex("pet_fox"), false, false, false),
    AXOLOTL("axolotl", "Axolotl", tex("pet_axolotl"), false, false, false),
    SLIME("slime", "Slime", tex("pet_slime"), false, false, true),
    ALLAY("allay", "Allay", tex("pet_allay"), true, true, true),
    MINI_CREEPER("mini_creeper", "Mini Creeper", tex("pet_mini_creeper"), false, false, false),
    OWL("owl", "Owl", tex("pet_owl"), true, false, false),
    BAT("bat", "Bat", tex("pet_bat"), true, true, false),
    BEE("bee", "Bee", tex("pet_bee"), true, true, true),
    MINI_GOLEM("mini_golem", "Mini Golem", tex("pet_mini_golem"), false, false, false);

    private final String id;
    private final String displayName;
    private final Identifier texture;
    private final boolean winged;
    private final boolean hovering;
    private final boolean translucent;

    PetType(String id, String displayName, Identifier texture, boolean winged, boolean hovering, boolean translucent) {
        this.id = id;
        this.displayName = displayName;
        this.texture = texture;
        this.winged = winged;
        this.hovering = hovering;
        this.translucent = translucent;
    }

    private static Identifier tex(String name) {
        return Identifier.of("tagplus", "textures/pets/" + name + ".png");
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public Identifier getTexture() { return texture; }
    public boolean isWinged() { return winged; }
    public boolean isHovering() { return hovering; }
    public boolean isTranslucent() { return translucent; }

    public PetType next() {
        PetType[] vals = values();
        return vals[(this.ordinal() + 1) % vals.length];
    }
}
