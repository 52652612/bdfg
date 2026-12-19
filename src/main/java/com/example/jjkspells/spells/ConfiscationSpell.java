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

/** Конфискация: отбирает оружие (или ману) и блокирует касты цели. */
public class ConfiscationSpell extends JJKSpell {
    public ConfiscationSpell() {
        super("confiscation", SchoolRegistry.HOLY_RESOURCE, SpellRarity.RARE, 5, 25,
                CastType.INSTANT, 0, 35, 5, 1, 1);
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource src, MagicData md) {
        if (level instanceof ServerLevel sl) {
            LivingEntity t = JJK.entityInSight(caster, 20);
            if (t != null) {
                JJK.confiscate(t, 400 + spellLevel * 100);
                JJK.particles(sl, ParticleTypes.ENCHANT, t.position().add(0, 1, 0), 30, 0.5);
            } else {
                JJK.msg(caster, Component.translatable("message.jjkspells.no_target"));
            }
        }
        super.onCast(level, spellLevel, caster, src, md);
    }
}
