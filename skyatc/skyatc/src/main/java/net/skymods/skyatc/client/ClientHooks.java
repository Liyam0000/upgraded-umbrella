package net.skymods.skyatc.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;

/** Points d'entrée client (appelés via DistExecutor, jamais chargés sur un serveur dédié). */
public final class ClientHooks {
    private ClientHooks() {}

    public static void openTower(BlockPos pos) {
        Minecraft.getInstance().setScreen(new TowerScreen(pos));
    }

    public static void openFlightPlan(InteractionHand hand) {
        Minecraft.getInstance().setScreen(new FlightPlanScreen(hand));
    }
}
