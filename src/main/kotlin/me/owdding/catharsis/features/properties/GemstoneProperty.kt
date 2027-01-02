package me.owdding.catharsis.features.properties

import com.mojang.serialization.MapCodec
import me.owdding.catharsis.Catharsis
import me.owdding.catharsis.generated.CatharsisCodecs
import me.owdding.ktcodecs.FieldName
import me.owdding.ktcodecs.GenerateCodec
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import tech.thatgravyboat.skyblockapi.api.datatype.DataTypes
import tech.thatgravyboat.skyblockapi.api.datatype.defaults.Gemstone
import tech.thatgravyboat.skyblockapi.api.datatype.defaults.GemstoneQuality
import tech.thatgravyboat.skyblockapi.api.datatype.defaults.GemstoneSlot
import tech.thatgravyboat.skyblockapi.api.datatype.getData

@GenerateCodec
data class HasGemstoneProperty(
    val amount: Int,
    val slot: GemstoneSlot?,
    val quality: GemstoneQuality?,
) : ConditionalItemModelProperty {

    companion object {
        val ID = Catharsis.id("has_gemstones")
        val CODEC = CatharsisCodecs.getMapCodec<HasGemstoneProperty>()
    }

    override fun type(): MapCodec<out ConditionalItemModelProperty> = CODEC
    override fun get(stack: ItemStack, level: ClientLevel?, entity: LivingEntity?, seed: Int, displayContext: ItemDisplayContext): Boolean {
        val gemstones = stack.getData(DataTypes.GEMSTONES) ?: return false
        if (gemstones.size < amount) return false
        var amount = amount

        for ((val gemstoneType = gemstone, val gemstoneQuality = quality) in gemstones) {
            if (quality != null && gemstoneQuality != quality) continue
            if (slot != null && (slot != GemstoneSlot.UNIVERSAL && gemstoneType !in slot.gemstones)) continue
            amount--
            if (amount == 0) {
                return true
            }
        }

        return false
    }
}

@GenerateCodec
data class GemstoneProperty(
    val gemstone: Gemstone,
    val slot: GemstoneSlot,
    val quality: GemstoneQuality?,
    @FieldName("slot_index") val slotIndex: Int = 0,
) : ConditionalItemModelProperty {

    companion object {
        val ID = Catharsis.id("gemstones")
        val CODEC = CatharsisCodecs.getMapCodec<GemstoneProperty>()
    }

    override fun type(): MapCodec<out ConditionalItemModelProperty> = CODEC
    override fun get(stack: ItemStack, level: ClientLevel?, entity: LivingEntity?, seed: Int, displayContext: ItemDisplayContext): Boolean {
        val gemstones = stack.getData(DataTypes.GEMSTONES) ?: return false

        val gemsWithSlot = gemstones.filter { it.slot == slot }.ifEmpty { return false }
        (val foundGem = gemstone, val foundQuality = quality) = gemsWithSlot.find { it.slotTypePosition == slotIndex } ?: return false
        return (foundGem == gemstone && quality == null) || (foundGem == gemstone && foundQuality == quality)
    }
}
