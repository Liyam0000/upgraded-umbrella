package net.skymods.skyatc.block;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.skymods.skyatc.data.AtcData;
import net.skymods.skyatc.data.Runway;
import net.skymods.skyatc.network.AtcNetwork;

/**
 * Marqueur de seuil de piste. Clic droit sur un premier marqueur, puis sur un second :
 * une piste est créée entre les deux (cap, longueur et numéro déduits).
 */
public class RunwayMarkerBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 1, 16);
    private static final String PENDING = "skyatc_pending_marker";
    private static final double MIN_LENGTH = 20.0;

    public RunwayMarkerBlock(Properties props) {
        super(props);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        MinecraftServer server = level.getServer();
        if (server == null) return InteractionResult.PASS;
        if (level.dimension() != Level.OVERWORLD) {
            player.displayClientMessage(Component.literal("Les pistes ne fonctionnent que dans l'Overworld."), true);
            return InteractionResult.SUCCESS;
        }

        CompoundTag data = player.getPersistentData();
        if (!data.contains(PENDING)) {
            data.putLong(PENDING, pos.asLong());
            player.displayClientMessage(Component.literal(
                    "Premier seuil enregistré. Clique sur l'autre extrémité de la piste."), true);
            return InteractionResult.SUCCESS;
        }

        BlockPos first = BlockPos.of(data.getLong(PENDING));
        data.remove(PENDING);

        if (first.equals(pos)) {
            player.displayClientMessage(Component.literal("Sélection annulée."), true);
            return InteractionResult.SUCCESS;
        }
        if (!level.getBlockState(first).is(this)) {
            data.putLong(PENDING, pos.asLong());
            player.displayClientMessage(Component.literal(
                    "Le premier marqueur n'existe plus. Nouveau premier seuil enregistré."), true);
            return InteractionResult.SUCCESS;
        }

        double dx = pos.getX() - first.getX(), dz = pos.getZ() - first.getZ();
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len < MIN_LENGTH) {
            player.displayClientMessage(Component.literal(
                    "Piste trop courte (" + (int) len + " m, minimum " + (int) MIN_LENGTH + " m)."), true);
            return InteractionResult.SUCCESS;
        }

        AtcData atc = AtcData.get(server);
        for (Runway r : atc.runways) {
            if ((r.a.equals(first) && r.b.equals(pos)) || (r.a.equals(pos) && r.b.equals(first))) {
                player.displayClientMessage(Component.literal("Cette piste existe déjà : " + r.name()), true);
                return InteractionResult.SUCCESS;
            }
        }
        Runway r = atc.addRunway(first, pos);
        AtcNetwork.syncAll(server);
        player.sendSystemMessage(Component.literal("Piste " + r.name() + " créée (" + (int) r.length()
                + " m). Pose une antenne ILS près d'un seuil et clique dessus pour activer l'ILS."));
        return InteractionResult.SUCCESS;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!level.isClientSide && !state.is(newState.getBlock())) {
            MinecraftServer server = level.getServer();
            if (server != null) {
                AtcData.get(server).removeRunwaysAt(pos);
                AtcNetwork.syncAll(server);
            }
        }
        super.onRemove(state, level, pos, newState, moved);
    }
}
