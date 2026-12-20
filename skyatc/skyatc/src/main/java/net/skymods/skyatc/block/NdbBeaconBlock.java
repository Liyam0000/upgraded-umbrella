package net.skymods.skyatc.block;

import java.util.Locale;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.skymods.skyatc.data.AtcData;
import net.skymods.skyatc.data.Beacon;
import net.skymods.skyatc.network.AtcNetwork;

/** Balise radio NDB. Nom automatique (NDB1, NDB2…), renommable avec une étiquette nommée. */
public class NdbBeaconBlock extends Block {

    public NdbBeaconBlock(Properties props) {
        super(props);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moved) {
        super.onPlace(state, level, pos, oldState, moved);
        if (level.isClientSide || oldState.is(state.getBlock())) return;
        if (level.dimension() != Level.OVERWORLD) return;
        MinecraftServer server = level.getServer();
        if (server == null) return;
        AtcData d = AtcData.get(server);
        if (d.beaconAt(pos) == null) {
            d.addBeacon(pos);
            AtcNetwork.syncAll(server);
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!level.isClientSide && !state.is(newState.getBlock())) {
            MinecraftServer server = level.getServer();
            if (server != null) {
                AtcData.get(server).removeBeaconAt(pos);
                AtcNetwork.syncAll(server);
            }
        }
        super.onRemove(state, level, pos, newState, moved);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        MinecraftServer server = level.getServer();
        if (server == null) return InteractionResult.PASS;
        AtcData d = AtcData.get(server);
        Beacon b = d.beaconAt(pos);
        if (b == null) {
            player.displayClientMessage(Component.literal("Balise non enregistrée (Overworld uniquement)."), true);
            return InteractionResult.SUCCESS;
        }
        ItemStack held = player.getItemInHand(hand);
        if (held.is(Items.NAME_TAG) && held.hasCustomHoverName()) {
            String n = held.getHoverName().getString().trim().toUpperCase(Locale.ROOT).replace(' ', '-');
            if (n.length() > 12) n = n.substring(0, 12);
            if (!n.isEmpty()) {
                b.name = n;
                d.setDirty();
                AtcNetwork.syncAll(server);
                player.displayClientMessage(Component.literal("Balise renommée : " + n), true);
                return InteractionResult.SUCCESS;
            }
        }
        player.displayClientMessage(Component.literal("Balise NDB « " + b.name
                + " » (renomme-la avec une étiquette nommée)"), true);
        return InteractionResult.SUCCESS;
    }
}
