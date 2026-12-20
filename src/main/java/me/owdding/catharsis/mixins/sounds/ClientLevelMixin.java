package me.owdding.catharsis.mixins.sounds;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import me.owdding.catharsis.features.blocks.BlockReplacements;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//? if >= 26.3 {
import net.minecraft.client.multiplayer.ClientLevel;

@Mixin(ClientLevel.class)
public class ClientLevelMixin {

    @WrapOperation(
        method = "playBreakingSound",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/sounds/BlockSoundSet;getHitSound()Lnet/minecraft/sounds/SoundEvent;")
    )
    private SoundEvent catharsis$modifyBlockBlockSoundSet(BlockSoundSet instance, Operation<SoundEvent> original, @Local(argsOnly = true) BlockPos pos, @Local BlockState blockState) {
        var hit = BlockReplacements.getSound(blockState, pos).getHitSound();
        if (hit == null) {
            return original.call(instance);
        }
        return hit;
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
