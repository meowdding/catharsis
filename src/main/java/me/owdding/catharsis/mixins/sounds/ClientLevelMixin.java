package me.owdding.catharsis.mixins.sounds;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import me.owdding.catharsis.features.blocks.BlockReplacements;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//? if >= 26.3 {
import net.minecraft.client.multiplayer.ClientLevel;

import java.util.Optional;

@Mixin(ClientLevel.class)
public class ClientLevelMixin {

    @WrapOperation(
        method = "playBreakingSound",
        //~ if >= 26.4 'getHitSound()Lnet/minecraft/sounds/SoundEvent;' -> 'hitSound()Ljava/util/Optional;'
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/sounds/BlockSoundSet;hitSound()Ljava/util/Optional;")
    )
    //~ if >= 26.4 'SoundEvent' -> 'Optional<Holder<SoundEvent>>'
    private Optional<Holder<SoundEvent>> catharsis$modifyBlockBlockSoundSet(BlockSoundSet instance, Operation<Optional<Holder<SoundEvent>>> original, @Local(argsOnly = true) BlockPos pos, @Local BlockState blockState) {
        var hit = BlockReplacements.getSound(blockState, pos).getHitSound();
        if (hit == null) {
            return original.call(instance);
        }
        //~ if >= 26.4 '((' -> 'Optional.of(Holder.direct('
        return Optional.of(Holder.direct(hit));
    }

}
//?} else {
/*import net.minecraft.client.multiplayer.MultiPlayerGameMode;

@Mixin(MultiPlayerGameMode.class)
public class ClientLevelMixin {

    @WrapOperation(
        method = "continueDestroyBlock",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/sounds/BlockSoundSet;getHitSound()Lnet/minecraft/sounds/SoundEvent;")
    )
    private SoundEvent catharsis$modifyBlockBlockSoundSet(BlockSoundSet instance, Operation<SoundEvent> original, @Local(argsOnly = true) BlockPos pos, @Local BlockState blockState) {
        var hit = BlockReplacements.getSound(blockState, pos).getHitSound();
        if (hit == null) {
            return original.call(instance);
        }
        return hit;
    }

}*///?}
