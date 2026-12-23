//~gui_extraction
package me.owdding.catharsis.utils.ui

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import tech.thatgravyboat.skyblockapi.helpers.McClient
import tech.thatgravyboat.skyblockapi.helpers.McScreen

open class Overlay : Screen(Component.empty()) {

    val background = McScreen.self

    override fun isPauseScreen(): Boolean = this.background?.isPauseScreen ?: false

    override fun added() {
        super.added()
        this.background?.clearFocus()
    }

    override fun repositionElements() {
        this.background?.resize(this.width, this.height)
        super.repositionElements()
    }

    override fun extractBackground(graphics: GuiGraphicsExtractor) {
        //~ if >= 26.4 'graphics, -1, -1, a)' -> 'graphics)'
        this.background?.extractRenderStateWithTooltipAndSubtitles(graphics)
        graphics.nextStratum()
    }

    override fun onClose() {
        McClient.setScreen(this.background)
    }
}
