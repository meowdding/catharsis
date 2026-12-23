package me.owdding.catharsis.mixins.textures;

import me.owdding.catharsis.features.misc.AnimatableSimpleTexture;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AtlasManager.class)
public class AtlasManagerMixin {

    @Inject(
        method = "tick",
        at = @At("RETURN")
    )
    public void tick(CallbackInfo ci) {
        AnimatableSimpleTexture.INSTANCE.tick();
    }

}
