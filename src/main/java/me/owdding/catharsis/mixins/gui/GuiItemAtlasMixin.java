package me.owdding.catharsis.mixins.gui;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import me.owdding.catharsis.features.misc.AnimatableSimpleTexture;
import net.minecraft.client.gui.render.DynamicAtlasAllocator;
import net.minecraft.client.gui.render.GuiItemAtlas;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(GuiItemAtlas.class)
public class GuiItemAtlasMixin {

    @WrapOperation(method = "getOrUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/DynamicAtlasAllocator;getOrAllocate(Ljava/lang/Object;Z)Lnet/minecraft/client/gui/render/DynamicAtlasAllocator$Slot;"))
    public <Key> DynamicAtlasAllocator.@Nullable Slot test(
        DynamicAtlasAllocator<Key> instance, Key key, boolean discardAfterFrame, Operation<DynamicAtlasAllocator.Slot> original,
        @Local TrackingItemStackRenderState state
    ) {
        if (state.getModelIdentity() instanceof List<?> list) {
            for (var element : list) {
                if (!(element instanceof PlayerSkinRenderCache.RenderInfo info)) continue;
                if (AnimatableSimpleTexture.isAnimated(info.playerSkin().body().texturePath())) {
                    return original.call(instance, key, true);
                }
            }
        }
        return original.call(instance, key, discardAfterFrame);
    }

}
