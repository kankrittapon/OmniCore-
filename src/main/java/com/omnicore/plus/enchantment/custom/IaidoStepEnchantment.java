package com.omnicore.plus.enchantment.custom;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * 🗡️ Iaido Step (อิไอโดะก้าวพริบตา - Katana / Rapier / Swords)
 * เมื่อวิ่ง Sprint + ย่อง (Shift) ฟันศัตรู จะพุ่งทะลุไปข้างหลังเป้าหมาย 100% พร้อมทำ Back Attack
 */
public class IaidoStepEnchantment extends Enchantment {
    public IaidoStepEnchantment(Rarity rarity, EquipmentSlot... slots) {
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

    @Override
    public boolean canEnchant(ItemStack stack) {
        return stack.getItem() instanceof SwordItem || super.canEnchant(stack);
    }
}
