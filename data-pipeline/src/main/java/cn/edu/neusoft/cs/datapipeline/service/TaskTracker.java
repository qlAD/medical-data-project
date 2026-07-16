package cn.edu.neusoft.cs.datapipeline.service;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TaskTracker {
    private static final long TTL_MS = 60 * 60 * 1000; // 1 hour
    private static final int MAX_TASKS = 100;

    private final Map<String, TaskEntry> tasks = new ConcurrentHashMap<>();

    private record TaskEntry(String status, long createdAt) {
    }

    public String create() {
        if (tasks.size() >= MAX_TASKS) {
            var cutoff = System.currentTimeMillis() - TTL_MS;
            tasks.entrySet().removeIf(e -> e.getValue().createdAt() < cutoff);
        }
        var id = UUID.randomUUID().toString().substring(0, 8);
        tasks.put(id, new TaskEntry("running", System.currentTimeMillis()));
        return id;
    }

    public void update(String taskId, String status) {
        tasks.put(taskId, new TaskEntry(status, System.currentTimeMillis()));
    }

    public String status(String taskId) {
        var entry = tasks.get(taskId);
        if (entry == null) return "not_found";
        if (System.currentTimeMillis() - entry.createdAt() > TTL_MS) {
            tasks.remove(taskId);
            return "not_found";
        }
        return entry.status();
    }
}
