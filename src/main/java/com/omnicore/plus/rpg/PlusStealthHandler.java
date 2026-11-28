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
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 🥷 Shadow Veil & Stealth Engine for OmniCore+
 * - Fall Damage & Environmental Damage Filter: ตกจากที่สูงไม่ทำให้หลุด Stealth
 * - Target-Bound Floating Combat Text: ส่งข้อความลอยขึ้นเหนือหัว Mob ที่ถูกฟัน
 * - AI Visibility = 0 & Instant Pack Retaliation
 */
public class PlusStealthHandler {

    public static final Map<UUID, Long> EXPOSED_UNTIL = new ConcurrentHashMap<>();
    public static final Map<UUID, Long> COMBAT_UNTIL = new ConcurrentHashMap<>();
    public static final Map<UUID, Long> WAS_STEALTHED = new ConcurrentHashMap<>();
    public static final Map<UUID, Long> CRITICAL_ATTACK = new ConcurrentHashMap<>();
    public static final Map<UUID, Long> LAST_STEALTH_NOTIFY = new ConcurrentHashMap<>();

    public static boolean isInCombat(Player player) {
        Long until = COMBAT_UNTIL.get(player.getUUID());
        return until != null && System.currentTimeMillis() < until;
    }

    public static void setInCombat(Player player, long durationMs) {
        COMBAT_UNTIL.put(player.getUUID(), System.currentTimeMillis() + durationMs);
    }

    public static boolean isStealthed(Player player) {
        return player.hasEffect(MobEffects.INVISIBILITY) && player.isCrouching() && !isInCombat(player);
    }

    public static void onLivingVisibility(LivingEvent.LivingVisibilityEvent event) {
        if (event.getEntity() instanceof Player player && isStealthed(player)) {
            event.modifyVisibility(0.0);
        }
    }

