package com.omnicore.plus.network;

import com.omnicore.plus.enchantment.ModPlusEnchantments;
import com.omnicore.plus.rpg.PlusMultislashHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class AirSwingSlashPacket {
    public AirSwingSlashPacket() {}

    public static void encode(AirSwingSlashPacket msg, FriendlyByteBuf buf) {}

    public static AirSwingSlashPacket decode(FriendlyByteBuf buf) {
        return new AirSwingSlashPacket();
    }

    public static void handle(AirSwingSlashPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null || !player.isAlive() || player.isSpectator()) return;

            // Attack cooldown check (at least 80% charged)
            if (player.getAttackStrengthScale(0.5f) < 0.80f) return;

            ItemStack weapon = player.getMainHandItem();
            int level = EnchantmentHelper.getItemEnchantmentLevel(ModPlusEnchantments.MULTISLASH.get(), weapon);
            if (level <= 0) return;

            // Trigger air-swing multislash wave!
            PlusMultislashHandler.executeMultislash(player, weapon, level, null);
            player.resetAttackStrengthTicker();
        });
        ctx.get().setPacketHandled(true);
    }
}
