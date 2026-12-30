package me.owdding.catharsis.features.misc

import com.mojang.blaze3d.buffers.Std140Builder
import com.mojang.blaze3d.platform.NativeImage
import com.mojang.blaze3d.platform.TextureUtil
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.renderpearl.api.GpuFormat
import com.mojang.renderpearl.api.buffers.GpuBuffer
import com.mojang.renderpearl.api.commands.RenderPass
import com.mojang.renderpearl.api.textures.AddressMode
import com.mojang.renderpearl.api.textures.FilterMode
import com.mojang.renderpearl.api.textures.GpuSampler
import com.mojang.renderpearl.api.textures.GpuTexture
import com.mojang.renderpearl.api.textures.GpuTextureView
import me.owdding.catharsis.mixins.textures.AnimationStateAccessor
import me.owdding.catharsis.utils.CatharsisLogger
import net.minecraft.client.renderer.RenderPassLayouts
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite
import net.minecraft.client.renderer.texture.SpriteContents
import net.minecraft.client.renderer.texture.TextureHandle
import net.minecraft.client.renderer.texture.TextureProvider
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection
import net.minecraft.client.resources.metadata.animation.FrameSize
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection
import net.minecraft.resources.Identifier
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.util.Mth
import org.joml.Matrix4f
import org.lwjgl.system.MemoryUtil
import tech.thatgravyboat.skyblockapi.platform.Identifiers
import java.io.Closeable
import java.nio.file.Path
import java.util.*
import kotlin.jvm.optionals.getOrNull

data class AnimatedTexture(
    val identifier: Identifier,
    val texture: GpuTexture,
    val view: GpuTextureView,
    val sampler: GpuSampler,
    val data: AnimationData?,
    val contents: SpriteContents,
    val interpolated: Boolean,
) : TextureHandle {
    override fun textureView(): GpuTextureView = view
    override fun sampler(): GpuSampler = sampler
}

data class State(val interpolated: Boolean, val contents: SpriteContents, val metadata: TextureMetadataSection?) : TextureProvider.IntermediaryResources {

    override fun close() {
    }
}

object AnimatableSimpleTexture : TextureProvider<State, AnimatedTexture> {
    val animatedTextures: MutableSet<AnimatedTexture> = mutableSetOf()

    override fun releaseTexture(texture: AnimatedTexture) {
        texture.view.close()
        texture.texture.close()
        texture.data?.close()
        texture.contents.close()
        animatedTextures.remove(texture)
    }

    override fun dumpContents(identifier: Identifier, outputDirectory: Path, texture: AnimatedTexture) {
        val outputId: String? = identifier.toDebugFileName()
        if ((texture.texture.usage() and GpuTexture.USAGE_COPY_SRC) != 0) {
            TextureUtil.writeAsPNG(outputDirectory, outputId, texture.texture, 0) { it }
        }
    }

    override fun prepareState(resourceManager: ResourceManager, identifier: Identifier): State {
        println("Preparing State for $identifier")
        val resource = resourceManager.getResourceOrThrow(identifier)
        val image: NativeImage = resource.open().use(NativeImage::read)
        val textureMetadata = resource.metadata().getSection(TextureMetadataSection.TYPE).getOrNull()
        var animatedMetadata = resource.metadata().getSection(AnimationMetadataSection.TYPE).getOrNull()
        var frameSize = animatedMetadata?.calculateFrameSize(image.width, image.height) ?: FrameSize(image.width, image.height)

        if (!Mth.isMultipleOf(image.width, frameSize.width) || !Mth.isMultipleOf(image.height, frameSize.height)) {
            logger.error("Image $identifier size ${image.width}x${image.height} is not a multiple of frame size ${frameSize.width}x${frameSize.height}")
            frameSize = FrameSize(image.width, image.height)
            animatedMetadata = null
        }

        val interpolated = animatedMetadata?.interpolatedFrames ?: false
        val contents = SpriteContents(identifier, frameSize, image, Optional.ofNullable(animatedMetadata), listOf(), Optional.ofNullable(textureMetadata))

        return State(interpolated, contents, textureMetadata)
    }

    override fun missingState(): State = State(false, SpriteContents(Identifiers.of("catharsis", "missing"), FrameSize(16, 16), MissingTextureAtlasSprite.generateMissingImage()), null)

