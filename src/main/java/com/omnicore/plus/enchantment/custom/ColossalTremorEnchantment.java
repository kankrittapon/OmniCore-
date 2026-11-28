package com.omnicore.plus.enchantment.custom;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * 💥 Colossal Tremor (ปฐพีสะเทือน - Claymore / Greathammer / Heavy Weapons)
 * ทุบพื้นสร้างคลื่นกระแทก 4 บล็อก ทำให้ศัตรูลอยและติดสตัน 1.5 วินาที
 */
public class ColossalTremorEnchantment extends Enchantment {
    public ColossalTremorEnchantment(Rarity rarity, EquipmentSlot... slots) {
        super(rarity, EnchantmentCategory.WEAPON, slots);
    }

    @Override
    public int getMinCost(int level) {
        return 15 + (level - 1) * 12;
    }

    @Override
    public int getMaxCost(int level) {
        return this.getMinCost(level) + 30;
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }
}
