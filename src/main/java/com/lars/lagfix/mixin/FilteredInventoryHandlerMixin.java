package com.lars.lagfix.mixin;

import com.lars.lagfix.LagFixConfig;
import com.tom.storagemod.util.FilteredInventoryHandler;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FilteredInventoryHandler.class, remap = false)
public abstract class FilteredInventoryHandlerMixin {
    @Shadow
    private IItemHandler parent;

    @Shadow
    private boolean keepLastInSlot;

    @Shadow
    private boolean isInFilter(ItemStack stack) {
        throw new AssertionError();
    }

    @Inject(method = "getStackInSlot", at = @At("HEAD"), cancellable = true)
    private void lagfix$getStackInSlot(int slot, CallbackInfoReturnable<ItemStack> cir) {
        if (!LagFixConfig.isFilteredEmptySkipEnabled()) return;
        ItemStack stack = this.parent.getStackInSlot(slot);
        if (stack.m_41619_()) {
            cir.setReturnValue(ItemStack.f_41583_);
            return;
        }
        if (!this.isInFilter(stack)) {
            cir.setReturnValue(ItemStack.f_41583_);
            return;
        }
        if (this.keepLastInSlot) {
            if (stack.m_41613_() <= 1) {
                cir.setReturnValue(ItemStack.f_41583_);
                return;
            }
            ItemStack copy = stack.m_41777_();
            copy.m_41774_(1);
            cir.setReturnValue(copy);
            return;
        }
        cir.setReturnValue(stack);
    }

    @Inject(method = "extractItem", at = @At("HEAD"), cancellable = true)
    private void lagfix$extractItem(int slot, int amount, boolean simulate, CallbackInfoReturnable<ItemStack> cir) {
        if (!LagFixConfig.isFilteredEmptySkipEnabled()) return;
        ItemStack stack = this.parent.getStackInSlot(slot);
        if (stack.m_41619_()) {
            cir.setReturnValue(ItemStack.f_41583_);
            return;
        }
        if (this.keepLastInSlot) {
            amount = Math.min(stack.m_41613_() - 1, amount);
            if (amount < 1) {
                cir.setReturnValue(ItemStack.f_41583_);
                return;
            }
        }
        if (!this.isInFilter(stack)) {
            cir.setReturnValue(ItemStack.f_41583_);
            return;
        }
        cir.setReturnValue(this.parent.extractItem(slot, amount, simulate));
    }
}
