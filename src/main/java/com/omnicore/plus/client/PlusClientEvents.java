package com.omnicore.plus.client;

import com.omnicore.plus.enchantment.ModPlusEnchantments;
import com.omnicore.plus.network.AirSwingSlashPacket;
import com.omnicore.plus.network.ModPlusNetwork;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "omnicoreplus", bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class PlusClientEvents {

    @SubscribeEvent
    public static void onLeftClickEmpty(PlayerInteractEvent.LeftClickEmpty event) {
        Player player = event.getEntity();
        if (player == null || !player.level().isClientSide()) return;

        ItemStack weapon = player.getMainHandItem();
        int level = EnchantmentHelper.getItemEnchantmentLevel(ModPlusEnchantments.MULTISLASH.get(), weapon);
        if (level > 0 && player.getAttackStrengthScale(0.5f) >= 0.80f) {
            ModPlusNetwork.CHANNEL.sendToServer(new AirSwingSlashPacket());
        }
    }
}
