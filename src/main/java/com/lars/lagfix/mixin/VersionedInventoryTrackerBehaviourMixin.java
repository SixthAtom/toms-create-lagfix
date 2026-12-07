package com.lars.lagfix.mixin;

import com.lars.lagfix.LagFixConfig;
import com.lars.lagfix.LagFixState;
import com.lars.lagfix.TimeSliceTracker;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.inventory.VersionedInventoryTrackerBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = VersionedInventoryTrackerBehaviour.class, remap = false)
public abstract class VersionedInventoryTrackerBehaviourMixin implements TimeSliceTracker {
    @Unique
    private long lagfix$waitUntilTick = 0L;

    @Unique
    private long lagfix$lastWaitUntil = -1L;

    @Unique
    private int lagfix$emptyStreak = 0;

    @Unique
    private int lagfix$scanCursor = 0;

    @Unique
    private boolean lagfix$midSweep = false;

    @Override
    public int lagfix$getCursor() {
        return this.lagfix$scanCursor;
    }

    @Override
    public void lagfix$setCursor(int cursor) {
        this.lagfix$scanCursor = cursor;
    }

    @Override
    public boolean lagfix$isMidSweep() {
        return this.lagfix$midSweep;
    }

    @Override
    public void lagfix$setMidSweep(boolean midSweep) {
        this.lagfix$midSweep = midSweep;
    }

    @Inject(method = "stillWaiting(Lnet/minecraftforge/items/IItemHandler;)Z", at = @At("HEAD"), cancellable = true)
    private void lagfix$stillWaiting(IItemHandler handler, CallbackInfoReturnable<Boolean> cir) {
        if (!LagFixConfig.isCreateTimeSlicingEnabled()) return;
        if (LagFixState.isTomsHandler(handler)) {
            Level level = ((BlockEntityBehaviour) (Object) this).getWorld();
            if (level != null && level.m_46467_() < this.lagfix$waitUntilTick) {
                cir.setReturnValue(true);
                return;
            }
            LagFixState.setActiveTracker(this);
        }
    }

    @Inject(method = "awaitNewVersion(Lnet/minecraftforge/items/IItemHandler;)V", at = @At("HEAD"))
    private void lagfix$awaitNewVersion(IItemHandler handler, CallbackInfo ci) {
        if (!LagFixConfig.isCreateTimeSlicingEnabled()) return;
        if (LagFixState.isTomsHandler(handler)) {
            LagFixState.clearActiveTracker();
            if (this.lagfix$midSweep) {
                return;
            }
            BlockEntityBehaviour self = (BlockEntityBehaviour) (Object) this;
            Level level = self.getWorld();
            if (level != null) {
                long now = level.m_46467_();
                if (this.lagfix$lastWaitUntil >= 0L && now <= this.lagfix$lastWaitUntil + 120L) {
                    this.lagfix$emptyStreak = Math.min(9, this.lagfix$emptyStreak + 1);
                } else {
                    this.lagfix$emptyStreak = 1;
                }
                int maxBackoff = LagFixConfig.getMaxBackoffTicks();
                BlockPos pos = self.getPos();
                int jitter = (pos != null) ? (pos.hashCode() & 7) : 0;
                int delay = Math.min(maxBackoff, 4 + this.lagfix$emptyStreak * 4) + jitter;
                this.lagfix$waitUntilTick = now + delay;
                this.lagfix$lastWaitUntil = this.lagfix$waitUntilTick;
            }
        }
    }

    @Inject(method = "reset", at = @At("HEAD"))
    private void lagfix$reset(CallbackInfo ci) {
        this.lagfix$waitUntilTick = 0L;
        this.lagfix$lastWaitUntil = -1L;
        this.lagfix$emptyStreak = 0;
        this.lagfix$scanCursor = 0;
        this.lagfix$midSweep = false;
    }
}
