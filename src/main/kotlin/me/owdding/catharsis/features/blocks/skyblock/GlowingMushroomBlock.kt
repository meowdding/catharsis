package me.owdding.catharsis.features.blocks.skyblock

import me.owdding.catharsis.features.blocks.BlockReplacements
import me.owdding.catharsis.utils.ParticleCache
import me.owdding.catharsis.utils.ParticleInvalidateable
import me.owdding.catharsis.utils.ParticleState
import net.minecraft.client.particle.Particle
import net.minecraft.client.particle.SpellParticle
import net.minecraft.client.renderer.block.BlockAndTintGetter
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleType
import net.minecraft.util.RandomSource
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import tech.thatgravyboat.skyblockapi.api.location.SkyBlockIsland
import tech.thatgravyboat.skyblockapi.helpers.McLevel

@ParticleInvalidateable
object GlowingMushroom : SkyBlockBlock, ParticleState<Boolean> {
    override val id = "glowing_mushroom"
    override val vanillaBlocks = listOf(Blocks.BROWN_MUSHROOM, Blocks.RED_MUSHROOM)

    override fun check(
        state: BlockState,
        pos: BlockPos,
        level: BlockAndTintGetter,
        random: RandomSource
    ): Boolean {
        if (!SkyBlockIsland.THE_BARN.inIsland()) return false
        if (state.`is`(Blocks.BROWN_MUSHROOM) || state.`is`(Blocks.RED_MUSHROOM)) {
            return ParticleCache.getState(pos, this) == true
        }
        return false
    }

    override fun matchParticle(particle: Particle, type: ParticleType<*>?, options: ParticleOptions?): Boolean {
        if (!SkyBlockIsland.THE_BARN.inIsland()) return false
        return particle is SpellParticle && particle.alpha == 1f
    }

    override fun getState(blockPos: BlockPos): Boolean {
        return McLevel[blockPos].block in vanillaBlocks
    }

    override fun onStateChange(blockPos: BlockPos) {
        BlockReplacements.markChunkSectionDirty(blockPos)
    }

}
