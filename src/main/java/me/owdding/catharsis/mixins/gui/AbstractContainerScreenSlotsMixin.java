package me.owdding.catharsis.mixins.gui;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import me.owdding.catharsis.features.gui.definitions.GuiDefinitions;
import me.owdding.catharsis.features.gui.modifications.GuiModifiers;
import me.owdding.catharsis.features.gui.modifications.modifiers.SlotModifier;
import me.owdding.catharsis.features.imc.ImcHandler;
import net.minecraft.Optionull;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotGroup;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.thatgravyboat.skyblockapi.helpers.McFont;

//? if >= 26.4
import net.minecraft.client.gui.components.inventory.SlotWidget;
//? else
//import net.minecraft.world.inventory.Slot;
//? if 26.3
//import net.minecraft.client.input.MouseButtonEvent;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenSlotsMixin<T extends AbstractContainerMenu> extends Screen {

    @Shadow
    @Final
    protected T menu;

    @Shadow
    protected int leftPos;

    @Shadow
    @Final
    protected int imageWidth;

    @Shadow
    protected int topPos;

    @Shadow
    @Final
    protected int imageHeight;

    protected AbstractContainerScreenSlotsMixin(Component title) {
        super(title);
    }

    @Unique
    private int catharsis$getCenterY() {
        return this.topPos + (this.imageHeight / 2);
    }

    @Unique
    private int catharsis$getCenterX() {
        return this.leftPos + (this.imageWidth / 2);
    }

    //? if < 26.4 {
    /*@Inject(method = "extractSlots", at = @At("HEAD"))
    private void catharsis$onRender(GuiGraphicsExtractor graphics, int mouseX, int mouseY, CallbackInfo ci) {
        var modifier = GuiModifiers.getActiveModifier();
        for (var slot : this.menu.slots) {
            var id = GuiDefinitions.getSlot(slot.index);
            var slotModifier = modifier != null && id != null ? modifier.getSlots().get(id) : null;

            slot.catharsis$setPosition(Optionull.map(slotModifier, SlotModifier::getPosition));
            if (ImcHandler.isDisabled(slot.getItem())) {
                slot.catharsis$setHighlightable(true);
                slot.catharsis$setHidden(false);
                continue;
            }
            slot.catharsis$setHidden(slotModifier != null && slotModifier.getHidden());
            slot.catharsis$setHighlightable(slotModifier == null || slotModifier.getHighlightable());
        }
        if (false && modifier != null && modifier.getBounds() != null) {
            var clickableBounds = modifier.getBounds();
            var x = catharsis$getCenterX() - clickableBounds.x / 2;
            var y = catharsis$getCenterY() - clickableBounds.y / 2;

            graphics.text(McFont.INSTANCE.getSelf(), mouseX + " - " + mouseY, 0, -30, (mouseX > x && mouseX < x + clickableBounds.x && mouseY > y && mouseY < y + clickableBounds.y) ? 0xFF00ff00 : 0xffff0000);
            graphics.text(McFont.INSTANCE.getSelf(), (x + clickableBounds.x) + " - " + (y + clickableBounds.y), 0, -20, -1);
            graphics.text(McFont.INSTANCE.getSelf(), x + " - " + y, 0, -10, -1);
        }
    }
    *///? } else {
    @Inject(method = "extractSlots", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/inventory/SlotGroup;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"))
    private void catharsis$onRender(GuiGraphicsExtractor graphics, CallbackInfo ci, @Local SlotGroup group) {
        var modifier = GuiModifiers.getActiveModifier();
        for (var slot : group.children()) {
            var id = GuiDefinitions.getSlot(slot.slot().index);
            var slotModifier = modifier != null && id != null ? modifier.getSlots().get(id) : null;

            var pos = Optionull.map(slotModifier, SlotModifier::getPosition);
            if (pos != null) {
                slot.setPosition(pos.x, pos.y);
            }
            if (ImcHandler.isDisabled(slot.slot().getItem())) {
                slot.slot().catharsis$setHighlightable(false);
                slot.slot().catharsis$setHidden(false);
                continue;
            }
            slot.slot().catharsis$setHidden(slotModifier != null && slotModifier.getHidden());
            slot.slot().catharsis$setHighlightable(slotModifier == null || slotModifier.getHighlightable());
        }
        if (false && modifier != null && modifier.getBounds() != null) {
            var clickableBounds = modifier.getBounds();
            var x = catharsis$getCenterX() - clickableBounds.x / 2;
            var y = catharsis$getCenterY() - clickableBounds.y / 2;

            //? if >=26.4 {
            var mouseX = graphics.mouseX();
            var mouseY = graphics.mouseY();
            //?}

            graphics.text(McFont.INSTANCE.getSelf(), mouseX + " - " + mouseY, 0, -30, (mouseX > x && mouseX < x + clickableBounds.x && mouseY > y && mouseY < y + clickableBounds.y) ? 0xFF00ff00 : 0xffff0000);
            graphics.text(McFont.INSTANCE.getSelf(), (x + clickableBounds.x) + " - " + (y + clickableBounds.y), 0, -20, -1);
            graphics.text(McFont.INSTANCE.getSelf(), x + " - " + y, 0, -10, -1);
        }
    }
    //? }

    @ModifyReturnValue(method = "hasClickedOutside", at = @At("RETURN"))
    protected boolean catharsis$modifyHasClickedOutside(boolean original, @Local(argsOnly = true, ordinal = 0) double mouseX, @Local(argsOnly = true, ordinal = 1) double mouseY) {
        if (!original) return false;
        var modifier = GuiModifiers.getActiveModifier();
        if (modifier != null && modifier.getBounds() != null) {
            var clickableBounds = modifier.getBounds();
            var x = catharsis$getCenterX() - clickableBounds.x / 2;
            var y = catharsis$getCenterY() - clickableBounds.y / 2;
            return !(mouseX > x && mouseX < x + clickableBounds.x && mouseY > y && mouseY < y + clickableBounds.y);
        }
        return true;
    }

    @Mixin(AbstractRecipeBookScreen.class)
    public abstract static class AbstractRecipeScreenMixin<T extends AbstractContainerMenu> extends AbstractContainerScreenSlotsMixin<T> {
        protected AbstractRecipeScreenMixin(Component title) {
            super(title);
        }

        @ModifyReturnValue(method = "hasClickedOutside", at = @At("RETURN"))
        protected boolean catharsis$modifyHasClickedOutside(boolean original, double mouseX, double mouseY) {
            return super.catharsis$modifyHasClickedOutside(original, mouseX, mouseY);
        }
    }

    @WrapMethod(method = "slotClicked")
        //~ if 26.3 ', int buttonNum' -> ', MouseButtonEvent buttonNum'
        //~ if >=26.4 'Slot slot' -> 'SlotWidget slotWidget'
    private void catharsis$onSlotClick(SlotWidget slotWidget, int slotId, int buttonNum, ContainerInput containerInput, Operation<Void> original) {
        //? if >=26.4
        var slot = slotWidget.slot();
        if (slot != null) {
            if (!ImcHandler.isDisabled(slot.getItem())) {
                var modifier = GuiModifiers.getActiveModifier();
                var id = GuiDefinitions.getSlot(slot.index);
                var slotModifier = modifier != null && id != null ? modifier.getSlots().get(id) : null;

                if (slotModifier != null && !slotModifier.getClickable()) return;
            }
        }
        //~ if >=26.4 'slot,' -> 'slotWidget,'
        original.call(slotWidget, slotId, buttonNum, containerInput);
    }
}
