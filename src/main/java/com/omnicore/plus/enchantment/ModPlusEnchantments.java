package com.omnicore.plus.enchantment;

import com.omnicore.plus.enchantment.custom.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModPlusEnchantments {
    public static final DeferredRegister<Enchantment> ENCHANTMENTS =
            DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, "omnicoreplus");

    // === 8 Core RPG Enchantments ===
    public static final RegistryObject<Enchantment> MULTISLASH =
            ENCHANTMENTS.register("multislash", () -> new MultislashEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAINHAND));

    public static final RegistryObject<Enchantment> SHADOW_EDGE =
            ENCHANTMENTS.register("shadow_edge", () -> new ShadowEdgeEnchantment(Enchantment.Rarity.UNCOMMON, EquipmentSlot.MAINHAND));

    public static final RegistryObject<Enchantment> BASTION_SPIKES =
            ENCHANTMENTS.register("bastion_spikes", () -> new BastionSpikesEnchantment(Enchantment.Rarity.UNCOMMON, EquipmentSlot.CHEST));

    public static final RegistryObject<Enchantment> AERIAL_GRACE =
            ENCHANTMENTS.register("aerial_grace", () -> new AerialGraceEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.FEET));

    public static final RegistryObject<Enchantment> PYRETIC_CORE =
            ENCHANTMENTS.register("pyretic_core", () -> new PyreticCoreEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.CHEST));

    public static final RegistryObject<Enchantment> EAGLES_EYE =
            ENCHANTMENTS.register("eagles_eye", () -> new EaglesEyeEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAINHAND));

    public static final RegistryObject<Enchantment> TESLA_COIL =
            ENCHANTMENTS.register("tesla_coil", () -> new TeslaCoilEnchantment(Enchantment.Rarity.VERY_RARE, EquipmentSlot.MAINHAND));

    public static final RegistryObject<Enchantment> BLOODLETTER_PACT =
            ENCHANTMENTS.register("bloodletter_pact", () -> new BloodletterPactEnchantment(Enchantment.Rarity.VERY_RARE, EquipmentSlot.MAINHAND));

    // === 5 Simply Swords Archetype Enchantments ===
    public static final RegistryObject<Enchantment> IAIDO_STEP =
            ENCHANTMENTS.register("iaido_step", () -> new IaidoStepEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAINHAND));

    public static final RegistryObject<Enchantment> SOUL_HARVEST =
            ENCHANTMENTS.register("soul_harvest", () -> new SoulHarvestEnchantment(Enchantment.Rarity.RARE, EquipmentSlot.MAINHAND));

    public static final RegistryObject<Enchantment> FLURRY_DANCE =
            ENCHANTMENTS.register("flurry_dance", () -> new FlurryDanceEnchantment(Enchantment.Rarity.UNCOMMON, EquipmentSlot.MAINHAND));

    public static final RegistryObject<Enchantment> COLOSSAL_TREMOR =
            ENCHANTMENTS.register("colossal_tremor", () -> new ColossalTremorEnchantment(Enchantment.Rarity.VERY_RARE, EquipmentSlot.MAINHAND));

    public static final RegistryObject<Enchantment> PIERCING_THRUST =
            ENCHANTMENTS.register("piercing_thrust", () -> new PiercingThrustEnchantment(Enchantment.Rarity.UNCOMMON, EquipmentSlot.MAINHAND));

    public static void register(IEventBus bus) {
        ENCHANTMENTS.register(bus);
    }
}
