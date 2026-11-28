package com.omnicore.plus.config;

import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public class OmniPlusConfig {
    public static final ForgeConfigSpec SPEC;
    public static final OmniPlusConfig INSTANCE;

    // [floating_combat_text]
    public final ForgeConfigSpec.BooleanValue showMobCombatIndicators;
    public final ForgeConfigSpec.BooleanValue showPlayerBuffIndicators;
    public final ForgeConfigSpec.DoubleValue combatTextScale;

    // [simply_swords_enchantments]
    public final ForgeConfigSpec.BooleanValue enableIaidoStep;
    public final ForgeConfigSpec.BooleanValue enableSoulHarvest;
    public final ForgeConfigSpec.BooleanValue enableFlurryDance;
    public final ForgeConfigSpec.BooleanValue enableColossalTremor;
    public final ForgeConfigSpec.BooleanValue enablePiercingThrust;

    // [rpg_effects]
    public final ForgeConfigSpec.BooleanValue rpgEffectsEnabled;
    public final ForgeConfigSpec.BooleanValue multislashEnabled;
    public final ForgeConfigSpec.DoubleValue shadowVeilBackstabMult;
    public final ForgeConfigSpec.DoubleValue berserkLifestealPercent;
    public final ForgeConfigSpec.DoubleValue titanDamageReduction;
    public final ForgeConfigSpec.DoubleValue titanReflectPercent;

    static {
        Pair<OmniPlusConfig, ForgeConfigSpec> specPair = new ForgeConfigSpec.Builder().configure(OmniPlusConfig::new);
        SPEC = specPair.getRight();
        INSTANCE = specPair.getLeft();
    }

    private OmniPlusConfig(ForgeConfigSpec.Builder builder) {
        builder.comment("==================================================================",
                        " OmniCore+ RPG & Modpack Expansion Configuration (.toml)",
                        " การตั้งค่าระบบ RPG 13 Status Effects, Simply Swords & Floating Combat Text",
                        "==================================================================");

        builder.push("floating_combat_text");
        showMobCombatIndicators = builder
                .comment("เปิด/ปิด การแสดงข้อความลอย (Critical, Back Attack, Exposed) เหนือหัว Mob")
                .define("showMobCombatIndicators", true);

        showPlayerBuffIndicators = builder
                .comment("เปิด/ปิด การแสดงบัฟของผู้เล่น (Berserk Lifesteal, Bastion Reflect) บน Action Bar")
                .define("showPlayerBuffIndicators", true);

        combatTextScale = builder
                .comment("ขนาดตัวอักษรของข้อความลอย 3D เหนือหัว Mob (0.5 ถึง 2.5, ค่าเริ่มต้น: 1.0)")
                .defineInRange("combatTextScale", 1.0, 0.5, 2.5);
        builder.pop();

        builder.push("simply_swords_enchantments");
        enableIaidoStep = builder
                .comment("เปิดใช้งานมนต์สะกด Iaido Step (Katana/Rapier: พุ่งทะลวงตลบหลัง)")
                .define("enableIaidoStep", true);

        enableSoulHarvest = builder
                .comment("เปิดใช้งานมนต์สะกด Soul Harvest (Scythe: ดูดวิญญาณเพิ่มพลัง)")
                .define("enableSoulHarvest", true);

        enableFlurryDance = builder
                .comment("เปิดใช้งานมนต์สะกด Flurry Dance (Twinblade/Sai: สะสมความเร็วฟัน)")
                .define("enableFlurryDance", true);

        enableColossalTremor = builder
                .comment("เปิดใช้งานมนต์สะกด Colossal Tremor (Claymore/Greathammer: ทุบพื้นสร้างคลื่นช็อก)")
                .define("enableColossalTremor", true);

        enablePiercingThrust = builder
                .comment("เปิดใช้งานมนต์สะกด Piercing Thrust (Spear/Glaive: แทงไกลทะลุเกราะ)")
                .define("enablePiercingThrust", true);
        builder.pop();

        builder.push("rpg_effects");
        rpgEffectsEnabled = builder
                .comment("เปิด/ปิด ระบบ 13 RPG Status Effects ทั้งหมด")
                .define("rpgEffectsEnabled", true);

        multislashEnabled = builder
                .comment("เปิด/ปิด ระบบคลื่นดาบผ่ากว้าง Multislash")
                .define("multislashEnabled", true);

        shadowVeilBackstabMult = builder
                .comment("ตัวคูณความเสียหายเมื่อแทงข้างหลัง (Shadow Veil Backstab)")
                .defineInRange("shadowVeilBackstabMult", 2.5, 1.0, 10.0);

        berserkLifestealPercent = builder
                .comment("เปอร์เซ็นต์ดูดเลือดของสถานะ Berserk (0.15 = 15%)")
                .defineInRange("berserkLifestealPercent", 0.15, 0.01, 1.0);

        titanDamageReduction = builder
                .comment("เปอร์เซ็นต์ลดความเสียหายของ Titan Bastion (0.60 = ลด 60%)")
                .defineInRange("titanDamageReduction", 0.60, 0.10, 0.95);

        titanReflectPercent = builder
                .comment("เปอร์เซ็นต์สะท้อนดาเมจของ Titan Bastion (0.25 = 25%)")
                .defineInRange("titanReflectPercent", 0.25, 0.05, 1.0);
        builder.pop();
    }
}
