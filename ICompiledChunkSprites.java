package com.hyperopt.util;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import java.util.Set;

public interface ICompiledChunkSprites {
    Set<TextureAtlasSprite> hyperopt$getVisibleSprites();
    void hyperopt$setVisibleSprites(Set<TextureAtlasSprite> sprites);
}
