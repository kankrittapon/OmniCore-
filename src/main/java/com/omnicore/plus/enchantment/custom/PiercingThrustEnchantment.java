package com.omnicore.plus.enchantment.custom;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * 🎯 Piercing Thrust (แทงทะลวงเกราะ - Spear / Glaive / Polearms)
 * ขยายระยะการโจมตี +2.0 บล็อก และไม่สนเกราะป้องกัน 30%
 */
public class PiercingThrustEnchantment extends Enchantment {
    public PiercingThrustEnchantment(Rarity rarity, EquipmentSlot... slots) {
        super(rarity, EnchantmentCategory.WEAPON, slots);
    }

    @Override
    public int getMinCost(int level) {
        return 12 + (level - 1) * 10;
    }

    @Override
    public int getMaxCost(int level) {
        return this.getMinCost(level) + 25;
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }
}
