package me.owdding.catharsis.mixins.textures;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import kotlin.jvm.optionals.OptionalsKt;
import me.owdding.catharsis.features.misc.AnimatableSimpleTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.io.IOException;
import java.util.Map;
import java.util.function.Function;

@Mixin(TextureManager.class)
public abstract class TextureManagerMixin {

    @Shadow
    @Final
    private ResourceManager resourceManager;

    @SuppressWarnings("InvalidInjectorMethodSignature")
    @WrapOperation(
        method = "getTexture",
        at = @At(value = "INVOKE", target = "Ljava/util/Map;computeIfAbsent(Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;")
    )
    private Object catharsis$onTextureCreate(Map instance, Object key0, @NotNull Function<? super Identifier, ? extends TextureManager.Entry<?, ?>> mappingFunction, Operation<TextureManager.Entry<?, ?>> original) {
        var key = (Identifier) key0;
        if (instance.containsKey(key)) {
            return original.call(instance, key0, mappingFunction);
        }

        var resource = resourceManager.getResource(key);
        if (resource.isEmpty()) return original.call(instance, key, mappingFunction);
        try {
            var metadata = OptionalsKt.getOrNull(resource.get().metadata().getSection(AnimationMetadataSection.TYPE));
            if (metadata == null) return original.call(instance, key, mappingFunction);
            @SuppressWarnings("unchecked")
            var map = (Map<Identifier, TextureManager.Entry<?, ?>>) instance;
            var entry = new TextureManager.Entry(key, AnimatableSimpleTexture.INSTANCE, null);
            map.put(key, entry);
            return entry;
        } catch (IOException e) {
            return original.call(instance, key, mappingFunction);
        }
    }
}
