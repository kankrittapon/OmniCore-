package com.omnicore.plus.network;

import com.omnicore.plus.client.FloatingCombatTextManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * ส่งตำแหน่งและข้อความแจ้งเตือนการโจมตี (Critical, Back Attack, Exposed ฯลฯ)
 * ไปให้ Client เรนเดอร์เป็นตัวหนังสือลอย 3D Billboard เหนือหัว Mob
 */
public class CombatIndicatorPacket {
    private final double x;
    private final double y;
    private final double z;
    private final String text;
    private final int color;
    private final float scale;

    public CombatIndicatorPacket(double x, double y, double z, String text, int color, float scale) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.text = text;
        this.color = color;
        this.scale = scale;
    }

    public static void encode(CombatIndicatorPacket pkt, FriendlyByteBuf buf) {
        buf.writeDouble(pkt.x);
        buf.writeDouble(pkt.y);
        buf.writeDouble(pkt.z);
        buf.writeUtf(pkt.text, 128);
        buf.writeInt(pkt.color);
        buf.writeFloat(pkt.scale);
    }

    public static CombatIndicatorPacket decode(FriendlyByteBuf buf) {
        return new CombatIndicatorPacket(
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readUtf(128),
                buf.readInt(),
                buf.readFloat()
        );
    }

    public static void handle(CombatIndicatorPacket pkt, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
                FloatingCombatTextManager.spawnIndicator(pkt.x, pkt.y, pkt.z, pkt.text, pkt.color, pkt.scale);
            });
        });
        ctx.get().setPacketHandled(true);
    }
}
