package com.example.orbital;

import net.minecraft.server.level.ServerLevel;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;

public class Scheduler {
    private static final ConcurrentLinkedQueue<Task> PENDING_TASKS = new ConcurrentLinkedQueue<>();
    private static final List<Task> ACTIVE_TASKS = new ArrayList<>();

    public static void schedule(int delayTicks, Runnable action) {
        if (action != null) {
            PENDING_TASKS.add(new Task(Math.max(1, delayTicks), action));
        }
    }

    public static void serverTick(ServerLevel level) {
        Task incoming;
        while ((incoming = PENDING_TASKS.poll()) != null) {
            ACTIVE_TASKS.add(incoming);
        }

        if (ACTIVE_TASKS.isEmpty()) {
            return;
        }

        ACTIVE_TASKS.removeIf(task -> {
            task.ticksLeft--;
            if (task.ticksLeft <= 0) {
                try {
                    task.action.run();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return true;
            }
            return false;
        });
    }

    private static class Task {
        int ticksLeft;
        final Runnable action;

        Task(int ticksLeft, Runnable action) {
            this.ticksLeft = ticksLeft;
            this.action = action;
        }
    }
}
