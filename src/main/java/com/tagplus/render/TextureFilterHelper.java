package com.tagplus.render;

import net.minecraft.util.Identifier;

/**
 * In Minecraft 1.21.11, all TagPlus HD 64x64 and 128x128 textures ship with matching
 * .png.mcmeta metadata ("blur": true, "clamp": true), which Minecraft's ResourceTexture
 * pipeline natively applies for smooth bilinear filtering and clamped UVs without seams.
 */
public final class TextureFilterHelper {
    private TextureFilterHelper() {}

    public static void ensureLoaded(Identifier textureId) {
        // Filtering and CLAMP_TO_EDGE are handled natively via each texture's .png.mcmeta
    }
}