    public static void onLivingChangeTarget(LivingChangeTargetEvent event) {
        if (event.getNewTarget() instanceof Player player && isStealthed(player)) {
            event.setCanceled(true);
        }
    }

    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (event.getEntity() instanceof Mob mob && mob.getTarget() instanceof Player player) {
            if (isStealthed(player)) {
                mob.setTarget(null);
                mob.getNavigation().stop();
            }
        } else if (event.getEntity() instanceof Player player && !player.level().isClientSide()) {
            if (isStealthed(player)) {
                long now = System.currentTimeMillis();
                Long lastNotify = LAST_STEALTH_NOTIFY.get(player.getUUID());
                if (lastNotify == null || (now - lastNotify) > 10000L) {
                    LAST_STEALTH_NOTIFY.put(player.getUUID(), now);
                    if (OmniPlusConfig.INSTANCE.showPlayerBuffIndicators.get()) {
                        player.displayClientMessage(Component.literal("§8§l🥷 SHADOW VEIL §7(Hidden & Undetectable)"), true);
                    }
                }
            }
        }
    }

    public static void onCriticalHit(CriticalHitEvent event) {
        if (event.isVanillaCritical() || event.getResult() == net.minecraftforge.eventbus.api.Event.Result.ALLOW) {
            CRITICAL_ATTACK.put(event.getEntity().getUUID(), System.currentTimeMillis() + 600L);
        }
    }

    public static void onPlayerPreAttack(AttackEntityEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;

        if (isStealthed(player)) {
            WAS_STEALTHED.put(player.getUUID(), System.currentTimeMillis() + 800L);
            player.removeEffect(MobEffects.INVISIBILITY);
        }
        setInCombat(player, 4000L);
    }

    public static void onPlayerAttack(LivingDamageEvent event) {
        if (!(event.getSource().getEntity() instanceof Player player)) return;
        LivingEntity target = event.getEntity();

        long now = System.currentTimeMillis();
        Long stealthTime = WAS_STEALTHED.remove(player.getUUID());
        boolean wasStealthed = (stealthTime != null && (now - stealthTime) < 800L) || isStealthed(player);

        Long critTime = CRITICAL_ATTACK.remove(player.getUUID());
        boolean isCritical = critTime != null && (now - critTime) < 600L;
        if (!isCritical) {
            isCritical = player.fallDistance > 0.0F && !player.onGround() && !player.isInWater() && !player.isPassenger();
        }

        boolean isBackAttack = checkBackAttack(player, target);

        ItemStack weapon = player.getMainHandItem();
        int shadowEdgeLvl = EnchantmentHelper.getItemEnchantmentLevel(ModPlusEnchantments.SHADOW_EDGE.get(), weapon);

        double mobHeadY = target.getY() + target.getEyeHeight() + 0.35;

        if (wasStealthed) {
            player.removeEffect(MobEffects.INVISIBILITY);
            setInCombat(player, 4000L);

            int durationSec = Math.max(2, 5 - shadowEdgeLvl);
            EXPOSED_UNTIL.put(player.getUUID(), now + (durationSec * 1000L));

            if (isBackAttack) {
                float backstabMult = 2.5f + (shadowEdgeLvl * 0.25f);
                event.setAmount(event.getAmount() * backstabMult);

                float displayMult = isCritical ? (backstabMult * 1.5f) : backstabMult;
                String tag = isCritical ? "💥 CRITICAL BACK ATTACK!" : "🗡️ SHADOW BACKSTAB!";
                String text = String.format("§c§l%s §e×%.2f", tag, displayMult);

                // ส่งข้อความลอย 3D Billboard ขึ้นเหนือหัว Mob ตัวที่ถูกแทงหลัง
                ModPlusNetwork.sendToTracking(target, new CombatIndicatorPacket(target.getX(), mobHeadY, target.getZ(), text, 0xFFFF3333, 1.2f));

                if (target.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.DAMAGE_INDICATOR, target.getX(), mobHeadY, target.getZ(), 14, 0.3, 0.3, 0.3, 0.1);
                    sl.sendParticles(ParticleTypes.CRIT, target.getX(), mobHeadY, target.getZ(), 12, 0.3, 0.3, 0.3, 0.2);
                    sl.sendParticles(ParticleTypes.SMOKE, target.getX(), mobHeadY, target.getZ(), 12, 0.3, 0.3, 0.3, 0.05);
                    sl.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.3f, 0.7f);
                    sl.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_HIT_PLAYER, SoundSource.PLAYERS, 1.0f, 1.2f);
                }
            } else {
                float ambushMult = 1.25f;
                event.setAmount(event.getAmount() * ambushMult);

                ModPlusNetwork.sendToTracking(target, new CombatIndicatorPacket(target.getX(), mobHeadY, target.getZ(), "§e§l⚔️ AMBUSH HIT!", 0xFFFFAA00, 1.0f));

                if (target.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.SMOKE, target.getX(), mobHeadY, target.getZ(), 8, 0.3, 0.3, 0.3, 0.05);
                    sl.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.PLAYERS, 1.0f, 0.9f);
                }
            }

            alertMobs(player, target);

        } else if (isBackAttack) {
            float flankMult = 1.25f + (shadowEdgeLvl * 0.15f);
            event.setAmount(event.getAmount() * flankMult);

            float displayMult = isCritical ? (flankMult * 1.5f) : flankMult;
            String tag = isCritical ? "💥 CRITICAL BACK ATTACK!" : "🗡️ BACK ATTACK!";
            String text = String.format("§6§l%s §e×%.2f", tag, displayMult);

            ModPlusNetwork.sendToTracking(target, new CombatIndicatorPacket(target.getX(), mobHeadY, target.getZ(), text, 0xFFFFAA00, 1.1f));

            if (target.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.DAMAGE_INDICATOR, target.getX(), mobHeadY, target.getZ(), 8, 0.25, 0.25, 0.25, 0.1);
                sl.sendParticles(ParticleTypes.CRIT, target.getX(), mobHeadY, target.getZ(), 6, 0.2, 0.2, 0.2, 0.1);
                sl.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.1f, 1.0f);
            }
        } else if (isCritical) {
            ModPlusNetwork.sendToTracking(target, new CombatIndicatorPacket(target.getX(), mobHeadY, target.getZ(), "§6§l⚡ CRITICAL HIT! §e×1.5", 0xFFFFDD00, 1.0f));
            if (target.level() instanceof ServerLevel sl) {
                sl.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.1f, 1.2f);
            }
        }
    }

    public static void onPlayerHurt(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        DamageSource src = event.getSource();

        // ดาเมจจากสิ่งแวดล้อม: ตกจากที่สูง, จมน้ำ, หิว, หิมะกัด -> ไม่ทำให้หลุด Stealth
        boolean isCombatDamage = src.getEntity() instanceof LivingEntity || src.is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE);
        boolean isEnvironmental = src.is(net.minecraft.tags.DamageTypeTags.IS_FALL)
                || src.is(net.minecraft.tags.DamageTypeTags.IS_DROWNING)
                || src.is(net.minecraft.tags.DamageTypeTags.IS_FREEZING)
                || src.is(DamageTypes.STARVE)
                || src.is(DamageTypes.SWEET_BERRY_BUSH)
                || src.is(DamageTypes.CACTUS);

        if (!isCombatDamage && isEnvironmental) {
            return; // ป้องกันการหลุด Stealth จาก Fall Damage
        }

        setInCombat(player, 4000L);

        Long exposedUntil = EXPOSED_UNTIL.get(player.getUUID());
        if (exposedUntil != null) {
            if (System.currentTimeMillis() < exposedUntil) {
                event.setAmount(event.getAmount() * 1.15f);
                ModPlusNetwork.sendToTracking(player, new CombatIndicatorPacket(player.getX(), player.getY() + player.getEyeHeight() + 0.35, player.getZ(), "§c§l⚠️ EXPOSED! +15%", 0xFFFF4444, 1.0f));
                if (player.level() instanceof ServerLevel sl) {
                    sl.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SHIELD_BREAK, SoundSource.PLAYERS, 0.8f, 1.5f);
                }
            } else {
                EXPOSED_UNTIL.remove(player.getUUID());
            }
        }

        if (player.hasEffect(MobEffects.INVISIBILITY)) {
            player.removeEffect(MobEffects.INVISIBILITY);
            EXPOSED_UNTIL.put(player.getUUID(), System.currentTimeMillis() + 4000L);
            ModPlusNetwork.sendToTracking(player, new CombatIndicatorPacket(player.getX(), player.getY() + player.getEyeHeight() + 0.35, player.getZ(), "§c§l⚠️ STEALTH BROKEN!", 0xFFFF0000, 1.0f));
        }
    }

    private static boolean checkBackAttack(Player player, LivingEntity target) {
        Vec3 playerLook = player.getViewVector(1.0F);
        Vec3 targetLook = target.getViewVector(1.0F);

        double pX = playerLook.x;
        double pZ = playerLook.z;
        double pLen = Math.sqrt(pX * pX + pZ * pZ);
        if (pLen > 0.001) {
            pX /= pLen;
            pZ /= pLen;
        }

        double tX = targetLook.x;
        double tZ = targetLook.z;
        double tLen = Math.sqrt(tX * tX + tZ * tZ);
        if (tLen > 0.001) {
            tX /= tLen;
            tZ /= tLen;
        }

        double toPlayerX = player.getX() - target.getX();
        double toPlayerZ = player.getZ() - target.getZ();
        double toLen = Math.sqrt(toPlayerX * toPlayerX + toPlayerZ * toPlayerZ);
        if (toLen > 0.001) {
            toPlayerX /= toLen;
            toPlayerZ /= toLen;
        }

        double posDot = (toPlayerX * tX) + (toPlayerZ * tZ);
        double lookDot = (pX * tX) + (pZ * tZ);

        return posDot < 0.15 && lookDot > 0.35;
    }

    private static void alertMobs(Player player, LivingEntity target) {
        if (target instanceof Mob mob) {
            mob.setTarget(player);
            mob.getNavigation().moveTo(player, 1.25);
        }

        if (target.level() instanceof ServerLevel sl) {
            List<Mob> nearby = sl.getEntitiesOfClass(Mob.class, target.getBoundingBox().inflate(12.0));
            for (Mob ally : nearby) {
                if (ally != target && ally.isAlive() && ally.getTarget() == null) {
                    ally.setTarget(player);
                    ally.getNavigation().moveTo(player, 1.15);
                }
            }
        }
    }
}