    override fun createTexture(state: State, identifier: Identifier): AnimatedTexture {
        println("Creating texture for $identifier")
        val (interpolated, contents, metadata) = state

        // We don't call the super as that try resources the image
        // which we need to have still loaded to read frames from
        val address = if (metadata?.clamp() == true) AddressMode.CLAMP_TO_EDGE else AddressMode.REPEAT
        val filter = if (metadata?.blur() == true) FilterMode.LINEAR else FilterMode.NEAREST
        val sampler = RenderSystem.getSamplerCache().getSampler(address, address, filter, filter, false)

        val device = RenderSystem.getDevice()
        val id = identifier

        val texture = device.createTexture(
            id::toString,
            GpuTexture.USAGE_COPY_DST or GpuTexture.USAGE_TEXTURE_BINDING or GpuTexture.USAGE_RENDER_ATTACHMENT or GpuTexture.USAGE_COPY_SRC,
            GpuFormat.RGBA8_UNORM,
            contents.width(), contents.height(),
            1, 1,
        )
        val textureView = device.createTextureView(texture)

        if (!contents.isAnimated) {
            contents.uploadFirstFrame(texture, 0)
        }
        val data = contents?.createAndUploadState(id.toString(), interpolated)

        if (contents.isAnimated && data != null && textureView != null) {
            device.createCommandEncoder()
                .createRenderPass({ "Init Animate $id" }, RenderPassLayouts.COLOR_ONLY, textureView, Optional.empty())
                .use(data::drawToPass)
        }

        val animatedTexture = AnimatedTexture(
            identifier,
            texture,
            textureView,
            sampler, data, contents, interpolated,
        )
        if (data != null){
            this.animatedTextures.add(animatedTexture)
        }

        return animatedTexture
    }

    fun tick() {
        //if (Catharsis.isCurrentlyReloading) return // stop animating if we are reloading
        animatedTextures.forEach {
            val view = it.textureView()
            val data = it.data ?: return

            if (data.tick()) {
                RenderSystem.getDevice()
                    .createCommandEncoder()
                    .createRenderPass({ "Animate " + it.identifier }, RenderPassLayouts.COLOR_ONLY, view, Optional.empty())
                    .use(data::drawToPass)
            }
        }
    }

    private val logger = CatharsisLogger.named("AnimatedTextures")
    private fun SpriteContents.createAndUploadState(label: String, interpolated: Boolean): AnimationData? {
        if (!this.isAnimated) return null

        val size = Mth.roundToward(SpriteContents.UBO_SIZE, RenderSystem.getDevice().deviceInfo.limits.minUniformOffsetAlignment)
        val byteBuffer = MemoryUtil.memAlloc(size)
        Std140Builder.intoBuffer(MemoryUtil.memSlice(byteBuffer, 0, size))
            .putMat4f(Matrix4f().ortho2D(0.0F, this.width().toFloat(), 0.0F, this.height().toFloat()))
            .putMat4f(Matrix4f().scale(this.width().toFloat(), this.height().toFloat(), 1.0F))
            .putFloat(0f)
            .putFloat(0f)
            .putInt(0)

        val gpuBuffer = RenderSystem.getDevice().createBuffer({ "$label sprite UBOs" }, GpuBuffer.USAGE_UNIFORM, byteBuffer)
        val state = this.createAnimationState(gpuBuffer.slice(0, size.toLong()), size)!!

        return AnimationData(state, gpuBuffer, interpolated)
    }
}

data class AnimationData(val state: SpriteContents.AnimationState, val buffer: GpuBuffer, val interpolated: Boolean) : Closeable {

    fun tick(): Boolean {
        state.tick()
        // We also check the conditions ourselves since some optimization mods try
        // to only render activate textures but this doesn't work since we can't guarantee
        // that the contents are set as active, so for this specific animated textures they always tick
        return state.needsToDraw() || (state as? AnimationStateAccessor)?.`catharsis$isDirty`() == true || interpolated
    }

    fun drawToPass(pass: RenderPass) {
        state.drawToAtlas(pass, state.getDrawUbo(0))
    }

    override fun close() {
        state.close()
        buffer.close()
    }
}
