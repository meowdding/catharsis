package me.owdding.catharsis.utils

import com.google.common.cache.Cache
import com.google.common.cache.CacheBuilder
import me.owdding.catharsis.generated.CatharsisParticleInvalidateable
import me.owdding.catharsis.utils.extensions.toBlockPos
import me.owdding.catharsis.utils.extensions.unsafeCast
import me.owdding.ktmodules.AutoCollect
import me.owdding.ktmodules.Module
import net.minecraft.client.particle.Particle
import net.minecraft.core.BlockPos
import tech.thatgravyboat.skyblockapi.api.events.base.Subscription
import tech.thatgravyboat.skyblockapi.api.events.level.ParticleEmitEvent
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toJavaDuration

@Module
object ParticleCache {
    private val cache: Cache<BlockPos, MutableSet<Pair<ParticleState<*>, *>>> = CacheBuilder.newBuilder()
        .expireAfterWrite(3.seconds.toJavaDuration())
        .removalListener<BlockPos, MutableSet<Pair<ParticleState<*>, *>>> {
            it.value.forEach { [key] ->
                key.onStateChange(it.key)
            }
        }
        .build()

    fun hasEffectParticle(pos: BlockPos): Boolean {
        return cache.getIfPresent(pos) != null
    }

    @Subscription
    fun onSpawn(event: ParticleEmitEvent) {
        spawn(event.particle, event.particle.boundingBox.center.toBlockPos())
        spawn(event.particle, event.particle.boundingBox.minPosition.toBlockPos())
        spawn(event.particle, event.particle.boundingBox.maxPosition.toBlockPos())
    }

    fun spawn(particle: Particle, pos: BlockPos) {
        val newStates = CatharsisParticleInvalidateable.collected.filterIsInstance(ParticleState::class.java)
            .filter { it.matchParticle(particle) }
            .mapTo(mutableSetOf()) { it to it.getState(pos) }

        val currentStates = cache.getIfPresent(pos)

        newStates.forEach { [key, state] ->
            if (currentStates?.any { (val first, val second) -> first == key && second != state } == true) {
                key.onStateChange(pos)
            }
        }

        cache.put(
            pos,
            mutableSetOf<Pair<ParticleState<*>, *>>().apply {
                addAll(newStates)
                currentStates?.let(::addAll)
            },
        )
    }

    fun <State> getState(pos: BlockPos, key: ParticleState<State>): State? {
        return cache.getIfPresent(pos)?.let {
            it.firstOrNull { it.first == key }?.second?.unsafeCast()
        }
    }
}

interface ParticleState<State> {
    fun matchParticle(particle: Particle): Boolean
    fun getState(blockPos: BlockPos): State
    fun onStateChange(blockPos: BlockPos)
}

@AutoCollect
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.CLASS)
annotation class ParticleInvalidateable
