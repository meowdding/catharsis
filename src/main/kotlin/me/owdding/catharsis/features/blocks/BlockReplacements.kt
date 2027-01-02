package me.owdding.catharsis.features.blocks

import com.google.common.cache.Cache
import com.google.common.cache.CacheBuilder
import com.google.common.collect.MultimapBuilder
import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import com.mojang.serialization.Codec
import me.owdding.catharsis.Catharsis
import me.owdding.catharsis.features.blocks.replacements.ConditionalBlockReplacement
import me.owdding.catharsis.features.blocks.replacements.LayeredBlockReplacements
import me.owdding.catharsis.features.blocks.skyblock.SkyBlockBlockRegistry
import me.owdding.catharsis.generated.CatharsisCodecs
import me.owdding.catharsis.utils.CatharsisLogger
import me.owdding.catharsis.utils.CatharsisLogger.Companion.featureLogger
import me.owdding.catharsis.utils.types.fabric.PreparingModelLoadingPlugin
import me.owdding.ktmodules.Module
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin
import net.minecraft.client.renderer.block.dispatch.BlockStateModel
import net.minecraft.core.BlockPos
import net.minecraft.core.SectionPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.FileToIdConverter
import net.minecraft.resources.Identifier
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import tech.thatgravyboat.skyblockapi.api.area.dungeon.DungeonFloor
import tech.thatgravyboat.skyblockapi.api.events.base.Subscription
import tech.thatgravyboat.skyblockapi.api.events.dungeon.DungeonEnterEvent
import tech.thatgravyboat.skyblockapi.api.events.level.BlockChangeEvent
import tech.thatgravyboat.skyblockapi.helpers.McClient
import tech.thatgravyboat.skyblockapi.helpers.McLevel
import tech.thatgravyboat.skyblockapi.platform.Identifiers
import tech.thatgravyboat.skyblockapi.utils.extentions.filterValuesNotNull
import tech.thatgravyboat.skyblockapi.utils.json.Json.toDataOrThrow
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executor
import kotlin.jvm.optionals.getOrNull
import kotlin.time.Duration.Companion.minutes
import kotlin.time.toJavaDuration

@Module
object BlockReplacements : PreparingModelLoadingPlugin<Map<Block, LayeredBlockReplacements>>, CatharsisLogger by Catharsis.featureLogger() {
    init {
        register()
    }

    private val logger: CatharsisLogger = this
    val blockReplacementConverter: FileToIdConverter = FileToIdConverter.json("catharsis/block_replacements")
    val blockStateConverter: FileToIdConverter = FileToIdConverter.json("catharsis/virtual_block_states")
    val vanillaBlockStateConverter: FileToIdConverter = FileToIdConverter.json("blockstates")
    val minecraftStateConverter: FileToIdConverter = FileToIdConverter.json("blockstates")
    private val gson = GsonBuilder().create()

    val blockDefinitionCodec: Codec<BlockReplacement.Completable> = BlockStateDefinitions.CODEC.codec()
    val virtualBlockStateCodec: Codec<VirtualBlockStateDefinition> = CatharsisCodecs.VirtualBlockStateDefinitionCodec.codec()

    private val sounds: MutableMap<Block, BakedSoundDefinition> = mutableMapOf()
    private val displays: MutableMap<Block, BakedDisplayDefinition> = mutableMapOf()
    private val blocks: MutableMap<Block, BlockReplacement> = mutableMapOf()

    val blocksCache: Cache<BlockPos, BlockState> = CacheBuilder.newBuilder().maximumSize(1000).expireAfterWrite(5.minutes.toJavaDuration()).build<BlockPos, BlockState>()
    private val blockToListen: MutableSet<Block> = mutableSetOf()
    private val usedDungeonFloors = mutableSetOf<DungeonFloor>()

    @JvmStatic
    fun getSound(state: BlockState, pos: BlockPos): BlockSoundDefinition = sounds[state.block]?.select(state, pos) ?: BlockSoundDefinition.DEFAULT

    @JvmStatic
    fun getDisplay(state: BlockState, pos: BlockPos): BlockDisplayDefinition? = displays[state.block]?.select(state, pos)

