package com.omnicore.plus.rpg;

import com.omnicore.plus.config.OmniPlusConfig;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class PlusRpgEffectManager {
    public static final PlusRpgEffectManager INSTANCE = new PlusRpgEffectManager();

    private boolean isEnabled() {
        try {
            if (OmniPlusConfig.INSTANCE != null && OmniPlusConfig.INSTANCE.rpgEffectsEnabled != null) {
                return OmniPlusConfig.INSTANCE.rpgEffectsEnabled.get();
            }
        } catch (Throwable ignored) {}
        return true;
    }

    @SubscribeEvent
    public void onLivingVisibility(LivingEvent.LivingVisibilityEvent event) {
        if (!isEnabled()) return;
        PlusStealthHandler.onLivingVisibility(event);
    }

    @SubscribeEvent
    public void onLivingChangeTarget(LivingChangeTargetEvent event) {
        if (!isEnabled()) return;
        PlusStealthHandler.onLivingChangeTarget(event);
    }

    @SubscribeEvent
    public void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (!isEnabled()) return;
        PlusStealthHandler.onLivingTick(event);
    }

    @SubscribeEvent
    public void onCriticalHit(CriticalHitEvent event) {
        if (!isEnabled()) return;
        PlusStealthHandler.onCriticalHit(event);
    }

    @SubscribeEvent
    public void onAttackEntity(AttackEntityEvent event) {
        if (!isEnabled()) return;
        PlusStealthHandler.onPlayerPreAttack(event);
        PlusMultislashHandler.onPlayerAttack(event);
        PlusSimplySwordsHandler.onPlayerAttack(event);
    }

    @SubscribeEvent
    public void onLivingDamage(LivingDamageEvent event) {
        if (!isEnabled()) return;
        PlusStealthHandler.onPlayerAttack(event);
        PlusStealthHandler.onPlayerHurt(event);
        PlusCombatStanceHandler.onPlayerAttack(event);
        PlusCombatStanceHandler.onPlayerHurt(event);
        PlusSimplySwordsHandler.onLivingDamage(event);
    }

    @SubscribeEvent
    public void onLivingHeal(LivingHealEvent event) {
        if (!isEnabled()) return;
        PlusCombatStanceHandler.onLivingHeal(event);
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (!isEnabled()) return;
        PlusSimplySwordsHandler.onLivingDeath(event);
    }
}
