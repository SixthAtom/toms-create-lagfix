package com.lars.lagfix.mixin;

import com.lars.lagfix.LagFixConfig;
import com.tom.storagemod.tile.LevelEmitterBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LevelEmitterBlockEntity.class, remap = false)
public abstract class LevelEmitterBlockEntityMixin {
    @Shadow
    private LazyOptional<IItemHandler> top;

    @Unique
    private boolean lagfix$dirty = true;

    @Inject(method = "updateServer", at = @At("HEAD"), cancellable = true)
    private void lagfix$throttleUpdate(CallbackInfo ci) {
        if (!LagFixConfig.isLevelEmitterStaggerEnabled()) return;
        BlockEntity self = (BlockEntity) (Object) this;
        Level level = self.m_58904_();
        if (level == null || level.f_46443_) return;
        long time = level.m_46467_();

        if (time % 20L == 1L) {
            if (this.top != null && this.top.isPresent() && (time % 100L != 1L)) {
                ci.cancel();
            }
            return;
        }

        if (time % 10L == 2L) {
            if (this.lagfix$dirty) {
                this.lagfix$dirty = false;
                return;
            }
            int buckets = LagFixConfig.getLevelEmitterBuckets();
            if (buckets > 1) {
                BlockPos pos = self.m_58899_();
                int bucket = Math.floorMod(pos.hashCode(), buckets);
                if (Math.floorMod(time / 10L, (long) buckets) != bucket) {
                    ci.cancel();
                }
            }
        }
    }

    @Inject(method = {"setFilter", "setCount", "setLessThan"}, at = @At("HEAD"))
    private void lagfix$resetOnChange(CallbackInfo ci) {
        this.lagfix$dirty = true;
    }
}
