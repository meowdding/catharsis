package me.owdding.catharsis.features.item

import com.mojang.datafixers.util.Either
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.EitherMapCodec
import me.owdding.catharsis.generated.CatharsisCodecs
import me.owdding.ktcodecs.FieldName
import me.owdding.ktcodecs.GenerateCodec
import me.owdding.ktmodules.Module
import net.minecraft.core.component.DataComponentGetter
import net.minecraft.core.component.DataComponents
import net.minecraft.core.component.predicates.DataComponentPredicate
import net.minecraft.util.ExtraCodecs
import tech.thatgravyboat.skyblockapi.helpers.McClient
import kotlin.jvm.optionals.getOrNull

@Module
object DataComponentPredicates {
    val ID_MAPPER = ExtraCodecs.LateBoundIdMapper<String, MapCodec<out CatharsisDataComponentPredicate>>()
    val CATHARSIS_CODEC: MapCodec<out DataComponentPredicate> = ID_MAPPER.codec(Codec.STRING).dispatchMap<CatharsisDataComponentPredicate>(
        "predicate",
        { it.codec },
        { it }
    )

    init {
        ID_MAPPER.put("catharsis:profile", CatharsisCodecs.ProfileDataComponentPredicateCodec)
    }
    val CODEC: MapCodec<DataComponentPredicate> =
        EitherMapCodec(
            DataComponentPredicate.singleCodec("predicate").xmap(DataComponentPredicate.Single<*>::predicate) {
                TODO("Encoding isn't supported for this")
            },
            CATHARSIS_CODEC
        ).xmap(Either<*, *>::unwrap, Either<*, *>::left)
}

sealed interface CatharsisDataComponentPredicate: DataComponentPredicate {
    val codec: MapCodec<out CatharsisDataComponentPredicate>
}

@GenerateCodec
data class ProfileDataComponentPredicate(
    val name: String?,
    @FieldName("skin_url") val skinUrl: String?,
) : CatharsisDataComponentPredicate {
    override val codec: MapCodec<ProfileDataComponentPredicate> = CatharsisCodecs.ProfileDataComponentPredicateCodec

    override fun matches(components: DataComponentGetter): Boolean {
        val profile = components.get(DataComponents.PROFILE) ?: return false

        if (name != null && profile.name().getOrNull() != name) {
            return false
        }

        val skin = McClient.sessionService.let {
            it.unpackTextures(it.getPackedTextures(profile.partialProfile()) ?: return@let null)
        }

        if (skinUrl != null && skin?.skin?.url != skinUrl) {
            return false
        }

        return true
    }
}
