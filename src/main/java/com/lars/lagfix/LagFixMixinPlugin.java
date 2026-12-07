package com.lars.lagfix;

import java.util.List;
import java.util.Set;
import net.minecraftforge.fml.loading.FMLLoader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class LagFixMixinPlugin implements IMixinConfigPlugin {
    private static final Logger LOGGER = LogManager.getLogger("toms_create_lagfix");
    private boolean hasTomsStorage;
    private boolean hasCreate;

    @Override
    public void onLoad(String mixinPackage) {
        this.hasTomsStorage = FMLLoader.getLoadingModList().getModFileById("toms_storage") != null;
        this.hasCreate = FMLLoader.getLoadingModList().getModFileById("create") != null;
        LOGGER.info("LagFix MixinPlugin initialized: toms_storage={}, create={}", this.hasTomsStorage, this.hasCreate);
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (targetClassName.startsWith("com.simibubi.create.")) {
            return this.hasCreate && this.hasTomsStorage;
        }
        if (targetClassName.startsWith("com.tom.storagemod.")) {
            return this.hasTomsStorage;
        }
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
