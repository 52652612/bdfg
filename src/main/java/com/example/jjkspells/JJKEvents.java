package com.example.jjkspells;

import com.example.jjkspells.registry.JJKEffects;
import com.example.jjkspells.util.JJK;
import io.redspace.ironsspellbooks.api.events.SpellPreCastEvent;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = JJKSpells.MODID)
public final class JJKEvents {

    /** Конфискация: пока она действует, игрок не может кастовать заклинания Iron's Spells. */
    @SubscribeEvent
    public static void onPreCast(SpellPreCastEvent event) {
        Player p = event.getEntity();
        if (p.level().getGameTime() < p.getPersistentData().getLong(JJK.CONFISCATED_UNTIL)) {
            event.setCanceled(true);
            p.displayClientMessage(Component.translatable("message.jjkspells.cast_blocked"), true);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.tickCount % 20 != 0) return;
        CompoundTag data = p.getPersistentData();

        // Возврат конфискованного предмета
        if (data.contains(JJK.CONFISCATED_ITEM) && p.level().getGameTime() >= data.getLong(JJK.CONFISCATED_UNTIL)) {
            ItemStack.parse(p.registryAccess(), data.get(JJK.CONFISCATED_ITEM))
                    .ifPresent(s -> p.getInventory().placeItemBackInInventory(s));
            data.remove(JJK.CONFISCATED_ITEM);
        }

        // Колесо Махорага тратит 2 маны в секунду
        if (p.hasEffect(JJKEffects.WHEEL)) {
            MagicData md = MagicData.getPlayerMagicData(p);
            if (md.getMana() < 2) {
                p.removeEffect(JJKEffects.WHEEL);
                data.remove("jjk_adapt");
                p.displayClientMessage(Component.translatable("message.jjkspells.wheel_stopped"), true);
            } else {
                md.addMana(-2);
            }
        }
    }

    /** Адаптация: каждый повторный урон того же типа слабее на 15%, на 7-й раз — иммунитет. */
    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity e = event.getEntity();
        if (e.level().isClientSide || !e.hasEffect(JJKEffects.WHEEL)) return;
        String key = event.getSource().type().msgId();
        CompoundTag adapt = e.getPersistentData().getCompound("jjk_adapt");
        int n = adapt.getInt(key);
        adapt.putInt(key, n + 1);
        e.getPersistentData().put("jjk_adapt", adapt);

        float reduction = Math.min(1f, n * 0.15f);
        if (n > 0) {
            e.heal(Math.min(4f, n * 0.5f)); // регенерация, привязанная к адаптации
            JJK.msg(e, Component.translatable("message.jjkspells.adapted", key, Math.round(reduction * 100)));
        }
        if (reduction >= 1f) {
            event.setCanceled(true);
        } else {
            event.setAmount(event.getAmount() * (1f - reduction));
        }
    }

    private JJKEvents() {}
}
