package com.omnicore.plus.rpg;

import com.omnicore.plus.config.OmniPlusConfig;
import com.omnicore.plus.enchantment.ModPlusEnchantments;
import com.omnicore.plus.network.CombatIndicatorPacket;
import com.omnicore.plus.network.ModPlusNetwork;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;

public class PlusCombatStanceHandler {

    public static void onPlayerAttack(LivingDamageEvent event) {
        if (!(event.getSource().getEntity() instanceof Player player)) return;
        LivingEntity target = event.getEntity();

        // 2. Berserk Bloodlust (Lifesteal)
        if (isBerserk(player)) {
            ItemStack weapon = player.getMainHandItem();
            int pactLvl = EnchantmentHelper.getItemEnchantmentLevel(ModPlusEnchantments.BLOODLETTER_PACT.get(), weapon);

            float lifestealRatio = 0.15f + (pactLvl * 0.03f);
            float healAmount = event.getAmount() * lifestealRatio;
            player.heal(healAmount);

            if (OmniPlusConfig.INSTANCE.showPlayerBuffIndicators.get()) {
                player.displayClientMessage(Component.literal(String.format("§4§l🩸 BERSERK! §a+%.1f HP §7(Lifesteal)", healAmount)), true);
            }
            ModPlusNetwork.sendToTracking(player, new CombatIndicatorPacket(player.getX(), player.getY() + player.getEyeHeight() + 0.3, player.getZ(), String.format("§4§l🩸 +%.1f HP", healAmount), 0xFFFF2222, 1.0f));

            if (player.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.HEART, player.getX(), player.getY() + 1.2, player.getZ(), 3, 0.2, 0.2, 0.2, 0.05);
            }
        }

        // 8. Toxic Coating
        if (player.hasEffect(MobEffects.POISON) || player.getPersistentData().getBoolean("omnicore_toxic_coated")) {
            target.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1));
            target.getPersistentData().putLong("omnicore_heal_cut_until", System.currentTimeMillis() + 5000L);

            // ส่งข้อความลอยขึ้นเหนือหัว Mob ที่โดนพิษ
            ModPlusNetwork.sendToTracking(target, new CombatIndicatorPacket(target.getX(), target.getY() + target.getEyeHeight() + 0.35, target.getZ(), "§2§l☠️ TOXIC WITHER!", 0xFF55FF55, 1.0f));

            if (target.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.ITEM_SLIME, target.getX(), target.getY() + 1.0, target.getZ(), 8, 0.3, 0.3, 0.3, 0.05);
            }
        }
    }

    public static void onPlayerHurt(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        // 2. Berserk Drawback: รับดาเมจแรงขึ้น 30%
        if (isBerserk(player)) {
            event.setAmount(event.getAmount() * 1.30f);
        }

        // 3. Titan Bastion: ลดดาเมจ 60% + สะท้อนดาเมจ 25%
        if (isTitanBastion(player)) {
            event.setAmount(event.getAmount() * 0.40f);

            if (event.getSource().getEntity() instanceof LivingEntity attacker) {
                ItemStack chest = player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST);
                int spikesLvl = EnchantmentHelper.getItemEnchantmentLevel(ModPlusEnchantments.BASTION_SPIKES.get(), chest);
                float reflectRatio = 0.25f + (spikesLvl * 0.10f);
                float reflectDmg = event.getAmount() * reflectRatio;

                attacker.hurt(player.damageSources().thorns(player), reflectDmg);

                if (OmniPlusConfig.INSTANCE.showPlayerBuffIndicators.get()) {
                    player.displayClientMessage(Component.literal(String.format("§9§l🛡️ BASTION REFLECT! §b%.1f DMG", reflectDmg)), true);
                }
                ModPlusNetwork.sendToTracking(attacker, new CombatIndicatorPacket(attacker.getX(), attacker.getY() + attacker.getEyeHeight() + 0.3, attacker.getZ(), String.format("§9§l🛡️ REFLECT %.1f", reflectDmg), 0xFF55AAFF, 1.0f));

                if (player.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.ENCHANTED_HIT, attacker.getX(), attacker.getY() + 1.0, attacker.getZ(), 8, 0.2, 0.2, 0.2, 0.1);
                    sl.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1.0f, 0.8f);
                }
            }

            ItemStack chest = player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST);
            int spikesLvl = EnchantmentHelper.getItemEnchantmentLevel(ModPlusEnchantments.BASTION_SPIKES.get(), chest);
            float exhaustion = Math.max(0.05f, 0.2f - (spikesLvl * 0.04f));
            player.causeFoodExhaustion(exhaustion);
        }
    }

    public static void onLivingHeal(LivingHealEvent event) {
        if (event.getEntity() instanceof Player player && isBerserk(player)) {
            event.setAmount(event.getAmount() * 0.50f);
        }
    }

    public static boolean isBerserk(Player player) {
        return player.hasEffect(MobEffects.DAMAGE_BOOST) || (player.getHealth() <= player.getMaxHealth() * 0.35f);
    }

    public static boolean isTitanBastion(Player player) {
        return player.hasEffect(MobEffects.DAMAGE_RESISTANCE) && (player.isBlocking() || player.getDeltaMovement().lengthSqr() < 0.005);
    }
}
