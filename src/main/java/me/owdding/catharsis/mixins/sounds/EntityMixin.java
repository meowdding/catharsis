package me.owdding.catharsis.mixins.sounds;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import me.owdding.catharsis.features.blocks.BlockReplacements;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if >= 26.4 {
import java.util.Optional;
import me.owdding.catharsis.features.blocks.BlockSoundDefinition;
import net.minecraft.core.Holder;
//? }

@Mixin(Entity.class)
public class EntityMixin {

    @WrapOperation(
        method = "playStepSound",
        at = @At(
            value = "INVOKE",
            //~ if >= 26.4 ';getStepSound()Lnet/minecraft/sounds/SoundEvent' -> ';stepSound()Ljava/util/Optional'
            target = "Lnet/minecraft/world/level/block/sounds/BlockSoundSet;stepSound()Ljava/util/Optional;"
        )
    )
    //~ if >= 26.4 'SoundEvent' -> 'Optional<Holder<SoundEvent>>' {
    private Optional<Holder<SoundEvent>> catharsis$modifySteapsound(
        BlockSoundSet instance,
        Operation<Optional<Holder<SoundEvent>>> original,
    //~}
        @Local(argsOnly = true) BlockPos pos,
        @Local BlockState blockState
    ) {
        var step = BlockReplacements.getSound(blockState, pos).getStepSound();
        if (step == null) {
            return original.call(instance);
        }
        //~ if >= 26.4 'step' -> 'Optional.ofNullable(BlockSoundDefinition.Companion.holder(step))'
        return Optional.ofNullable(BlockSoundDefinition.Companion.holder(step));
    }

}
