package com.omnicore.plus.enchantment.custom;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

public class PyreticCoreEnchantment extends Enchantment {
    public PyreticCoreEnchantment(Rarity rarity, EquipmentSlot... slots) {
        super(rarity, EnchantmentCategory.ARMOR_CHEST, slots);
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }
}
