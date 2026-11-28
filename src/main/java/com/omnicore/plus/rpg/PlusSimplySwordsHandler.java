package com.omnicore.plus.rpg;

import com.omnicore.plus.config.OmniPlusConfig;
import com.omnicore.plus.enchantment.ModPlusEnchantments;
import com.omnicore.plus.network.CombatIndicatorPacket;
import com.omnicore.plus.network.ModPlusNetwork;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 🗡️ Simply Swords Archetype Enchantments Handler
 * จัดการกลไกการต่อสู้เฉพาะทางสำหรับอาวุธ Simply Swords:
 * - Iaido Step (Katana/Rapier: พุ่งทะลวงตลบหลัง)
 * - Soul Harvest (Scythe: ดูดวิญญาณฟื้นเลือด + บัฟดาเมจ)
 * - Flurry Dance (Twinblades/Sai: สะสมสปีดโจมตี)
 * - Colossal Tremor (Claymore: ทุบพื้นสร้างคลื่นช็อกสตัน)
 * - Piercing Thrust (Spear: เจาะเกราะทะลวงระยะไกล)
 */
public class PlusSimplySwordsHandler {

    // เก็บโบนัสดาเมจของ Soul Harvest จากการสังหารครั้งก่อน
    public static final Map<UUID, Long> SOUL_HARVEST_BUFF = new ConcurrentHashMap<>();

    // เก็บสแตกความเร็วการโจมตีต่อเนื่องของ Flurry Dance
    public static final Map<UUID, Integer> FLURRY_STACKS = new ConcurrentHashMap<>();
    public static final Map<UUID, Long> FLURRY_EXPIRE = new ConcurrentHashMap<>();

