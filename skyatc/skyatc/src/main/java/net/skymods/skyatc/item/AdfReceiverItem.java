package net.skymods.skyatc.item;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.skymods.skyatc.data.AtcData;
import net.skymods.skyatc.data.Beacon;

/**
 * Récepteur radio (ADF). Clic droit : balise NDB suivante. Quand il est dans l'inventaire,
 * le HUD affiche le relèvement et la distance de la balise choisie.
 */
public class AdfReceiverItem extends Item {

    public AdfReceiverItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && level.getServer() != null) {
            List<Beacon> list = AtcData.get(level.getServer()).beacons;
            if (list.isEmpty()) {
                player.displayClientMessage(Component.literal("Aucune balise NDB dans ce monde."), true);
            } else {
                String cur = stack.getOrCreateTag().getString("beacon");
                int idx = -1;
                for (int i = 0; i < list.size(); i++) {
                    if (list.get(i).name.equals(cur)) idx = i;
                }
                Beacon next = list.get((idx + 1) % list.size());
                stack.getOrCreateTag().putString("beacon", next.name);
                player.displayClientMessage(Component.literal("ADF -> " + next.name), true);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tips, TooltipFlag flag) {
        String b = stack.hasTag() ? stack.getTag().getString("beacon") : "";
        tips.add(Component.literal(b.isEmpty() ? "Aucune balise — clic droit pour choisir" : "Balise : " + b)
                .withStyle(ChatFormatting.GRAY));
    }
}
