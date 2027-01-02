package me.owdding.catharsis.features.blocks.replacements.conditions

import com.mojang.serialization.MapCodec
import me.owdding.catharsis.features.item.DataComponentPredicates
import net.minecraft.client.renderer.block.BlockAndTintGetter
import net.minecraft.core.BlockPos
import net.minecraft.core.component.predicates.DataComponentPredicate
import net.minecraft.util.RandomSource
import net.minecraft.world.level.block.state.BlockState

data class BlockEntityComponentPredicate(val dataComponentPredicate: DataComponentPredicate) : BlockCondition {
    override val codec: MapCodec<out BlockCondition> = CODEC

    override fun check(
        state: BlockState,
        pos: BlockPos,
        level: BlockAndTintGetter,
        random: RandomSource,
    ): Boolean {
        val blockEntity = level.getBlockEntity(pos) ?: return false
        return dataComponentPredicate.matches(blockEntity.collectComponents())
    }

    companion object {
        val CODEC: MapCodec<BlockEntityComponentPredicate> = DataComponentPredicates.CODEC.xmap(::BlockEntityComponentPredicate, BlockEntityComponentPredicate::dataComponentPredicate)
    }
}
