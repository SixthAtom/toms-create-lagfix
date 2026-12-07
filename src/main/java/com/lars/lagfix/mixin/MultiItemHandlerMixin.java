package com.lars.lagfix.mixin;

import com.lars.lagfix.LagFixConfig;
import com.tom.storagemod.util.MultiItemHandler;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.EmptyHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = MultiItemHandler.class, remap = false)
public abstract class MultiItemHandlerMixin {
    @Shadow
    private List<LazyOptional<IItemHandler>> handlers;

    @Shadow
    private int[] invSizes;

    @Shadow
    private int invSize;

    @Shadow
    private boolean calling;

    @Unique
    private int[] lagfix$prefixEnds = new int[0];

    @Unique
    private int lagfix$cachedIdx = -1;

    @Unique
    private int lagfix$cachedStart = 0;

    @Unique
    private int lagfix$cachedEnd = 0;

    @Inject(method = "refresh", at = @At("RETURN"))
    private void lagfix$onRefresh(CallbackInfo ci) {
        int n = this.invSizes.length;
        if (this.lagfix$prefixEnds.length != n) {
            this.lagfix$prefixEnds = new int[n];
        }
        int acc = 0;
        for (int i = 0; i < n; i++) {
            acc += this.invSizes[i];
            this.lagfix$prefixEnds[i] = acc;
        }
        this.lagfix$cachedIdx = -1;
        this.lagfix$cachedStart = 0;
        this.lagfix$cachedEnd = 0;
    }

    @Inject(method = "clear", at = @At("RETURN"))
    private void lagfix$onClear(CallbackInfo ci) {
        this.lagfix$prefixEnds = new int[0];
        this.lagfix$cachedIdx = -1;
        this.lagfix$cachedStart = 0;
        this.lagfix$cachedEnd = 0;
    }

    @Unique
    private int lagfix$findHandler(int slot) {
        int[] ends = this.lagfix$prefixEnds;
        int n = ends.length;
        if (n == 0) return -1;

        if (this.lagfix$cachedIdx >= 0 && slot >= this.lagfix$cachedStart && slot < this.lagfix$cachedEnd) {
            return this.lagfix$cachedIdx;
        }

        if (this.lagfix$cachedIdx >= 0 && slot == this.lagfix$cachedEnd) {
            int next = this.lagfix$cachedIdx + 1;
            while (next < n && ends[next] <= slot) {
                next++;
            }
            if (next < n) {
                this.lagfix$cachedIdx = next;
                this.lagfix$cachedStart = (next == 0) ? 0 : ends[next - 1];
                this.lagfix$cachedEnd = ends[next];
                return next;
            }
            return -1;
        }

        int lo = 0;
        int hi = n - 1;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (ends[mid] <= slot) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }
        if (lo < n && ends[lo] > slot) {
            this.lagfix$cachedIdx = lo;
            this.lagfix$cachedStart = (lo == 0) ? 0 : ends[lo - 1];
            this.lagfix$cachedEnd = ends[lo];
            return lo;
        }
        return -1;
    }

    @Inject(method = "getStackInSlot", at = @At("HEAD"), cancellable = true)
    private void lagfix$getStackInSlot(int slot, CallbackInfoReturnable<ItemStack> cir) {
        if (!LagFixConfig.isMultiHandlerCacheEnabled()) return;
        if (this.calling || slot < 0 || slot >= this.invSize) {
            cir.setReturnValue(ItemStack.f_41583_);
            return;
        }
        if (this.lagfix$prefixEnds.length != this.invSizes.length) return;
        int idx = this.lagfix$findHandler(slot);
        if (idx < 0 || idx >= this.handlers.size()) {
            cir.setReturnValue(ItemStack.f_41583_);
            return;
        }
        int localSlot = slot - this.lagfix$cachedStart;
        this.calling = true;
        try {
            IItemHandler h = this.handlers.get(idx).orElse(EmptyHandler.INSTANCE);
            cir.setReturnValue(h.getStackInSlot(localSlot));
        } finally {
            this.calling = false;
        }
    }

    @Inject(method = "extractItem", at = @At("HEAD"), cancellable = true)
    private void lagfix$extractItem(int slot, int amount, boolean simulate, CallbackInfoReturnable<ItemStack> cir) {
        if (!LagFixConfig.isMultiHandlerCacheEnabled()) return;
        if (this.calling || slot < 0 || slot >= this.invSize) {
            cir.setReturnValue(ItemStack.f_41583_);
            return;
        }
        if (this.lagfix$prefixEnds.length != this.invSizes.length) return;
        int idx = this.lagfix$findHandler(slot);
        if (idx < 0 || idx >= this.handlers.size()) {
            cir.setReturnValue(ItemStack.f_41583_);
            return;
        }
        int localSlot = slot - this.lagfix$cachedStart;
        this.calling = true;
        try {
            IItemHandler h = this.handlers.get(idx).orElse(EmptyHandler.INSTANCE);
            cir.setReturnValue(h.extractItem(localSlot, amount, simulate));
        } finally {
            this.calling = false;
        }
    }
}
