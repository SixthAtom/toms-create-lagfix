package com.lars.lagfix;

import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class LagFixMixinPlugin implements IMixinConfigPlugin {
    private boolean hasTomsStorage;
    private boolean hasCreate;

    @Override
    public void onLoad(String mixinPackage) {
        ClassLoader cl = LagFixMixinPlugin.class.getClassLoader();
        this.hasTomsStorage = cl.getResource("com/tom/storagemod/util/MultiItemHandler.class") != null;
        this.hasCreate = cl.getResource("com/simibubi/create/foundation/item/ItemHelper.class") != null;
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
