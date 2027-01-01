package me.owdding.catharsis.features.dev

import me.owdding.catharsis.utils.extensions.sendWithPrefix
import me.owdding.catharsis.utils.types.colors.CatppuccinColors
import me.owdding.ktmodules.Module
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.level.block.entity.SkullBlockEntity
import net.minecraft.world.phys.BlockHitResult
import tech.thatgravyboat.skyblockapi.api.events.base.Subscription
import tech.thatgravyboat.skyblockapi.api.events.misc.RegisterCommandsEvent
import tech.thatgravyboat.skyblockapi.helpers.McClient
import tech.thatgravyboat.skyblockapi.helpers.McLevel
import tech.thatgravyboat.skyblockapi.utils.json.Json.toJson
import tech.thatgravyboat.skyblockapi.utils.json.Json.toPrettyString
import tech.thatgravyboat.skyblockapi.utils.text.Text
import tech.thatgravyboat.skyblockapi.utils.text.TextBuilder.append
import tech.thatgravyboat.skyblockapi.utils.text.TextStyle.clipboard
import tech.thatgravyboat.skyblockapi.utils.text.TextStyle.color

@Module
object GetBlockDataCommand {

    @Subscription
    context(event: RegisterCommandsEvent)
    fun registerCommand() {
        event.command("catharsis dev block") {
            "data" {
                executes {
                    val result =
                        McClient.self.cameraEntity?.pick(20.0, 0.0f, false) as? BlockHitResult
                            ?: return@executes Text.of("Not looking at any block!", CatppuccinColors.Mocha.red).sendWithPrefix()

                    val blockEntity = McLevel.self?.getBlockEntity(result.blockPos)
                        ?: return@executes Text.of("Not looking at a block that has a block entity!", CatppuccinColors.Mocha.red).sendWithPrefix()

                    Text.multiline(
                        Text.of("Data Components for block!"),
                        blockEntity.collectComponents().map {
                        Text.of {
                            val id = BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(it.type)
                            append(id?.toString() ?: "<null>", CatppuccinColors.Mocha.green.takeUnless { id == null } ?: CatppuccinColors.Mocha.red)
                            append(": ", CatppuccinColors.Mocha.text)
                            val json = it.value.toJson(it.type.codecOrThrow())
                            append(json.toString().let {
                                if (it.length > 43) {
                                    it.take(40) + "..."
                                } else {
                                    it
                                }
                            }) {
                                color = CatppuccinColors.Mocha.yellow
                            }
                            clipboard = json.toPrettyString()
                        }
                    }).sendWithPrefix()
                }
            }
            "skin_url" executes {
                val result =
                    McClient.self.cameraEntity?.pick(20.0, 0.0f, false) as? BlockHitResult
                        ?: return@executes Text.of("Not looking at any block!", CatppuccinColors.Mocha.red).sendWithPrefix()

                val blockEntity = McLevel.self?.getBlockEntity(result.blockPos)
                    ?: return@executes Text.of("Not looking at a block that has a block entity!", CatppuccinColors.Mocha.red).sendWithPrefix()

                val playerHead = (blockEntity as? SkullBlockEntity)
                    ?: return@executes Text.of("Not looking at a skull block!", CatppuccinColors.Mocha.red).sendWithPrefix()

                val profile = playerHead.ownerProfile?.partialProfile()
                    ?: return@executes Text.of("Skull has no attached profile!", CatppuccinColors.Mocha.red).sendWithPrefix()
                val texture = McClient.sessionService.let {
                    val textures = it.getPackedTextures(profile) ?: return@executes Text.of("Skull has no attached textures!", CatppuccinColors.Mocha.red).sendWithPrefix()
                    it.unpackTextures(textures)
                }

                val skin = texture.skin?.url ?: return@executes Text.of("Skull has no skin texture!", CatppuccinColors.Mocha.red).sendWithPrefix()

                Text.of(skin) {
                    clipboard = skin
                }.sendWithPrefix()
            }
        }
    }

}
