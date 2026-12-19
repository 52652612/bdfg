package com.example.jjkspells.registry;

import com.example.jjkspells.JJKSpells;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class JJKEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, JJKSpells.MODID);

    /** Маркер-эффект: пока он есть, Колесо Махорага адаптирует получаемый урон (логика в JJKEvents). */
    public static final DeferredHolder<MobEffect, MobEffect> WHEEL = EFFECTS.register("wheel_of_adaptation",
            () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xD4AF37) {});
}
