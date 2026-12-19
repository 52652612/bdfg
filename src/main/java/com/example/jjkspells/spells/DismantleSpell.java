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

/** Рассечение (Kai): невидимый летящий разрез. */
public class DismantleSpell extends JJKSpell {
    public DismantleSpell() {
        super("dismantle", SchoolRegistry.EVOCATION_RESOURCE, SpellRarity.UNCOMMON, 10, 3,
                CastType.INSTANT, 0, 10, 2, 6, 1);
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource src, MagicData md) {
        if (level instanceof ServerLevel sl) {
            Vec3 start = caster.getEyePosition(), dir = caster.getLookAngle();
            int range = 16 + spellLevel * 2;
            float dmg = getSpellPower(spellLevel, caster);
            float maxH = Config_hardness();
            Set<LivingEntity> hit = new HashSet<>();
            for (int i = 1; i <= range; i++) {
                Vec3 p = start.add(dir.scale(i));
                JJK.particles(sl, ParticleTypes.SWEEP_ATTACK, p, 1, 0.1);
                for (LivingEntity t : JJK.near(sl, p, 1.2, caster)) if (hit.add(t)) JJK.hurt(this, caster, t, dmg);
                JJK.breakBlock(sl, BlockPos.containing(p), caster, maxH);
            }
        }
        super.onCast(level, spellLevel, caster, src, md);
    }

    static float Config_hardness() { return com.example.jjkspells.Config.DISMANTLE_MAX_HARDNESS.get().floatValue(); }
}
