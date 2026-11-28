package com.omnicore.plus.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModPlusNetwork {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation("omnicoreplus", "main"),
            () -> PROTOCOL_VERSION,
            NetworkRegistry.acceptMissingOr(PROTOCOL_VERSION),
            NetworkRegistry.acceptMissingOr(PROTOCOL_VERSION)
    );

    public static void registerPackets() {
        int id = 0;
        CHANNEL.messageBuilder(CombatIndicatorPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(CombatIndicatorPacket::encode)
                .decoder(CombatIndicatorPacket::decode)
                .consumerMainThread(CombatIndicatorPacket::handle)
                .add();

        CHANNEL.messageBuilder(AirSwingSlashPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(AirSwingSlashPacket::encode)
                .decoder(AirSwingSlashPacket::decode)
                .consumerMainThread(AirSwingSlashPacket::handle)
                .add();
    }

    public static void sendToTracking(net.minecraft.world.entity.Entity entity, Object packet) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity), packet);
    }

    public static void sendToPlayer(ServerPlayer player, Object packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }
}
