package com.example.orbital;

import net.minecraft.server.MinecraftServer;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Scheduler {
    private static final List<Task> tasks = new ArrayList<>();

    public static void runLater(MinecraftServer server, int ticks, Runnable action) {
        if (ticks <= 0) {
            action.run();
            return;
        }
        synchronized (tasks) {
            tasks.add(new Task(ticks, action));
        }
    }

    public static void tick(MinecraftServer server) {
        List<Runnable> toRun = new ArrayList<>();
        synchronized (tasks) {
            Iterator<Task> iterator = tasks.iterator();
            while (iterator.hasNext()) {
                Task task = iterator.next();
                task.ticks--;
                if (task.ticks <= 0) {
                    toRun.add(task.action);
                    iterator.remove();
                }
            }
        }
        for (Runnable action : toRun) {
            try {
                action.run();
            } catch (Exception e) {
                OrbitalMod.LOGGER.error("Error executing scheduled orbital task", e);
            }
        }
    }

    private static class Task {
        int ticks;
        final Runnable action;

        Task(int ticks, Runnable action) {
            this.ticks = ticks;
            this.action = action;
        }
    }
}
