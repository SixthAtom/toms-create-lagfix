package com.lars.lagfix;

import net.minecraftforge.fml.IExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.network.NetworkConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod("toms_create_lagfix")
public class LagFixMod {
    public static final String MOD_ID = "toms_create_lagfix";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public LagFixMod() {
        ModLoadingContext.get().registerExtensionPoint(
            IExtensionPoint.DisplayTest.class,
            () -> new IExtensionPoint.DisplayTest(() -> NetworkConstants.IGNORESERVERONLY, (a, b) -> true)
        );
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, LagFixConfig.SPEC, "toms_create_lagfix-common.toml");
        LOGGER.info("Loaded Tom's & Create LagFix (server-side optional)");
    }
}
