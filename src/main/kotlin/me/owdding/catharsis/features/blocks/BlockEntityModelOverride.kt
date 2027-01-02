package me.owdding.catharsis.features.blocks

import com.mojang.blaze3d.vertex.PoseStack
import me.owdding.catharsis.utils.extensions.identifier
import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.block.BlockModelRenderState
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState
import net.minecraft.client.renderer.state.level.CameraRenderState
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.util.Mth
import net.minecraft.util.RandomSource
import net.minecraft.world.level.block.entity.BlockEntity
import tech.thatgravyboat.skyblockapi.helpers.McClient

object BlockEntityReplacements {
    val blockEntityModelReplacements = buildMap {
        BuiltInRegistries.BLOCK_ENTITY_TYPE.forEach {
            it.validBlocks.forEach {
                this[it] = ExtraModelKey.create<BlockReplacementSelector<BlockReplacementEntry>> {
                    "Catharsis block entity: ${it.identifier}"
                }
            }
        }
    }


    @JvmStatic
    fun hasBakedModel(blockEntity: BlockEntity): Boolean {
        val selector = McClient.self.modelManager.getModel(blockEntityModelReplacements[blockEntity.blockState.block] ?: return false) ?: return false

        val replacement = selector.select(null, blockEntity.blockState, blockEntity.blockPos, RandomSource.create(Mth.getSeed(blockEntity.blockPos))) ?: return false

        return replacement.models[blockEntity.blockState] != null
    }
}
