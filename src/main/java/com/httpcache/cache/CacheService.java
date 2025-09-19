package com.httpcache.cache;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.*;
import java.time.Instant;
import java.util.Map;

@Service
public class CacheService {

    private final LRUCache<String, String> cache = new LRUCache<>(3);
    private final Object lock = new Object();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostConstruct
    public void restore() {
        // קודם restore מה-snapshot
        File snap = new File("cache.snapshot");
        if (snap.exists()) {
            try (FileReader reader = new FileReader(snap)) {
                Map<String, String> map = objectMapper.readValue(reader, Map.class);
                cache.putAll(map);
                System.out.println("📦 Snapshot restored.");
            } catch (IOException e) {
                System.err.println("❌ Failed to restore snapshot: " + e.getMessage());
            }
        }

        // ואז מה-log
        File log = new File("cache.log");
        if (log.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(log))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.startsWith("PUT ")) {
                        String[] parts = line.substring(4).split("=");
                        if (parts.length == 2) {
                            cache.put(parts[0], parts[1]);
                        }
                    }
                }
                System.out.println("♻️ Log restored.");
            } catch (IOException e) {
                System.err.println("❌ Failed to restore log: " + e.getMessage());
            }
        }
    }

    public void put(String key, String value) {
        long start = System.nanoTime();
        synchronized (lock) {
            cache.put(key, value);
            logOperation("PUT " + key + "=" + value);
        }
        long end = System.nanoTime();
        long durationMicros = (end - start) / 1000;
        System.out.printf("[%s] ✅ PUT %s=%s took %d µs%n", Instant.now(), key, value, durationMicros);
    }

    public String get(String key) {
        long start = System.nanoTime();
        String value;
        synchronized (lock) {
            value = cache.getOrDefault(key, "❌ Not found");
        }
        long end = System.nanoTime();
        long durationMicros = (end - start) / 1000;
        System.out.printf("[%s] 🔍 GET %s => %s took %d µs%n", Instant.now(), key, value, durationMicros);
        return value;
    }

    public String print() {
        long start = System.nanoTime();
        String result;
        synchronized (lock) {
            result = "Current cache: " + cache;
        }
        long end = System.nanoTime();
        long durationMicros = (end - start) / 1000;
        System.out.printf("[%s] 📄 PRINT took %d µs%n", Instant.now(), durationMicros);
        return result;
    }

    private void logOperation(String op) {
        long start = System.nanoTime();
        try (FileWriter writer = new FileWriter("cache.log", true)) {
            writer.write(op + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
        long end = System.nanoTime();
        long durationMicros = (end - start) / 1000;
        System.out.printf("[%s] 📝 LOG operation '%s' took %d µs%n", Instant.now(), op, durationMicros);
    }

    @Scheduled(fixedRate = 30000)
    public void saveSnapshot() {
        synchronized (lock) {
            boolean snapshotSucceeded = false;
            File tmpFile = new File("cache.snapshot.tmp");

            try (FileWriter writer = new FileWriter(tmpFile)) {
                objectMapper.writeValue(writer, cache);
                snapshotSucceeded = true;
                System.out.println("📸 Snapshot saved.");
            } catch (IOException e) {
                System.err.println("❌ Failed to save snapshot: " + e.getMessage());
            }

            if (snapshotSucceeded) {
                File snapshotFile = new File("cache.snapshot");
                if (tmpFile.renameTo(snapshotFile)) {
                    try (FileWriter writer = new FileWriter("cache.log")) {
                        writer.write("");
                        System.out.println("🧹 cache.log cleared after snapshot.");
                    } catch (IOException e) {
                        System.err.println("❌ Failed to clear cache.log: " + e.getMessage());
                    }
                } else {
                    System.err.println("❌ Failed to rename snapshot.tmp to snapshot");
                }
            }
        }
    }
}
