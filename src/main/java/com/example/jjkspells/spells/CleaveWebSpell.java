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

/** Расщепление (Hachi) — обычный каст; Паутина — каст на Shift. */
public class CleaveWebSpell extends JJKSpell {
    public CleaveWebSpell() {
        super("cleave_web", SchoolRegistry.EVOCATION_RESOURCE, SpellRarity.RARE, 10, 6,
                CastType.INSTANT, 0, 20, 3, 6, 1);
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource src, MagicData md) {
        if (level instanceof ServerLevel sl) {
            float power = getSpellPower(spellLevel, caster);
            if (caster.isCrouching()) {
                // Паутина: сеть трещин по земле вокруг
                double r = 4 + spellLevel * 0.5;
                for (LivingEntity t : JJK.near(sl, caster.position(), r, caster)) JJK.hurt(this, caster, t, power * 0.9f);
                JJK.particles(sl, ParticleTypes.CRIT, caster.position().add(0, 0.2, 0), 120, r * 0.5);
                float maxH = DismantleSpell.Config_hardness();
                BlockPos c = caster.blockPosition();
                for (int k = 0; k < 14; k++) {
                    double a = sl.random.nextDouble() * Math.PI * 2, d = sl.random.nextDouble() * r;
                    JJK.breakBlock(sl, c.offset((int) (Math.cos(a) * d), -1, (int) (Math.sin(a) * d)), caster, maxH);
                }
            } else {
                // Расщепление: урон растёт вместе с прочностью цели
                LivingEntity t = JJK.entityInSight(caster, 4.5);
                if (t != null) {
                    JJK.hurt(this, caster, t, power + t.getMaxHealth() * 0.3f);
                    JJK.particles(sl, ParticleTypes.SWEEP_ATTACK, t.position().add(0, 1, 0), 4, 0.3);
                } else {
                    JJK.msg(caster, Component.translatable("message.jjkspells.no_target"));
                }
            }
        }
        super.onCast(level, spellLevel, caster, src, md);
    }
}
