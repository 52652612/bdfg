package com.example.jjkspells.util;

import com.example.jjkspells.JJKSpells;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.IntConsumer;

/** Простейший планировщик отложенных задач (в тиках сервера). */
@EventBusSubscriber(modid = JJKSpells.MODID)
public final class Tasks {
    private static final class Task {
        int left;
        final Runnable action;
        Task(int left, Runnable action) { this.left = left; this.action = action; }
    }

    private static final List<Task> QUEUE = new ArrayList<>();

    public static void later(int ticks, Runnable action) {
        QUEUE.add(new Task(Math.max(1, ticks), action));
    }

    /** Вызывает step(0..times-1) каждые interval тиков. */
    public static void repeat(int interval, int times, IntConsumer step) {
        repeatFrom(interval, times, 0, step);
    }

    private static void repeatFrom(int interval, int times, int i, IntConsumer step) {
        if (i >= times) return;
        step.accept(i);
        later(interval, () -> repeatFrom(interval, times, i + 1, step));
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (QUEUE.isEmpty()) return;
        List<Runnable> due = new ArrayList<>();
        Iterator<Task> it = QUEUE.iterator();
        while (it.hasNext()) {
            Task t = it.next();
            if (--t.left <= 0) { due.add(t.action); it.remove(); }
        }
        for (Runnable r : due) {
            try { r.run(); } catch (Exception e) { e.printStackTrace(); }
        }
    }

    private Tasks() {}
}
