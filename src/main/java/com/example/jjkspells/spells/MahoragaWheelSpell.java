package com.example.jjkspells.spells;

import com.example.jjkspells.util.*;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Колесо адаптации: каст включает, повторный каст выключает. Логика адаптации — в JJKEvents. */
public class MahoragaWheelSpell extends JJKSpell {
    public MahoragaWheelSpell() {
        super("mahoraga_wheel", SchoolRegistry.ENDER_RESOURCE, SpellRarity.LEGENDARY, 5, 10,
                CastType.INSTANT, 0, 30, 5, 1, 1);
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource src, MagicData md) {
        if (level instanceof ServerLevel) {
            caster.getPersistentData().remove("jjk_adapt");
            if (caster.hasEffect(com.example.jjkspells.registry.JJKEffects.WHEEL)) {
                caster.removeEffect(com.example.jjkspells.registry.JJKEffects.WHEEL);
                JJK.msg(caster, Component.translatable("message.jjkspells.wheel_off"));
            } else {
                caster.addEffect(new MobEffectInstance(com.example.jjkspells.registry.JJKEffects.WHEEL,
                        20 * (30 + 10 * spellLevel), 0, false, true, true));
                JJK.msg(caster, Component.translatable("message.jjkspells.wheel_on"));
            }
        }
        super.onCast(level, spellLevel, caster, src, md);
    }
}
