package me.owdding.catharsis.mixins.sounds;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import me.owdding.catharsis.features.blocks.BlockReplacements;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if >= 26.4 {
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.sounds.BlockSoundSet;//?}

@Mixin(BlockItem.class)
public class BlockItemMixin {

    @WrapOperation(
        method = "place",
        at = @At(
            value = "INVOKE",
            //~ if >= 26.4 '(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/sounds/SoundEvent;' -> '(Lnet/minecraft/world/level/block/sounds/BlockSoundSet;)Lnet/minecraft/core/Holder;'
            target = "Lnet/minecraft/world/item/BlockItem;getPlaceSound(Lnet/minecraft/world/level/block/sounds/BlockSoundSet;)Lnet/minecraft/core/Holder;"
        )
    )
    //~ if >= 26.4 'SoundEvent' -> 'Holder<SoundEvent>', 'BlockState soundSet' -> 'BlockSoundSet soundSet'
    Holder<SoundEvent> catharsis$place(BlockItem instance, BlockSoundSet soundSet, Operation<Holder<SoundEvent>> original,
        @Local BlockPos blockPos
        //? if >= 26.4
        , @Local(ordinal = 1) BlockState blockState
    ) {
        //~ if >= 26.4 'soundSet' -> 'blockState'
        var place = BlockReplacements.getSound(blockState, blockPos).getPlaceSound();
        if (place == null) {
            return original.call(instance, soundSet);
        }
        //~ if >= 26.4 '(' -> 'Holder.direct('
        return Holder.direct(place);
    }

}
