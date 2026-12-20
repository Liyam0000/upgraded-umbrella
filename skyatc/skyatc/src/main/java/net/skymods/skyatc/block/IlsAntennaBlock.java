package net.skymods.skyatc.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.skymods.skyatc.data.AtcData;
import net.skymods.skyatc.data.Runway;
import net.skymods.skyatc.network.AtcNetwork;

/**
 * Antenne ILS. Clic droit : active / désactive l'ILS pour l'extrémité de piste la plus proche
 * (dans un rayon de 150 blocs). Pose-la à côté du seuil d'atterrissage voulu.
 */
public class IlsAntennaBlock extends Block {
    private static final double RANGE = 150.0;

    public IlsAntennaBlock(Properties props) {
        super(props);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        MinecraftServer server = level.getServer();
        if (server == null) return InteractionResult.PASS;

        AtcData d = AtcData.get(server);
        Runway best = null;
        boolean bestA = true;
        double bestD = RANGE * RANGE;
        for (Runway r : d.runways) {
            for (boolean endA : new boolean[] { true, false }) {
                BlockPos p = endA ? r.a : r.b;
                double dd = p.distSqr(pos);
                if (dd < bestD) {
                    bestD = dd;
                    best = r;
                    bestA = endA;
                }
            }
        }
        if (best == null) {
            player.displayClientMessage(Component.literal(
                    "Aucune piste à moins de 150 blocs. Crée d'abord une piste avec les marqueurs."), true);
            return InteractionResult.SUCCESS;
        }

        BlockPos current = bestA ? best.ilsA : best.ilsB;
        boolean enable = current == null || !current.equals(pos);
        if (bestA) best.ilsA = enable ? pos.immutable() : null;
        else best.ilsB = enable ? pos.immutable() : null;
        d.setDirty();
        AtcNetwork.syncAll(server);
        player.displayClientMessage(Component.literal("ILS piste " + best.endName(bestA) + " : "
                + (enable ? "activé" : "désactivé")), true);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!level.isClientSide && !state.is(newState.getBlock())) {
            MinecraftServer server = level.getServer();
            if (server != null) {
                AtcData.get(server).clearIlsAt(pos);
                AtcNetwork.syncAll(server);
            }
        }
        super.onRemove(state, level, pos, newState, moved);
    }
}
