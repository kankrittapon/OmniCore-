package com.omnicore.plus.rpg;

import com.omnicore.plus.enchantment.ModPlusEnchantments;
import com.omnicore.plus.network.CombatIndicatorPacket;
import com.omnicore.plus.network.ModPlusNetwork;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.AttackEntityEvent;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PlusMultislashHandler {

    public static void onPlayerAttack(AttackEntityEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;

        ItemStack weapon = player.getMainHandItem();
        int level = EnchantmentHelper.getItemEnchantmentLevel(ModPlusEnchantments.MULTISLASH.get(), weapon);
        if (level <= 0) return;

        executeMultislash(player, weapon, level, event.getTarget());
    }

    public static void executeMultislash(Player player, ItemStack weapon, int level, net.minecraft.world.entity.Entity primaryTarget) {
        if (!(player.level() instanceof ServerLevel serverLevel)) return;

        double baseDmg = player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        double damageRatio = switch (level) {
            case 1 -> 0.40;
            case 2 -> 0.60;
            default -> 0.80;
        };
        double waveDamage = Math.max(2.0, baseDmg * damageRatio);

        double[] fanAngles = switch (level) {
            case 1 -> new double[]{-20.0, 20.0};
            case 2 -> new double[]{-30.0, 0.0, 30.0};
            default -> new double[]{-40.0, -20.0, 0.0, 20.0, 40.0};
        };

        Vec3 lookVec = player.getLookAngle().normalize();
        Vec3 eyePos = player.getEyePosition();
        double reach = 5.0 + (level * 1.0);

        serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.2f, 0.85f + (level * 0.15f));

        Set<Integer> hitEntityIds = new HashSet<>();
        if (primaryTarget != null) {
            hitEntityIds.add(primaryTarget.getId());
        }

        for (double angle : fanAngles) {
            Vec3 spreadDir = rotateAroundY(lookVec, angle);

            for (double d = 1.2; d <= reach; d += 0.8) {
                Vec3 particlePos = eyePos.add(spreadDir.scale(d));
                serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK,
                        particlePos.x, particlePos.y, particlePos.z,
                        1, 0.05, 0.05, 0.05, 0.0);
            }

            Vec3 endPos = eyePos.add(spreadDir.scale(reach));
            AABB slashBox = new AABB(eyePos, endPos).inflate(1.2, 0.8, 1.2);
            List<LivingEntity> targets = serverLevel.getEntitiesOfClass(LivingEntity.class, slashBox, e ->
                    e != player && !(e instanceof ArmorStand) && e.isAlive() && !hitEntityIds.contains(e.getId())
            );

            for (LivingEntity target : targets) {
                hitEntityIds.add(target.getId());
                target.hurt(player.damageSources().playerAttack(player), (float) waveDamage);
                target.knockback(0.35 + (level * 0.1), -spreadDir.x, -spreadDir.z);

                // ส่งข้อความลอยขึ้นเหนือหัว Mob
                ModPlusNetwork.sendToTracking(target, new CombatIndicatorPacket(target.getX(), target.getY() + target.getEyeHeight() + 0.35, target.getZ(), "§b§l⚔️ SLASH!", 0xFF55FFFF, 0.9f));
            }
        }

        if (player instanceof ServerPlayer serverPlayer && !player.isCreative()) {
            weapon.hurtAndBreak(1, serverPlayer, p -> p.broadcastBreakEvent(EquipmentSlot.MAINHAND));
        }
    }

    private static Vec3 rotateAroundY(Vec3 vec, double angleDegrees) {
        double rad = Math.toRadians(angleDegrees);
        double cos = Math.cos(rad);
        double sin = Math.sin(rad);
        return new Vec3(vec.x * cos + vec.z * sin, vec.y, -vec.x * sin + vec.z * cos);
    }
}
