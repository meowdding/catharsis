package me.owdding.catharsis.mixins.block;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import me.owdding.catharsis.hooks.block.BlockEntityAccessor;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockEntityRenderDispatcher.class)
public class BlockEntityRendererMixin {

    @ModifyReturnValue(method = "tryExtractRenderState", at = @At(value = "RETURN"))
    private <E extends BlockEntity, S extends BlockEntityRenderState> @Nullable S tryExtractRenderState(
        @Nullable S original,
        @Local(argsOnly = true) E blockEntity
    ) {
        if (blockEntity instanceof BlockEntityAccessor blockAccessor && blockAccessor.catharsis$hasBakedModel()) {
            return null;
        }
        return original;
    }
}
