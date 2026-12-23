package me.owdding.catharsis.mixins.items;

//? if >= 26.4 * < 26.4 functionaly can be found in AbstractContainerScreenMixin * {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.owdding.catharsis.features.tooltip.TooltipFeature;
import me.owdding.catharsis.hooks.items.AbstractContainerScreenHook;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.thatgravyboat.skyblockapi.helpers.McLevel;
import tech.thatgravyboat.skyblockapi.helpers.McPlayer;

@Mixin(SlotWidget.class)
abstract public class SlotWidgetMixin extends AbstractWidget {

    @Shadow
    @Final
    private Slot slot;

    @Unique
    private int catharsis$leftPos;
    @Unique
    private int catharsis$topPos;

    public SlotWidgetMixin(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    public void saveTopLeft(Slot slot, Minecraft minecraft, int containerWidth, int leftPos, int topPos, SlotWidget.TooltipProvider tooltipProvider, CallbackInfo ci) {
        this.catharsis$topPos = topPos;
        this.catharsis$leftPos = leftPos;
    }
    @Inject(method = "updateX", at = @At("TAIL"))
    public void updateX(int leftPos, CallbackInfo ci) {
        this.catharsis$leftPos = leftPos;
    }

    @Inject(method = "extractWidgetRenderState", at = @At("HEAD"))
    public void updatePosition(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        this.setPosition(slot.x + this.catharsis$leftPos - 1, slot.y + this.catharsis$topPos - 1);
    }

    @WrapOperation(
        method = "extractWidgetRenderState",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;item(Lnet/minecraft/world/item/ItemStack;III)V")
    )
    private void catharsis$renderItem(GuiGraphicsExtractor instance, ItemStack stack, int x, int y, int seed, Operation<Void> original) {
        AbstractContainerScreenHook.SLOT.set(this.slot);
        AbstractContainerScreenHook.HOVERED.set(this.isHighlighted());

        original.call(instance, stack, x, y, seed);

        AbstractContainerScreenHook.SLOT.remove();
        AbstractContainerScreenHook.HOVERED.remove();
    }

    @WrapOperation(
        method = "updateTooltip",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/inventory/SlotWidget;setTooltip(Lnet/minecraft/client/gui/components/Tooltip;)V"
        )
    )
    private void catharsis$wrapGetTooltipStyle(SlotWidget instance, Tooltip tooltip, Operation<Void> original) {
        var definition = TooltipFeature.getDefinition();
        if (definition != null) {
            var state = definition.resolve(instance.slot().getItem(), McLevel.INSTANCE.getSelfOrNull(), McPlayer.INSTANCE.getSelf());
            if (state != null) {
                tooltip.style = state;
            }
        }

         original.call(instance, tooltip);
    }
}
//? }
