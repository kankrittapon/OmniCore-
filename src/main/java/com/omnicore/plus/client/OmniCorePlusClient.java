package com.omnicore.plus.client;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModLoadingContext;

/**
 * 🖥️ Client-only initializations & methods
 * แยกโค้ดและคลาสฝั่ง Client ทั้งหมดออกจาก Main Mod เพื่อป้องกัน Dedicated Server แครช 100%
 */
@OnlyIn(Dist.CLIENT)
public class OmniCorePlusClient {

    public static void init() {
        // ลงทะเบียนหน้าต่าง Config Screen สำหรับเมนู Mods ของ Minecraft ฝั่ง Client เท่านั้น
        ModLoadingContext.get().registerExtensionPoint(
                ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new RpgSettingsScreen(parent))
        );
    }

    public static void openSettingsScreen() {
        Minecraft.getInstance().setScreen(new RpgSettingsScreen());
    }

    public static void handleCombatIndicator(double x, double y, double z, String text, int color, float scale) {
        FloatingCombatTextManager.spawnIndicator(x, y, z, text, color, scale);
    }
}
