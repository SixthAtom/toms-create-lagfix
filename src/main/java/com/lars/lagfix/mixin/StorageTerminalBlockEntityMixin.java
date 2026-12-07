package com.lars.lagfix.mixin;

import com.lars.lagfix.LagFixConfig;
import com.tom.storagemod.tile.StorageTerminalBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = StorageTerminalBlockEntity.class, remap = false)
public abstract class StorageTerminalBlockEntityMixin {
    @Unique
    private int lagfix$termTick = 0;

    @Inject(method = "updateServer", at = @At("HEAD"), cancellable = true)
    private void lagfix$throttleTerminal(CallbackInfo ci) {
        if (!LagFixConfig.isStorageTerminalThrottleEnabled()) return;
        Level level = ((BlockEntity) (Object) this).m_58904_();
        if (level != null && (level.m_46467_() % 40L) == 5L) {
            return;
        }
        int interval = LagFixConfig.getStorageTerminalInterval();
        if (interval > 1 && (this.lagfix$termTick++ % interval) != 0) {
            ci.cancel();
        }
    }
}