    public static void onPlayerAttack(AttackEntityEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;
        if (!(event.getTarget() instanceof LivingEntity target)) return;

        ItemStack weapon = player.getMainHandItem();

        // 1. Iaido Step: วิ่ง Sprint + ย่อง (Shift) ➔ พุ่งพริบตาไปด้านหลังเป้าหมายทันที
        if (OmniPlusConfig.INSTANCE.enableIaidoStep.get()) {
            int iaidoLvl = EnchantmentHelper.getItemEnchantmentLevel(ModPlusEnchantments.IAIDO_STEP.get(), weapon);
            if (iaidoLvl > 0 && player.isSprinting() && player.isCrouching()) {
                Vec3 targetLook = target.getViewVector(1.0F).normalize();
                // จุดเป้าหมาย: ด้านหลังเป้าหมาย 1.8 บล็อก
                Vec3 teleportPos = target.position().subtract(targetLook.scale(1.8));

                if (player.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1.0, player.getZ(), 20, 0.3, 0.5, 0.3, 0.1);
                    player.teleportTo(teleportPos.x, target.getY(), teleportPos.z);
                    player.setYRot(target.getYRot()); // หันหน้าไปทางเดียวกับเป้าหมายเพื่อแทงหลัง
                    sl.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 1.5f);
                    ModPlusNetwork.sendToTracking(target, new CombatIndicatorPacket(target.getX(), target.getY() + target.getEyeHeight() + 0.35, target.getZ(), "§d§l⚡ IAIDO FLANK!", 0xFFFF55FF, 1.1f));
                }
            }
        }
    }

    public static void onLivingDamage(LivingDamageEvent event) {
        if (!(event.getSource().getEntity() instanceof Player player)) return;
        LivingEntity target = event.getEntity();
        ItemStack weapon = player.getMainHandItem();

        // 2. Soul Harvest Buff: หากเคยเก็บวิญญาณมา ดาเมจครั้งนี้จะแรงขึ้น 35%
        Long soulBuff = SOUL_HARVEST_BUFF.remove(player.getUUID());
        if (soulBuff != null && (System.currentTimeMillis() - soulBuff) < 12_000L) {
            event.setAmount(event.getAmount() * 1.35f);
            ModPlusNetwork.sendToTracking(target, new CombatIndicatorPacket(target.getX(), target.getY() + target.getEyeHeight() + 0.35, target.getZ(), "§5§l💀 SOUL STRIKE! +35%", 0xFFAA00AA, 1.15f));
            if (player.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.SCULK_SOUL, target.getX(), target.getY() + 1.0, target.getZ(), 10, 0.3, 0.3, 0.3, 0.05);
            }
        }

        // 3. Flurry Dance: การฟันติดต่อกันจะสะสมความเร็ว
        if (OmniPlusConfig.INSTANCE.enableFlurryDance.get()) {
            int flurryLvl = EnchantmentHelper.getItemEnchantmentLevel(ModPlusEnchantments.FLURRY_DANCE.get(), weapon);
            if (flurryLvl > 0) {
                long now = System.currentTimeMillis();
                Long exp = FLURRY_EXPIRE.get(player.getUUID());
                int stacks = (exp != null && now < exp) ? FLURRY_STACKS.getOrDefault(player.getUUID(), 0) + 1 : 1;
                stacks = Math.min(5, stacks);
                FLURRY_STACKS.put(player.getUUID(), stacks);
                FLURRY_EXPIRE.put(player.getUUID(), now + 3000L); // รีเซ็ตใน 3 วินาที

                // มอบบัฟ Haste เล็กน้อยตามสแตก
                player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 60, stacks - 1, false, false, false));
                if (stacks >= 3) {
                    ModPlusNetwork.sendToTracking(player, new CombatIndicatorPacket(player.getX(), player.getY() + player.getEyeHeight() + 0.35, player.getZ(), "§b§l⚔️ FLURRY ×" + stacks, 0xFF55FFFF, 0.9f));
                }
            }
        }

        // 4. Colossal Tremor: กระโดดฟันหรือฟันลงพื้น ปล่อยคลื่นช็อกสตัน 4 บล็อก
        if (OmniPlusConfig.INSTANCE.enableColossalTremor.get()) {
            int tremorLvl = EnchantmentHelper.getItemEnchantmentLevel(ModPlusEnchantments.COLOSSAL_TREMOR.get(), weapon);
            if (tremorLvl > 0 && player.fallDistance > 0.0F) {
                if (player.level() instanceof ServerLevel sl) {
                    AABB shockBox = target.getBoundingBox().inflate(3.5);
                    List<Mob> nearby = sl.getEntitiesOfClass(Mob.class, shockBox, m -> m != target && m.isAlive() && !m.isAlliedTo(player));
                    for (Mob m : nearby) {
                        m.hurt(player.damageSources().playerAttack(player), 4.0f + (tremorLvl * 1.5f));
                        m.setDeltaMovement(0, 0.45, 0); // ยกตัวลอย
                        m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30 + (tremorLvl * 10), 3)); // สตัน
                    }
                    sl.sendParticles(ParticleTypes.EXPLOSION, target.getX(), target.getY(), target.getZ(), 3, 0.5, 0.1, 0.5, 0.05);
                    sl.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.8f, 0.6f);
                    ModPlusNetwork.sendToTracking(target, new CombatIndicatorPacket(target.getX(), target.getY() + target.getEyeHeight() + 0.4, target.getZ(), "§4§l💥 COLOSSAL TREMOR!", 0xFFFF4400, 1.25f));
                }
            }
        }

        // 5. Piercing Thrust: เจาะเกราะ 30%
        if (OmniPlusConfig.INSTANCE.enablePiercingThrust.get()) {
            int pierceLvl = EnchantmentHelper.getItemEnchantmentLevel(ModPlusEnchantments.PIERCING_THRUST.get(), weapon);
            if (pierceLvl > 0) {
                float extraPierce = event.getAmount() * (0.15f + (pierceLvl * 0.05f));
                event.setAmount(event.getAmount() + extraPierce);
            }
        }
    }

    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof Player player) {
            ItemStack weapon = player.getMainHandItem();
            int harvestLvl = EnchantmentHelper.getItemEnchantmentLevel(ModPlusEnchantments.SOUL_HARVEST.get(), weapon);
            if (harvestLvl > 0) {
                player.heal(2.0f + (harvestLvl * 1.0f)); // ฟื้นฟู 1-2 หัวใจ
                SOUL_HARVEST_BUFF.put(player.getUUID(), System.currentTimeMillis());
                if (player.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.SOUL, player.getX(), player.getY() + 1.0, player.getZ(), 10, 0.3, 0.3, 0.3, 0.05);
                    sl.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 1.0f, 1.2f);
                }
            }
        }
    }
}
