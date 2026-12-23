package com.matrix.pcapi;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;

@Mod(PCAPIMod.MOD_ID)
public class PCAPIMod {
    public static final String MOD_ID = "pcapi";
    private static final Logger LOGGER = LogUtils.getLogger();

    private static PluginShimManager shimManager;

    public PCAPIMod() {
        shimManager = new PluginShimManager(FMLPaths.GAMEDIR.get());
        shimManager.initAndScan();
        MinecraftForge.EVENT_BUS.register(this);
        LOGGER.info("PCAPI initialized. Plugins folder: {}", shimManager.getPluginsDir());
    }

    public static PluginShimManager getShimManager() {
        return shimManager;
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        shimManager.initAndScan();
    }
}
