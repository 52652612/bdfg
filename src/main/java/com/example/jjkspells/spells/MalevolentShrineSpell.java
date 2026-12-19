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

/** Расширение территории: Злобная обитель — 15 секунд непрерывных разрезов без барьера. */
public class MalevolentShrineSpell extends JJKSpell {
    public MalevolentShrineSpell() {
        super("malevolent_shrine", SchoolRegistry.EVOCATION_RESOURCE, SpellRarity.LEGENDARY, 5, 180,
                CastType.LONG, 80, 150, 25, 8, 1);
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource src, MagicData md) {
        if (level instanceof ServerLevel sl) {
            Vec3 center = caster.position();
            double radius = 12 + spellLevel * 2;
            float dmg = getSpellPower(spellLevel, caster) * 0.5f;
            float maxH = DismantleSpell.Config_hardness();
            JJK.say(caster, Component.translatable("message.jjkspells.shrine"));
            Tasks.repeat(4, 75, i -> { // 75 * 4 тика = 15 секунд
                for (LivingEntity t : JJK.near(sl, center, radius, caster)) JJK.hurt(this, caster, t, dmg);
                for (int k = 0; k < 10; k++) {
                    Vec3 p = center.add((sl.random.nextDouble() - 0.5) * radius * 2,
                            sl.random.nextDouble() * 6, (sl.random.nextDouble() - 0.5) * radius * 2);
                    JJK.particles(sl, ParticleTypes.SWEEP_ATTACK, p, 1, 0.3);
                }
                for (int k = 0; k < 6; k++) {
                    Vec3 p = center.add((sl.random.nextDouble() - 0.5) * radius * 2,
                            sl.random.nextDouble() * 6 - 1, (sl.random.nextDouble() - 0.5) * radius * 2);
                    JJK.breakBlock(sl, BlockPos.containing(p), caster, maxH);
                }
            });
        }
        super.onCast(level, spellLevel, caster, src, md);
    }
}
