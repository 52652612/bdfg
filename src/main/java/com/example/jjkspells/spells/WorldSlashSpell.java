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

/** Разрез, рассекающий мир: гигантский разрез сквозь существ и блоки. */
public class WorldSlashSpell extends JJKSpell {
    public WorldSlashSpell() {
        super("world_slash", SchoolRegistry.EVOCATION_RESOURCE, SpellRarity.LEGENDARY, 5, 40,
                CastType.LONG, 60, 90, 15, 20, 3);
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource src, MagicData md) {
        if (level instanceof ServerLevel sl) {
            Vec3 start = caster.getEyePosition(), dir = caster.getLookAngle();
            int range = 40 + spellLevel * 4;
            float dmg = getSpellPower(spellLevel, caster) * 2.5f;
            float maxH = com.example.jjkspells.Config.WORLD_SLASH_MAX_HARDNESS.get().floatValue();
            Set<LivingEntity> hit = new HashSet<>();
            for (int i = 1; i <= range; i++) {
                Vec3 p = start.add(dir.scale(i));
                JJK.particles(sl, ParticleTypes.END_ROD, p, 3, 0.3);
                for (LivingEntity t : JJK.near(sl, p, 2.0, caster)) if (hit.add(t)) JJK.hurt(this, caster, t, dmg);
                BlockPos c = BlockPos.containing(p);
                for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) for (int dz = -1; dz <= 1; dz++) {
                    JJK.breakBlock(sl, c.offset(dx, dy, dz), caster, maxH);
                }
            }
        }
        super.onCast(level, spellLevel, caster, src, md);
    }
}
