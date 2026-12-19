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

/** Меч Палача: осуждённая цель умирает мгновенно, остальные получают огромный урон. */
public class ExecutionerSwordSpell extends JJKSpell {
    public ExecutionerSwordSpell() {
        super("executioner_sword", SchoolRegistry.HOLY_RESOURCE, SpellRarity.LEGENDARY, 5, 60,
                CastType.INSTANT, 0, 80, 10, 14, 2);
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource src, MagicData md) {
        if (level instanceof ServerLevel sl) {
            LivingEntity t = JJK.entityInSight(caster, 5 + spellLevel * 0.5);
            if (t != null) {
                JJK.particles(sl, ParticleTypes.SOUL_FIRE_FLAME, t.position().add(0, 1, 0), 40, 0.4);
                if (t.getPersistentData().getBoolean(JJK.CONDEMNED)) {
                    t.kill(); // касание клинка убивает мгновенно
                } else {
                    JJK.hurt(this, caster, t, getSpellPower(spellLevel, caster) * 3f);
                }
            } else {
                JJK.msg(caster, Component.translatable("message.jjkspells.no_target"));
            }
        }
        super.onCast(level, spellLevel, caster, src, md);
    }
}