    @Subscription
    private fun onBlockChange(event: BlockChangeEvent) {
        if (!McLevel.hasLevel) return

        if (event.state.block in blockToListen) {
            val oldState = McLevel[event.pos]
            if (event.state != oldState) {
                blocksCache.put(event.pos, oldState)
            }
        }
    }

    override fun prepare(
        resourceManager: ResourceManager,
        executor: Executor,
    ): CompletableFuture<Map<Block, LayeredBlockReplacements>> {
        return CompletableFuture.supplyAsync(
            { loadBlockReplacements(resourceManager) },
            executor,
        ).thenApplyAsync(
            { map -> loadBlockStates(resourceManager, map) },
            executor,
        ).whenComplete { _, throwable ->
            if (throwable != null) {
                Catharsis.error("Failed to prepare block replacements!", throwable)
            }
        }
    }

    fun loadBlockReplacements(resourceManager: ResourceManager): Map<Identifier, LayeredBlockReplacements.Completable> {
        val multiMap = MultimapBuilder.hashKeys().arrayListValues().build<Identifier, BlockReplacement.Completable>()
        blockReplacementConverter.listMatchingResourceStacks(resourceManager).forEach { (id, value) ->
            val replacements = value.mapNotNull {
                logger.runCatching("Error loading block replacement definition $id") {
                    it.openAsReader().use { reader ->
                        gson.fromJson(reader, JsonElement::class.java).toDataOrThrow(blockDefinitionCodec)
                    }
                }
            }
            multiMap.putAll(
                blockReplacementConverter.fileToId(id).let {
                    if (it.path.contains('/')) {
                        return@let Identifiers.of(it.path.substringBefore("/"), it.path.substringAfter("/"))
                    }

                    logger.warn("Found simple block replacement ($id), consider migrating to the complex format due to possible conflicts!")
                    it
                },
                replacements,
            )
        }

        return multiMap.asMap().mapValues { (_, value) -> LayeredBlockReplacements.Completable(value.toList()) }
    }

    fun loadBlockStates(resourceManager: ResourceManager, map: Map<Identifier, LayeredBlockReplacements.Completable>): Map<Block, LayeredBlockReplacements> {
        val entries = buildMap {
            listOf(vanillaBlockStateConverter, blockStateConverter).forEach { converter ->
                putAll(
                    converter.listMatchingResources(resourceManager).mapNotNull { (id, resource) ->
                        logger.runCatching("Error loading virtual block state $id") {
                            resource.openAsReader().use { reader ->
                                converter.fileToId(id) to gson.fromJson(reader, JsonElement::class.java).toDataOrThrow(virtualBlockStateCodec)
                            }
                        }
                    }.toMap(),
                )
            }
        }

        info("Loaded ${entries.size} block states")

        vanillaBlockStateConverter.listMatchingResources(resourceManager)

        val bakery = BlockReplacementBakery(entries)
        val blockMap = mutableMapOf<Block, MutableList<BlockReplacement>>()

        map.forEach { (id, completableValue) ->
            val value = completableValue.complete(bakery, logger).takeUnless { it.definitions.isEmpty() } ?: return@forEach

            if (id.namespace == "skyblock") {
                val block = SkyBlockBlockRegistry.REGISTRY[id.path]
                if (block != null) {
                    block.vanillaBlocks.forEach { vanillaBlock ->
                        val conditionalReplacement = ConditionalBlockReplacement(block, value, null)
                        blockMap.getOrPut(vanillaBlock) { mutableListOf() }.add(conditionalReplacement)
                    }
                } else {
                    logger.warn("Unknown SkyBlock block replacement mapping: ${id.path}")
                }
            } else {
                val block = BuiltInRegistries.BLOCK.getOptional(id).getOrNull()
                if (block != null) {
                    blockMap.getOrPut(block) { mutableListOf() }.add(value)
                } else {
                    logger.warn("Unknown vanilla block in replacements: $id")
                }
            }
        }

        return blockMap.mapValues { (_, list) -> LayeredBlockReplacements(list) }
    }

