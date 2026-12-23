package me.owdding.catharsis.mixins.gui;

import me.owdding.catharsis.features.gui.modifications.GuiModifiers;
import me.owdding.catharsis.hooks.gui.AbstractContainerScreenHook;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.thatgravyboat.skyblockapi.helpers.McScreen;

@Mixin(AbstractWidget.class)
public class AbstractWidgetMixin {

    @Inject(
        method = "extractTooltipForNextRenderPass",
        at = @At("HEAD"),
        cancellable = true
    )
    //~ gui_parameters
    public void extractTooltip(GuiGraphicsExtractor graphics/*, int mouseX, int mouseY, float partialTick*/, CallbackInfo ci) {
        var modifier = GuiModifiers.getActiveModifier();
        var menu = McScreen.INSTANCE.getAsMenu();
        if (!(menu instanceof AbstractContainerScreenHook hook)) {
            return;
        }
        var bounds = hook.catharsis$containerBounds();
        if (modifier == null || bounds == null) return;

        boolean renderedTooltip = modifier.renderTooltips(
            //~ gui_parameters
            graphics, graphics.mouseX(), graphics.mouseY(),
            bounds.updateOrGet(menu.leftPos, menu.topPos, menu.imageWidth, menu .imageHeight)
        );

        if (renderedTooltip) {
            ci.cancel();
        }
    }

}
