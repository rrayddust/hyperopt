package com.hyperopt;

import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod(
    modid = HyperOptMod.MODID,
    name = HyperOptMod.NAME,
    version = HyperOptMod.VERSION,
    acceptedMinecraftVersions = "[1.12.2]",
    dependencies = "required-after:mixinbooter"
)
@Mod.EventBusSubscriber(modid = HyperOptMod.MODID)
public class HyperOptMod {
    public static final String MODID = "hyperopt";
    public static final String NAME = "HyperOpt";
    public static final String VERSION = "1.0.0";

    @SubscribeEvent
    public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
        if (event.getModID().equals(MODID)) {
            ConfigManager.sync(MODID, Config.Type.INSTANCE);
        }
    }
}
