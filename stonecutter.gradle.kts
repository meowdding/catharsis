plugins {
    id("dev.kikugie.stonecutter")
}

@Suppress("UNCHECKED_CAST")
fun <T> Any?.unsafeCast() : T = this as T


ext["latest"] = stonecutter.vcsVersion.version
stonecutter active "26.4"

stonecutter parameters {
    swaps["mod_version"] = "\"" + property("version") + "\";"
    swaps["minecraft"] = "\"" + node.metadata.version + "\";"

    replacements.string(current.parsed >= "26.4", "gui_extraction") {
        listOf("graphics", "guiGraphics").forEach { graphics ->
            listOf("extractRenderState", "extractBackground", "extractWidgetRenderState", "extractContents").forEach { method ->
                replace(
                    "override fun $method($graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float)",
                    "override fun $method($graphics: GuiGraphicsExtractor)",
                )
                replace("$method($graphics, mouseX, mouseY, a)", "$method($graphics)")
            }
            replace("this, $graphics, mouseX, mouseY", "this, $graphics, $graphics.mouseX(), $graphics.mouseY()")
            replace("{ $graphics, a ->", "{ $graphics ->")
            replace("extractDeferredElements(mouseX, mouseY, a)", "extractDeferredElements()")
            replace("GuiGraphicsExtractor $graphics, int mouseX, int mouseY, float a, CallbackInfo", "GuiGraphicsExtractor $graphics, CallbackInfo")
            replace("GuiGraphicsExtractor $graphics, Slot slot, int x, int y, CallbackInfo", "GuiGraphicsExtractor $graphics, Slot slot, CallbackInfo")
        }
    }

    replacements.string(current.parsed >= "26.4", "gui_parameters") {
        replace(", int mouseX, int mouseY, float partialTick", "/*, int mouseX, int mouseY, float partialTick*/")
        replace(", int mouseX, int mouseY", "/*, int mouseX, int mouseY*/")
        replace("/*graphics.*/mouseX", "graphics.mouseX()")
        replace("/*graphics.*/mouseY", "graphics.mouseY()")
        replace("/*graphics.*/partialTick", "graphics.partialTicks()")
    }

    replacements.string(current.parsed >= "26.4", "registry_info") {
        replace("registryInfo: RegistryOps.RegistryInfoLookup?", "registryInfo: HolderGetter.Provider?")
        replace("net.minecraft.resources.RegistryOps", "net.minecraft.core.HolderGetter")
    }

    replacements.string(current.parsed >= "26.4") {
        replace("net.minecraft.commands.SharedSuggestionProvider", "net.minecraft.commands.suggestions.SuggestionContext")
        replace("SharedSuggestionProvider", "SuggestionContext")
        replace("isHoveredOrFocused", "isHighlighted")
        replace("ClientSuggestionProvider", "ClientSuggestionContext")
        
        replace("net.minecraft.world.level.block.SoundType", "net.minecraft.world.level.block.sounds.BlockSoundSet")
        replace("net/minecraft/world/level/block/SoundType", "net/minecraft/world/level/block/sounds/BlockSoundSet")
        replace("SoundType", "BlockSoundSet")
    }
}
