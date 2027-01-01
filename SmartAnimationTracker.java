package com.hyperopt.util;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import java.util.HashSet;
import java.util.Set;

public final class SmartAnimationTracker {

    private static final ThreadLocal<Set<TextureAtlasSprite>> CHUNK_BUILD_SPRITES = new ThreadLocal<>();

    public static void beginChunkBuild() {
        CHUNK_BUILD_SPRITES.set(new HashSet<>());
    }

    public static Set<TextureAtlasSprite> endChunkBuild() {
        Set<TextureAtlasSprite> sprites = CHUNK_BUILD_SPRITES.get();
        CHUNK_BUILD_SPRITES.remove();
        return sprites;
    }

    public static void recordSprite(TextureAtlasSprite sprite) {
        if (sprite == null || !sprite.hasAnimationMetadata()) return;

        Set<TextureAtlasSprite> current = CHUNK_BUILD_SPRITES.get();
        if (current != null) {
            current.add(sprite);
        } else {
            ((ISmartSprite) sprite).hyperopt$markActive();
        }
    }
}
