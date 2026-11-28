package com.omnicore.plus.enchantment.custom;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * ⚔️ Flurry Dance (ระบำใบมีด - Twinblade / Sai / Fast Weapons)
 * ฟันต่อเนื่องโดยไม่หยุด จะสะสมความเร็วโจมตี +8% ต่อฮิต (สูงสุด +40%)
 */
public class FlurryDanceEnchantment extends Enchantment {
    public FlurryDanceEnchantment(Rarity rarity, EquipmentSlot... slots) {
        super(rarity, EnchantmentCategory.WEAPON, slots);
    }

    @Override
    public int getMinCost(int level) {
        return 10 + (level - 1) * 8;
    }

    @Override
    public int getMaxCost(int level) {
        return this.getMinCost(level) + 20;
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }
}
