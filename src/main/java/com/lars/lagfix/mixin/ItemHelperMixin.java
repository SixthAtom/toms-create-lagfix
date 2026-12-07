package com.lars.lagfix.mixin;

import com.lars.lagfix.LagFixConfig;
import com.lars.lagfix.LagFixState;
import com.lars.lagfix.TimeSliceTracker;
import com.simibubi.create.foundation.item.ItemHelper;
import java.util.function.Predicate;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ItemHelper.class, remap = false)
public abstract class ItemHelperMixin {
    @Inject(
        method = "extract(Lnet/minecraftforge/items/IItemHandler;Ljava/util/function/Predicate;Lcom/simibubi/create/foundation/item/ItemHelper$ExtractionCountMode;IZ)Lnet/minecraft/world/item/ItemStack;",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void lagfix$timeSlicedExtract(
        IItemHandler inv,
        Predicate<ItemStack> test,
        ItemHelper.ExtractionCountMode mode,
        int amount,
        boolean simulate,
        CallbackInfoReturnable<ItemStack> cir
    ) {
        if (!LagFixConfig.isCreateTimeSlicingEnabled() || !LagFixState.isTomsHandler(inv)) {
            return;
        }
        int totalSlots = inv.getSlots();
        if (totalSlots <= 0) {
            cir.setReturnValue(ItemStack.f_41583_);
            return;
        }

        TimeSliceTracker tracker = LagFixState.getActiveTracker();
        int startSlot = 0;
        if (tracker != null) {
            startSlot = tracker.lagfix$getCursor();
            if (startSlot < 0 || startSlot >= totalSlots) {
                startSlot = 0;
            }
        }

        boolean exactMode = (mode == ItemHelper.ExtractionCountMode.EXACTLY);
        int sliceSize = LagFixConfig.getSliceSize();
        int sliceEnd = (tracker != null && totalSlots > sliceSize)
            ? Math.min(totalSlots, startSlot + sliceSize)
            : totalSlots;

        int firstMatchSlot = -1;
        ItemStack firstExtracted = ItemStack.f_41583_;
        for (int slot = startSlot; slot < sliceEnd; slot++) {
            ItemStack peek = inv.getStackInSlot(slot);
            if (peek.m_41619_()) continue;
            if (!test.test(peek)) continue;

            int maxFromSlot = Math.min(amount, peek.m_41741_());
            ItemStack simStack = inv.extractItem(slot, maxFromSlot, true);
            if (simStack.m_41619_() || !test.test(simStack)) continue;

            firstMatchSlot = slot;
            firstExtracted = simStack;
            break;
        }

        if (firstMatchSlot == -1) {
            if (tracker != null) {
                if (sliceEnd < totalSlots) {
                    tracker.lagfix$setCursor(sliceEnd);
                    tracker.lagfix$setMidSweep(true);
                } else {
                    tracker.lagfix$setCursor(0);
                    tracker.lagfix$setMidSweep(false);
                }
            }
            cir.setReturnValue(ItemStack.f_41583_);
            return;
        }

        if (!exactMode) {
            ItemStack extracted = firstExtracted.m_41777_();
            int maxStack = Math.min(amount, extracted.m_41741_());
            if (extracted.m_41613_() > maxStack) {
                extracted.m_41764_(maxStack);
            }
            if (!simulate) {
                inv.extractItem(firstMatchSlot, extracted.m_41613_(), false);
            }
            int lastSlot = firstMatchSlot;
            for (int slot = firstMatchSlot + 1; slot < sliceEnd && extracted.m_41613_() < maxStack; slot++) {
                ItemStack peek = inv.getStackInSlot(slot);
                if (peek.m_41619_()) continue;
                if (!ItemHelper.canItemStackAmountsStack(peek, extracted)) continue;
                int need = maxStack - extracted.m_41613_();
                ItemStack simStack = inv.extractItem(slot, need, true);
                if (simStack.m_41619_() || !ItemHelper.canItemStackAmountsStack(simStack, extracted)) continue;
                extracted.m_41769_(simStack.m_41613_());
                if (!simulate) {
                    inv.extractItem(slot, simStack.m_41613_(), false);
                }
                lastSlot = slot;
            }
            if (tracker != null) {
                int nextCursor = inv.getStackInSlot(lastSlot).m_41619_() ? (lastSlot + 1) : lastSlot;
                if (nextCursor >= totalSlots) nextCursor = 0;
                tracker.lagfix$setCursor(nextCursor);
                tracker.lagfix$setMidSweep(false);
            }
            cir.setReturnValue(extracted);
            return;
        }

        ItemStack template = firstExtracted.m_41777_();
        int collected = firstExtracted.m_41613_();
        int lastSlot = firstMatchSlot;

        if (collected < amount) {
            for (int step = 1; step < totalSlots && collected < amount; step++) {
                int slot = firstMatchSlot + step;
                if (slot >= totalSlots) slot -= totalSlots;
                ItemStack peek = inv.getStackInSlot(slot);
                if (peek.m_41619_()) continue;
                if (!ItemHelper.canItemStackAmountsStack(peek, template)) continue;
                int need = amount - collected;
                ItemStack simStack = inv.extractItem(slot, need, true);
                if (simStack.m_41619_() || !ItemHelper.canItemStackAmountsStack(simStack, template)) continue;
                collected += simStack.m_41613_();
                lastSlot = slot;
            }
        }

        if (collected < amount) {
            if (tracker != null) {
                if (sliceEnd < totalSlots) {
                    tracker.lagfix$setCursor(sliceEnd);
                    tracker.lagfix$setMidSweep(true);
                } else {
                    tracker.lagfix$setCursor(0);
                    tracker.lagfix$setMidSweep(false);
                }
            }
            cir.setReturnValue(ItemStack.f_41583_);
            return;
        }

        ItemStack result = template.m_41777_();
        result.m_41764_(amount);
        if (!simulate) {
            int remaining = amount;
            for (int step = 0; step < totalSlots && remaining > 0; step++) {
                int slot = firstMatchSlot + step;
                if (slot >= totalSlots) slot -= totalSlots;
                ItemStack peek = inv.getStackInSlot(slot);
                if (peek.m_41619_()) continue;
                if (!ItemHelper.canItemStackAmountsStack(peek, template)) continue;
                ItemStack taken = inv.extractItem(slot, remaining, false);
                if (!taken.m_41619_()) {
                    remaining -= taken.m_41613_();
                    lastSlot = slot;
                }
            }
        }

        if (tracker != null) {
            int nextCursor = inv.getStackInSlot(lastSlot).m_41619_() ? (lastSlot + 1) : lastSlot;
            if (nextCursor >= totalSlots) nextCursor = 0;
            tracker.lagfix$setCursor(nextCursor);
            tracker.lagfix$setMidSweep(false);
        }
        cir.setReturnValue(result);
    }
}
