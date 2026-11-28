package com.omnicore.plus.client;

import com.omnicore.plus.config.OmniPlusConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class RpgSettingsScreen extends Screen {

    private final Screen parentScreen;
    private Button mobIndicatorsBtn;
    private Button playerBuffsBtn;
    private Button scaleBtn;
    private Button simplySwordsBtn;

    public RpgSettingsScreen(Screen parentScreen) {
        super(Component.literal("OmniCore+ RPG Settings"));
        this.parentScreen = parentScreen;
    }

    public RpgSettingsScreen() {
        this(null);
    }

    @Override
    public boolean isPauseScreen() {
        return this.parentScreen != null ? this.parentScreen.isPauseScreen() : true;
    }

    @Override
    public void onClose() {
        try {
            OmniPlusConfig.SPEC.save();
        } catch (Throwable ignored) {}
        if (this.parentScreen != null && this.minecraft != null) {
            this.minecraft.setScreen(this.parentScreen);
        } else {
            super.onClose();
        }
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int startY = this.height / 4;

        // 1. Mob Combat Text Toggle
        boolean showMob = OmniPlusConfig.INSTANCE.showMobCombatIndicators.get();
        mobIndicatorsBtn = Button.builder(
                Component.literal("Mob Combat Text: " + (showMob ? "§a[เปิด / ON]" : "§c[ปิด / OFF]")),
                btn -> {
                    boolean next = !OmniPlusConfig.INSTANCE.showMobCombatIndicators.get();
                    OmniPlusConfig.INSTANCE.showMobCombatIndicators.set(next);
                    try { OmniPlusConfig.SPEC.save(); } catch (Throwable ignored) {}
                    btn.setMessage(Component.literal("Mob Combat Text: " + (next ? "§a[เปิด / ON]" : "§c[ปิด / OFF]")));
                }
        ).bounds(centerX - 120, startY, 240, 20)
        .tooltip(Tooltip.create(Component.literal("แสดงตัวหนังสือลอย 3D (Critical, Back Attack, Exposed) เหนือหัวม็อบ")))
        .build();
        addRenderableWidget(mobIndicatorsBtn);

        // 2. Player Buffs Toggle
        boolean showPlayer = OmniPlusConfig.INSTANCE.showPlayerBuffIndicators.get();
        playerBuffsBtn = Button.builder(
                Component.literal("Player Buffs (Action Bar): " + (showPlayer ? "§a[เปิด / ON]" : "§c[ปิด / OFF]")),
                btn -> {
                    boolean next = !OmniPlusConfig.INSTANCE.showPlayerBuffIndicators.get();
                    OmniPlusConfig.INSTANCE.showPlayerBuffIndicators.set(next);
                    try { OmniPlusConfig.SPEC.save(); } catch (Throwable ignored) {}
                    btn.setMessage(Component.literal("Player Buffs (Action Bar): " + (next ? "§a[เปิด / ON]" : "§c[ปิด / OFF]")));
                }
        ).bounds(centerX - 120, startY + 26, 240, 20)
        .tooltip(Tooltip.create(Component.literal("แสดงบัฟและการดูดเลือด (Berserk, Bastion Reflect) บน Action Bar ของผู้เล่น")))
        .build();
        addRenderableWidget(playerBuffsBtn);

        // 3. Text Scale Button
        double scale = OmniPlusConfig.INSTANCE.combatTextScale.get();
        scaleBtn = Button.builder(
                Component.literal("Combat Text Scale: §e" + String.format("%.1fx", scale)),
                btn -> {
                    double current = OmniPlusConfig.INSTANCE.combatTextScale.get();
                    double next = (current >= 1.5) ? 0.8 : (current + 0.2);
                    OmniPlusConfig.INSTANCE.combatTextScale.set(next);
                    try { OmniPlusConfig.SPEC.save(); } catch (Throwable ignored) {}
                    btn.setMessage(Component.literal("Combat Text Scale: §e" + String.format("%.1fx", next)));
                }
        ).bounds(centerX - 120, startY + 52, 240, 20)
        .tooltip(Tooltip.create(Component.literal("ปรับขนาดตัวอักษรของข้อความลอย 3D เหนือหัวม็อบ (0.8x - 1.5x)")))
        .build();
        addRenderableWidget(scaleBtn);

        // 4. Simply Swords Passives Toggle
        boolean ssEnabled = OmniPlusConfig.INSTANCE.enableIaidoStep.get();
        simplySwordsBtn = Button.builder(
                Component.literal("Simply Swords Passives: " + (ssEnabled ? "§a[เปิด / ON]" : "§c[ปิด / OFF]")),
                btn -> {
                    boolean next = !OmniPlusConfig.INSTANCE.enableIaidoStep.get();
                    OmniPlusConfig.INSTANCE.enableIaidoStep.set(next);
                    OmniPlusConfig.INSTANCE.enableSoulHarvest.set(next);
                    OmniPlusConfig.INSTANCE.enableFlurryDance.set(next);
                    OmniPlusConfig.INSTANCE.enableColossalTremor.set(next);
                    OmniPlusConfig.INSTANCE.enablePiercingThrust.set(next);
                    try { OmniPlusConfig.SPEC.save(); } catch (Throwable ignored) {}
                    btn.setMessage(Component.literal("Simply Swords Passives: " + (next ? "§a[เปิด / ON]" : "§c[ปิด / OFF]")));
                }
        ).bounds(centerX - 120, startY + 78, 240, 20)
        .tooltip(Tooltip.create(Component.literal("เปิด/ปิด มนต์สะกดเฉพาะทางของ Simply Swords (Iaido, Soul Harvest, Flurry, Tremor, Thrust)")))
        .build();
        addRenderableWidget(simplySwordsBtn);

        // 5. Done Button
        addRenderableWidget(Button.builder(
                Component.literal("§aเสร็จสิ้น / Done"),
                btn -> onClose()
        ).bounds(centerX - 60, startY + 115, 120, 20).build());
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float partialTick) {
        renderBackground(gfx);
        int centerX = this.width / 2;
        gfx.drawCenteredString(this.font, "§6§l⚔️ OmniCore+ RPG & Combat Settings ⚙️", centerX, this.height / 4 - 32, 0xFFFFFF);
        gfx.drawCenteredString(this.font, "§7ตั้งค่าการแสดงผลตัวหนังสือดาเมจ และระบบบัฟสแตนซ์ของเกม", centerX, this.height / 4 - 16, 0xAAAAAA);
        super.render(gfx, mouseX, mouseY, partialTick);
    }
}
