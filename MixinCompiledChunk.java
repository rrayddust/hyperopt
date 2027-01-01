package com.hyperopt.mixin;

import com.hyperopt.util.ICompiledChunkSprites;
import net.minecraft.client.renderer.chunk.CompiledChunk;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.Set;

@Mixin(CompiledChunk.class)
public abstract class MixinCompiledChunk implements ICompiledChunkSprites {

    @Unique
    private Set<TextureAtlasSprite> hyperopt$visibleSprites;

    @Override
    public Set<TextureAtlasSprite> hyperopt$getVisibleSprites() {
        return this.hyperopt$visibleSprites;
    }

    @Override
    public void hyperopt$setVisibleSprites(Set<TextureAtlasSprite> sprites) {
        this.hyperopt$visibleSprites = (sprites == null || sprites.isEmpty()) ? null : sprites;
    }
}
