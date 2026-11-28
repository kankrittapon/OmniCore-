package com.omnicore.plus.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.OptionsScreen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * ฝังปุ่มการตั้งค่าของ OmniCore+ ลงในหน้าจอ Options/Settings ของ Minecraft โดยตรง
 */
@Mod.EventBusSubscriber(modid = "omnicoreplus", bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class MinecraftSettingsInjector {

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof OptionsScreen optionsScreen) {
            // วางปุ่มที่มุมขวาบนของหน้าจอ OptionsScreen (ไม่ชนกับปุ่มอื่นๆ ของ Minecraft)
            int btnW = 120;
            int btnH = 20;
            int btnX = optionsScreen.width - btnW - 8;
            int btnY = 8;

            Button omniSettingsBtn = Button.builder(
                    Component.literal("§6⚔️ OmniCore+..."),
                    btn -> Minecraft.getInstance().setScreen(new RpgSettingsScreen(optionsScreen))
            ).bounds(btnX, btnY, btnW, btnH)
            .tooltip(Tooltip.create(Component.literal("เปิดหน้าต่างตั้งค่าระบบ RPG, Combat Text และ Simply Swords")))
            .build();

            event.addListener(omniSettingsBtn);
        }
    }
}
