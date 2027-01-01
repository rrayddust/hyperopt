package com.hyperopt.mixin;

import com.hyperopt.config.HyperOptConfig;
import com.hyperopt.util.ISmartSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(TextureMap.class)
public abstract class MixinTextureMapSmartAnim {

    @Redirect(
        method = "updateAnimations",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;updateAnimation()V"
        )
    )
    private void hyperopt$onlyUpdateVisible(TextureAtlasSprite sprite) {
        if (!HyperOptConfig.smartAnimations || ((ISmartSprite) sprite).hyperopt$consumeActive()) {
            sprite.updateAnimation();
        }
    }
}
