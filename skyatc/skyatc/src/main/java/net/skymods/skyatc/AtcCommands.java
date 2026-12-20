package net.skymods.skyatc;

import com.mojang.brigadier.context.CommandContext;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.skymods.skyatc.data.AtcData;
import net.skymods.skyatc.data.Beacon;
import net.skymods.skyatc.data.Runway;
import net.skymods.skyatc.network.AtcNetwork;

@Mod.EventBusSubscriber(modid = SkyATC.MODID)
public final class AtcCommands {
    private AtcCommands() {}

    @SubscribeEvent
    public static void onRegister(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("skyatc")
                .requires(s -> s.hasPermission(2))
                .then(Commands.literal("list").executes(AtcCommands::list))
                .then(Commands.literal("reset").executes(AtcCommands::reset)));
    }

    private static int list(CommandContext<CommandSourceStack> c) {
        AtcData d = AtcData.get(c.getSource().getServer());
        StringBuilder sb = new StringBuilder();
        sb.append(d.runways.size()).append(" piste(s), ").append(d.beacons.size()).append(" balise(s)");
        for (Runway r : d.runways) {
            sb.append("\n- Piste ").append(r.name()).append(" ").append((int) r.length()).append(" m  A=")
              .append(r.a.toShortString()).append(" B=").append(r.b.toShortString())
              .append(r.ilsA != null ? "  [ILS " + r.endName(true) + "]" : "")
              .append(r.ilsB != null ? "  [ILS " + r.endName(false) + "]" : "");
        }
        for (Beacon b : d.beacons) {
            sb.append("\n- Balise ").append(b.name).append(" ").append(b.pos.toShortString());
        }
        String text = sb.toString();
        c.getSource().sendSuccess(() -> Component.literal(text), false);
        return 1;
    }

    private static int reset(CommandContext<CommandSourceStack> c) {
        AtcData.get(c.getSource().getServer()).clearAll();
        AtcNetwork.syncAll(c.getSource().getServer());
        c.getSource().sendSuccess(() -> Component.literal("Pistes et balises effacées."), true);
        return 1;
    }
}
