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

/** Мощь Махорага: колоссальная сила и сверхбыстрая регенерация. */
public class MahoragaMightSpell extends JJKSpell {
    public MahoragaMightSpell() {
        super("mahoraga_might", SchoolRegistry.BLOOD_RESOURCE, SpellRarity.EPIC, 5, 40,
                CastType.INSTANT, 0, 50, 10, 1, 1);
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource src, MagicData md) {
        if (level instanceof ServerLevel) {
            int ticks = 20 * (15 + 5 * spellLevel);
            caster.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, ticks, 2));
            caster.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, ticks, 1));
            caster.addEffect(new MobEffectInstance(MobEffects.REGENERATION, ticks, 3));
            caster.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, ticks, 2));
        }
        super.onCast(level, spellLevel, caster, src, md);
    }
}
