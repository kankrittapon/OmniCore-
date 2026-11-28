package com.omnicore.plus.enchantment.custom;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * 💀 Soul Harvest (เกี่ยววิญญาณ - Scythe / Swords)
 * สังหารศัตรูจะดูดดวงวิญญาณฟื้นเลือด + บัฟดาเมจการโจมตีถัดไป 35%
 */
public class SoulHarvestEnchantment extends Enchantment {
    public SoulHarvestEnchantment(Rarity rarity, EquipmentSlot... slots) {
        super(rarity, EnchantmentCategory.WEAPON, slots);
    }

    @Override
    public int getMinCost(int level) {
        return 14 + (level - 1) * 10;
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
