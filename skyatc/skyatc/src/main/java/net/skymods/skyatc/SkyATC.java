package net.skymods.skyatc;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.skymods.skyatc.network.AtcNetwork;

@Mod(SkyATC.MODID)
public class SkyATC {
    public static final String MODID = "skyatc";

    public SkyATC() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        AtcRegistry.BLOCKS.register(modBus);
        AtcRegistry.ITEMS.register(modBus);
        AtcRegistry.TABS.register(modBus);
        modBus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(AtcNetwork::register);
    }
}
