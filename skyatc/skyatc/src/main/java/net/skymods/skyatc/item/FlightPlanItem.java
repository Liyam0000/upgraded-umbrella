package net.skymods.skyatc.item;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.skymods.skyatc.client.ClientHooks;

/** Plan de vol : départ, arrivée, altitude de croisière (Y). Clic droit pour éditer. */
public class FlightPlanItem extends Item {

    public FlightPlanItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.openFlightPlan(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tips, TooltipFlag flag) {
        CompoundTag t = stack.getTag();
        if (t == null || !t.contains("dep")) {
            tips.add(Component.literal("Plan vide — clic droit pour le remplir").withStyle(ChatFormatting.GRAY));
            return;
        }
        tips.add(Component.literal("Départ : " + t.getString("dep")).withStyle(ChatFormatting.GRAY));
        tips.add(Component.literal("Arrivée : " + t.getString("arr")).withStyle(ChatFormatting.GRAY));
        tips.add(Component.literal("Altitude de croisière : Y " + t.getInt("alt")).withStyle(ChatFormatting.GRAY));
    }
}
