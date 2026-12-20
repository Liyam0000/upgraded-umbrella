package net.skymods.skyatc;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.skymods.skyatc.block.ControlTowerBlock;
import net.skymods.skyatc.block.IlsAntennaBlock;
import net.skymods.skyatc.block.NdbBeaconBlock;
import net.skymods.skyatc.block.RunwayMarkerBlock;
import net.skymods.skyatc.item.AdfReceiverItem;
import net.skymods.skyatc.item.FlightPlanItem;

public final class AtcRegistry {
    private AtcRegistry() {}

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, SkyATC.MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, SkyATC.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SkyATC.MODID);

    // Blocs
    public static final RegistryObject<Block> RUNWAY_MARKER = BLOCKS.register("runway_marker",
            () -> new RunwayMarkerBlock(BlockBehaviour.Properties.of().strength(0.5f).noCollission().noOcclusion()));
    public static final RegistryObject<Block> NDB_BEACON = BLOCKS.register("ndb_beacon",
            () -> new NdbBeaconBlock(BlockBehaviour.Properties.of().strength(1.5f).noOcclusion()));
    public static final RegistryObject<Block> ILS_ANTENNA = BLOCKS.register("ils_antenna",
            () -> new IlsAntennaBlock(BlockBehaviour.Properties.of().strength(1.5f).noOcclusion()));
    public static final RegistryObject<Block> CONTROL_TOWER = BLOCKS.register("control_tower",
            () -> new ControlTowerBlock(BlockBehaviour.Properties.of().strength(2.0f)));

    // Items de blocs
    public static final RegistryObject<Item> RUNWAY_MARKER_ITEM = ITEMS.register("runway_marker",
            () -> new BlockItem(RUNWAY_MARKER.get(), new Item.Properties()));
    public static final RegistryObject<Item> NDB_BEACON_ITEM = ITEMS.register("ndb_beacon",
            () -> new BlockItem(NDB_BEACON.get(), new Item.Properties()));
    public static final RegistryObject<Item> ILS_ANTENNA_ITEM = ITEMS.register("ils_antenna",
            () -> new BlockItem(ILS_ANTENNA.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONTROL_TOWER_ITEM = ITEMS.register("control_tower",
            () -> new BlockItem(CONTROL_TOWER.get(), new Item.Properties()));

    // Items
    public static final RegistryObject<Item> FLIGHT_PLAN = ITEMS.register("flight_plan",
            () -> new FlightPlanItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> ADF_RECEIVER = ITEMS.register("adf_receiver",
            () -> new AdfReceiverItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.literal("SkyATC"))
                    .icon(() -> new ItemStack(CONTROL_TOWER_ITEM.get()))
                    .displayItems((params, out) -> {
                        out.accept(RUNWAY_MARKER_ITEM.get());
                        out.accept(ILS_ANTENNA_ITEM.get());
                        out.accept(NDB_BEACON_ITEM.get());
                        out.accept(CONTROL_TOWER_ITEM.get());
                        out.accept(FLIGHT_PLAN.get());
                        out.accept(ADF_RECEIVER.get());
                    })
                    .build());
}
