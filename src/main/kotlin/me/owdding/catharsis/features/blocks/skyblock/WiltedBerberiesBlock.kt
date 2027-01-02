package me.owdding.catharsis.features.blocks.skyblock

import me.owdding.catharsis.features.blocks.BlockReplacements
import me.owdding.catharsis.utils.ParticleCache
import me.owdding.catharsis.utils.ParticleInvalidateable
import me.owdding.catharsis.utils.ParticleState
import net.minecraft.client.particle.Particle
import net.minecraft.client.renderer.block.BlockAndTintGetter
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleType
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.util.RandomSource
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import tech.thatgravyboat.skyblockapi.api.location.SkyBlockIsland
import tech.thatgravyboat.skyblockapi.helpers.McLevel

object WiltedBerberiesBlock: SkyBlockBlock {
    override val id = "wilted_berberrie_harvestable"
    override val vanillaBlocks = listOf(Blocks.DEAD_BUSH)

    override fun check(
        state: BlockState,
        pos: BlockPos,
        level: BlockAndTintGetter,
        random: RandomSource
    ): Boolean {
        if (!SkyBlockIsland.THE_RIFT.inIsland()) return false
        if (state.`is`(Blocks.DEAD_BUSH)) {
            return ParticleCache.getState(pos, FireworkParticle) == true && ParticleCache.getState(pos, WitchParticle) == true
        }
        return false
    }

    @ParticleInvalidateable
    data object WitchParticle : ParticleState<Boolean> {
        override fun matchParticle(particle: Particle, type: ParticleType<*>?, options: ParticleOptions?): Boolean {
            if (!SkyBlockIsland.THE_RIFT.inIsland()) return false
            return type == ParticleTypes.WITCH
        }

        override fun getState(blockPos: BlockPos): Boolean {
            return McLevel[blockPos].block in vanillaBlocks
        }

        override fun onStateChange(blockPos: BlockPos) {
            BlockReplacements.markChunkSectionDirty(blockPos)
        }
    }

    @ParticleInvalidateable
    data object FireworkParticle : ParticleState<Boolean> {
        override fun matchParticle(particle: Particle, type: ParticleType<*>?, options: ParticleOptions?): Boolean {
            if (!SkyBlockIsland.THE_RIFT.inIsland()) return false
            return type == ParticleTypes.FIREWORK
        }

        override fun getState(blockPos: BlockPos): Boolean {
            return McLevel[blockPos].block in vanillaBlocks
        }

        override fun onStateChange(blockPos: BlockPos) {
            BlockReplacements.markChunkSectionDirty(blockPos)
        }
    }
}