    override fun initialize(
        data: Map<Block, LayeredBlockReplacements>,
        context: ModelLoadingPlugin.Context,
    ) {
        this.sounds.clear()
        blockToListen.clear()
        displays.clear()
        val overrides = data.entries.flatMap { [block, replacement] ->
            replacement.listStates().flatMap { state -> state.overrides.keys.map { it to block } }
        }.groupBy({ [block] -> block }, { [_, block] -> block })
        blockToListen.addAll(overrides.keys)


        val emptyReplacement = LayeredBlockReplacements(emptyList())

        BlockEntityReplacements.blockEntityModelReplacements.forEach { block, key ->
            val replacement = data[block]
            val tot = overrides.getOrElse(block) { emptyList() }.associateWith { data[it] }.filterValuesNotNull()
            if (replacement != null || tot.isNotEmpty()) {
                this.sounds[block] = BakedSoundDefinition(
                    (replacement ?: emptyReplacement).bakeSounds(block),
                    tot.mapValues { (val value) -> value.bakeSounds(block) },
                )
                this.displays[block] = BakedDisplayDefinition(
                    (replacement ?: emptyReplacement).bakeDisplay(block),
                    tot.mapValues { (val value) -> value.bakeDisplay(block) },
                )
                context.addModel(key, UnbakedBlockEntityReplacement(block, replacement ?: emptyReplacement, tot))
            }
        }

        context.modifyBlockModelOnLoad().register { original, context ->
            val block = context.state().block

            val replacement = data[block]
            val tot = overrides.getOrElse(block) { emptyList() }.associateWith { data[it] }.filterValuesNotNull()
            if (replacement != null || tot.isNotEmpty()) {
                this.sounds[block] = BakedSoundDefinition(
                    (replacement ?: emptyReplacement).bakeSounds(block),
                    tot.mapValues { [_, value] -> value.bakeSounds(block) },
                )
                this.displays[block] = BakedDisplayDefinition(
                    (replacement ?: emptyReplacement).bakeDisplay(block),
                    tot.mapValues { [_, value] -> value.bakeDisplay(block) },
                )
                return@register UnbakedBlockStateModelReplacement(block, original, replacement ?: emptyReplacement, tot)
            }

            original
        }
    }

    fun markChunkDirty(blockPos: BlockPos) {
        val level = McLevel.selfOrNull ?: return
        val chunk = level.chunkSource.getChunk(SectionPos.blockToSectionCoord(blockPos.x), SectionPos.blockToSectionCoord(blockPos.z), false)
        if (chunk == null || chunk.isEmpty) return
        val renderer = McClient.self.levelRenderer

        for ((index, section) in chunk.sections.withIndex()) {
            if (section == null || section.hasOnlyAir()) continue
            renderer.setSectionDirty(
                chunk.pos.x,
                chunk.level.getSectionYFromSectionIndex(index),
                chunk.pos.z,
            )
        }
    }
    fun markChunkSectionDirty(blockPos: BlockPos) {
        val level = McLevel.selfOrNull ?: return
        val chunk = level.chunkSource.getChunk(SectionPos.blockToSectionCoord(blockPos.x), SectionPos.blockToSectionCoord(blockPos.z), false)
        if (chunk == null || chunk.isEmpty) return
        val renderer = McClient.self.levelRenderer

        for ((index, section) in chunk.sections.withIndex()) {
            if (section == null || section.hasOnlyAir()) continue
            renderer.setSectionDirty(
                chunk.pos.x,
                SectionPos.blockToSectionCoord(blockPos.y),
                chunk.pos.z,
            )
        }
    }

    fun markAllDirty() {
        val level = McLevel.selfOrNull ?: return
        val chunks = level.chunkSource.storage.chunks
        val renderer = McClient.self.levelExtractor
        for (i in 0 until chunks.length()) {
            val chunk = level.chunkSource.storage.chunks.get(i)
            if (chunk == null || chunk.isEmpty) continue

            for ([index, section] in chunk.sections.withIndex()) {
                if (section == null || section.hasOnlyAir()) continue
                renderer.setSectionDirty(
                    chunk.pos.x,
                    chunk.level.getSectionYFromSectionIndex(index),
                    chunk.pos.z,
                )
            }
        }
    }

    fun addDungeonFloor(floor: DungeonFloor) {
        usedDungeonFloors.add(floor)
    }

    @Subscription
    private fun onFloorUpdate(event: DungeonEnterEvent) {
        if (this.usedDungeonFloors.contains(event.floor)) {
            this.markAllDirty()
        }
    }
}

data class BlockReplacementBakery(
    val virtualStates: Map<Identifier, VirtualBlockStateDefinition>,
)
