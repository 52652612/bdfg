package com.example.jjkspells.util;

import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.damage.DamageSources;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import com.example.jjkspells.Config;

import java.util.List;

public final class JJK {
    public static final String CONFISCATED_UNTIL = "jjk_conf_until";
    public static final String CONFISCATED_ITEM = "jjk_conf_item";
    public static final String CONDEMNED = "jjk_condemned";

    /** Единственное место, где наносится урон заклинаниями. Если сигнатура DamageSources изменится — правьте здесь. */
    public static void hurt(AbstractSpell spell, LivingEntity caster, LivingEntity target, float amount) {
        DamageSources.applyDamage(target, amount, spell.getDamageSource(caster));
    }

    public static List<LivingEntity> near(Level level, Vec3 center, double radius, LivingEntity except) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(radius),
                e -> e != except && e.isAlive() && !e.isSpectator());
    }

    /** Живая цель на линии взгляда (не дальше range и не за стеной). */
    public static LivingEntity entityInSight(LivingEntity caster, double range) {
        Level level = caster.level();
        Vec3 start = caster.getEyePosition();
        Vec3 look = caster.getLookAngle();
        Vec3 end = start.add(look.scale(range));
        HitResult block = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
        double maxSq = block.getType() == HitResult.Type.MISS ? range * range : block.getLocation().distanceToSqr(start);
        AABB box = caster.getBoundingBox().expandTowards(look.scale(range)).inflate(1.0);
        EntityHitResult r = ProjectileUtil.getEntityHitResult(caster, start, end, box,
                e -> e instanceof LivingEntity && e.isAlive() && e.isPickable() && !e.isSpectator() && e != caster, maxSq);
        return r != null && r.getEntity() instanceof LivingEntity le ? le : null;
    }

    /** Точка, куда упирается взгляд (блок/существо) или конец луча. */
    public static Vec3 rayEnd(LivingEntity caster, double range) {
        Level level = caster.level();
        Vec3 start = caster.getEyePosition();
        Vec3 end = start.add(caster.getLookAngle().scale(range));
        HitResult block = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
        Vec3 point = block.getType() == HitResult.Type.MISS ? end : block.getLocation();
        LivingEntity target = entityInSight(caster, start.distanceTo(point));
        return target != null ? target.position().add(0, target.getBbHeight() * 0.5, 0) : point;
    }

    public static boolean breakBlock(ServerLevel level, BlockPos pos, LivingEntity caster, float maxHardness) {
        if (!Config.BLOCK_DAMAGE.get()) return false;
        BlockState st = level.getBlockState(pos);
        if (st.isAir()) return false;
        float h = st.getDestroySpeed(level, pos);
        if (h < 0 || h > maxHardness) return false;
        if (caster instanceof Player p && !level.mayInteract(p, pos)) return false;
        return level.destroyBlock(pos, true, caster);
    }

    public static void particles(ServerLevel level, ParticleOptions type, Vec3 pos, int count, double spread) {
        level.sendParticles(type, pos.x, pos.y, pos.z, count, spread, spread, spread, 0.0);
    }

    public static void msg(LivingEntity e, Component text) {
        if (e instanceof Player p) p.displayClientMessage(text, true);
    }

    public static void say(LivingEntity e, Component text) {
        if (e instanceof Player p) p.sendSystemMessage(text);
    }

    /** Конфискация: у игрока забирает предмет из руки (или ПЭ=ману, если рука пуста) и запрещает кастовать; мобов ослабляет. */
    public static void confiscate(LivingEntity target, int ticks) {
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, ticks, 1));
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 0));
        if (target instanceof ServerPlayer sp) {
            var data = sp.getPersistentData();
            data.putLong(CONFISCATED_UNTIL, sp.level().getGameTime() + ticks);
            ItemStack held = sp.getMainHandItem();
            if (!held.isEmpty() && !data.contains(CONFISCATED_ITEM)) {
                data.put(CONFISCATED_ITEM, held.save(sp.registryAccess()));
                sp.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                sp.sendSystemMessage(Component.translatable("message.jjkspells.item_confiscated"));
            } else {
                MagicData.getPlayerMagicData(sp).setMana(0);
                sp.sendSystemMessage(Component.translatable("message.jjkspells.mana_confiscated"));
            }
        }
    }

    private JJK() {}
}
