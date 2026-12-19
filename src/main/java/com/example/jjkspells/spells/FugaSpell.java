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

/** Божественное пламя (Фуга): огненная стрела, взрыв в точке попадания. */
public class FugaSpell extends JJKSpell {
    public FugaSpell() {
        super("fuga", SchoolRegistry.FIRE_RESOURCE, SpellRarity.EPIC, 10, 25,
                CastType.LONG, 40, 50, 8, 14, 2);
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource src, MagicData md) {
        if (level instanceof ServerLevel sl) {
            Vec3 start = caster.getEyePosition();
            Vec3 hit = JJK.rayEnd(caster, 48);
            Vec3 step = hit.subtract(start);
            int n = (int) step.length();
            for (int i = 1; i < n; i++) JJK.particles(sl, ParticleTypes.FLAME, start.add(step.scale(i / (double) n)), 4, 0.1);

            float radius = 3f + spellLevel * 0.4f;
            sl.explode(caster, hit.x, hit.y, hit.z, radius, true, Level.ExplosionInteraction.MOB);
            float dmg = getSpellPower(spellLevel, caster);
            for (LivingEntity t : JJK.near(sl, hit, radius, caster)) {
                JJK.hurt(this, caster, t, dmg);
                t.setRemainingFireTicks(160);
            }
        }
        super.onCast(level, spellLevel, caster, src, md);
    }
}
