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

/** Смертный приговор: суд над всеми в радиусе. Насилие блокируется, затем вердикт. */
public class JudgmentDomainSpell extends JJKSpell {
    public JudgmentDomainSpell() {
        super("judgment_domain", SchoolRegistry.HOLY_RESOURCE, SpellRarity.LEGENDARY, 5, 120,
                CastType.LONG, 60, 120, 20, 6, 1);
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource src, MagicData md) {
        if (level instanceof ServerLevel sl) {
            double radius = 8 + spellLevel * 2;
            List<LivingEntity> targets = JJK.near(sl, caster.position(), radius, caster);
            if (!targets.isEmpty()) {
                JJK.say(caster, Component.translatable("message.jjkspells.trial_start"));
                for (LivingEntity t : targets) {
                    // «насилие запрещено»: нулевой урон в ближнем бою + обездвиженность
                    t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 255));
                    t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 2));
                    JJK.particles(sl, ParticleTypes.ENCHANT, t.position().add(0, 1, 0), 40, 0.5);
                }
                Tasks.later(100, () -> verdict(sl, caster, targets, spellLevel));
            }
        }
        super.onCast(level, spellLevel, caster, src, md);
    }

    private void verdict(ServerLevel sl, LivingEntity caster, List<LivingEntity> targets, int spellLevel) {
        for (LivingEntity t : targets) {
            if (!t.isAlive()) continue;
            int guilt = 0;
            if (t instanceof Enemy) guilt++;
            if (t instanceof Player) guilt++;
            if (t.getMaxHealth() >= 40) guilt++;

            if (guilt == 0) {
                t.removeEffect(MobEffects.WEAKNESS);
                t.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
                JJK.say(caster, Component.translatable("message.jjkspells.verdict_innocent", t.getDisplayName()));
                continue;
            }
            JJK.confiscate(t, 600 + spellLevel * 100);
            if (guilt >= 2) {
                t.getPersistentData().putBoolean(JJK.CONDEMNED, true);
                t.addEffect(new MobEffectInstance(MobEffects.GLOWING, 600, 0));
                JJK.say(caster, Component.translatable("message.jjkspells.verdict_death", t.getDisplayName()));
            } else {
                JJK.say(caster, Component.translatable("message.jjkspells.verdict_guilty", t.getDisplayName()));
            }
        }
    }
}
