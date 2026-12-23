package me.owdding.catharsis.mixins.sounds;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import me.owdding.catharsis.features.blocks.BlockReplacements;
import net.minecraft.client.renderer.LevelEventHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if >= 26.4 {
import java.util.Optional;
import net.minecraft.core.Holder;
//? }

@Mixin(LevelEventHandler.class)
public class LevelEventHandlerMixin {

    @WrapOperation(
        method = "levelEvent",
        at = @At(
            value = "INVOKE",
            //~ if >= 26.4 'getBreakSound()Lnet/minecraft/sounds/SoundEvent;' -> 'breakSound()Ljava/util/Optional;'
            target = "Lnet/minecraft/world/level/block/sounds/BlockSoundSet;breakSound()Ljava/util/Optional;"
        )
    )
    //~ if >= 26.4 'SoundEvent' -> 'Optional<Holder<SoundEvent>>'
    private Optional<Holder<SoundEvent>> catharsis$modifyBlockBlockSoundSet(BlockSoundSet instance, Operation<Optional<Holder<SoundEvent>>> original, @Local(argsOnly = true) BlockPos pos, @Local BlockState blockState) {
        var breakSound = BlockReplacements.getSound(blockState, pos).getBreakSound();
        if (breakSound == null) {
            return original.call(instance);
        }
        //~ if >= 26.4 '((' -> 'Optional.of(Holder.direct('
        return Optional.of(Holder.direct(breakSound));
    }

}
