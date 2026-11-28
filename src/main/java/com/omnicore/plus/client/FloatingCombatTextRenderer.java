package com.omnicore.plus.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.omnicore.plus.config.OmniPlusConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "omnicoreplus", bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class FloatingCombatTextRenderer {

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            FloatingCombatTextManager.clientTick();
        }
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;

        // ตรวจสอบคอนฟิกว่าเปิดแสดงผลหรือไม่
        try {
            if (OmniPlusConfig.INSTANCE != null && OmniPlusConfig.INSTANCE.showMobCombatIndicators != null) {
                if (!OmniPlusConfig.INSTANCE.showMobCombatIndicators.get()) return;
            }
        } catch (Throwable ignored) {}

        if (FloatingCombatTextManager.ACTIVE_INDICATORS.isEmpty()) return;

        Minecraft mc = Minecraft.getInstance();
        Camera camera = event.getCamera();
        Vec3 camPos = camera.getPosition();
        Font font = mc.font;
        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();

        double globalScale = 1.0;
        try {
            if (OmniPlusConfig.INSTANCE != null && OmniPlusConfig.INSTANCE.combatTextScale != null) {
                globalScale = OmniPlusConfig.INSTANCE.combatTextScale.get();
            }
        } catch (Throwable ignored) {}

        PoseStack poseStack = event.getPoseStack();

        for (FloatingCombatTextManager.CombatIndicator ind : FloatingCombatTextManager.ACTIVE_INDICATORS) {
            double rx = ind.x - camPos.x;
            double ry = ind.y - camPos.y;
            double rz = ind.z - camPos.z;

            // ตรวจสอบระยะห่าง (ไม่เกิน 32 บล็อก)
            if (rx * rx + ry * ry + rz * rz > 1024) continue;

            float alpha = ind.getAlpha();
            int alphaInt = (int) (alpha * 255) << 24;
            int renderColor = (ind.color & 0x00FFFFFF) | alphaInt;

            float finalScale = (float) (0.025f * ind.scale * globalScale);

            poseStack.pushPose();
            poseStack.translate(rx, ry, rz);
            poseStack.mulPose(camera.rotation()); // หมุนหน้าเข้าหากล้องแบบ 3D Billboard เสมอ
            poseStack.scale(-finalScale, -finalScale, finalScale);

            float textX = -font.width(ind.text) / 2.0f;
            font.drawInBatch(ind.text, textX, 0, renderColor, false, poseStack.last().pose(), bufferSource, Font.DisplayMode.NORMAL, 0, 15728880);

            poseStack.popPose();
        }

        bufferSource.endBatch();
    }
}
