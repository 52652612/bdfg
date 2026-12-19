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

/** Судейский молоток: удар по площади с отбрасыванием + усиление ближнего боя. */
public class JudgemanGavelSpell extends JJKSpell {
    public JudgemanGavelSpell() {
        super("judgeman_gavel", SchoolRegistry.HOLY_RESOURCE, SpellRarity.UNCOMMON, 10, 8,
                CastType.INSTANT, 0, 15, 3, 8, 1);
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource src, MagicData md) {
        if (level instanceof ServerLevel sl) {
            for (LivingEntity t : JJK.near(sl, caster.position(), 4 + spellLevel * 0.3, caster)) {
                JJK.hurt(this, caster, t, getSpellPower(spellLevel, caster));
                Vec3 push = t.position().subtract(caster.position()).normalize().scale(1.2);
                t.push(push.x, 0.6, push.z);
                t.hurtMarked = true;
            }
            JJK.particles(sl, ParticleTypes.EXPLOSION, caster.position().add(0, 0.3, 0), 3, 1.5);
            caster.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 300, 1));
        }
        super.onCast(level, spellLevel, caster, src, md);
    }
}
