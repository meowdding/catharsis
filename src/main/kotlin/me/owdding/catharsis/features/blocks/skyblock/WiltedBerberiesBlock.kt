package me.owdding.catharsis.features.blocks.skyblock

import me.owdding.catharsis.features.blocks.BlockReplacements
import me.owdding.catharsis.utils.ParticleCache
import me.owdding.catharsis.utils.ParticleInvalidateable
import me.owdding.catharsis.utils.ParticleState
import net.minecraft.client.particle.FireworkParticles
import net.minecraft.client.particle.Particle
import net.minecraft.client.renderer.block.BlockAndTintGetter
import net.minecraft.core.BlockPos
import net.minecraft.util.RandomSource
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import tech.thatgravyboat.skyblockapi.api.location.SkyBlockIsland
import tech.thatgravyboat.skyblockapi.helpers.McLevel

@ParticleInvalidateable
object WiltedBerberiesBlock: SkyBlockBlock, ParticleState<Boolean> {
    override val id = "wilted_ber"
    override val vanillaBlocks = listOf(Blocks.DEAD_BUSH)

    override fun check(
        state: BlockState,
        pos: BlockPos,
        level: BlockAndTintGetter,
        random: RandomSource
    ): Boolean {
        if (!SkyBlockIsland.THE_RIFT.inIsland()) return false
        if (state.`is`(Blocks.DEAD_BUSH)) {
            return ParticleCache.getState(pos, this) == true
        }
        return false
    }

    override fun matchParticle(particle: Particle): Boolean {
        if (!SkyBlockIsland.THE_RIFT.inIsland()) return false
        return particle is FireworkParticles.Starter
    }

    override fun getState(blockPos: BlockPos): Boolean {
        return McLevel[blockPos].block in vanillaBlocks
    }

    override fun onStateChange(blockPos: BlockPos) {
        BlockReplacements.markChunkSectionDirty(blockPos)
    }

}
