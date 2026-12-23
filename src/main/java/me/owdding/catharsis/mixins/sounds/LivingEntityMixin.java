package me.owdding.catharsis.mixins.sounds;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import me.owdding.catharsis.features.blocks.BlockReplacements;
import me.owdding.catharsis.features.blocks.BlockSoundDefinition;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if >= 26.4 {
import java.util.Optional;
import net.minecraft.core.Holder;
//? }

@Mixin(LivingEntity.class)
public class LivingEntityMixin {

    @ModifyExpressionValue(
        method = "playBlockFallSound",
        at = @At(value = "NEW", target = "(III)Lnet/minecraft/core/BlockPos;")
    )
    public BlockPos catharsis$blockpos(BlockPos original, @Share("position") LocalRef<BlockPos> blockPos) {
        blockPos.set(original);
        return original;
    }

    @WrapOperation(
        method = "playBlockFallSound",
        //~ if >= 26.4 ';getFallSound()Lnet/minecraft/sounds/SoundEvent' -> ';fallSound()Ljava/util/Optional'
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/sounds/BlockSoundSet;fallSound()Ljava/util/Optional;")
    )
    //~ if >= 26.4 'SoundEvent' -> 'Optional<Holder<SoundEvent>>' {
    public Optional<Holder<SoundEvent>> catharsis$modifySound(
        BlockSoundSet instance,
        Operation<Optional<Holder<SoundEvent>>> original,
    //~}
        @Share("position") LocalRef<BlockPos> blockPos,
        @Local BlockState blockState
    ) {
        var fall = BlockReplacements.getSound(blockState, blockPos.get()).getFallSound();
        if (fall == null) {
            return original.call(instance);
        }
        //~ if >= 26.4 'fall' -> 'Optional.ofNullable(BlockSoundDefinition.Companion.holder(fall))'
        return Optional.ofNullable(BlockSoundDefinition.Companion.holder(fall));
    }


}
