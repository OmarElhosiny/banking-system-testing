package com.banking.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AuditLog {
    public record Entry(LocalDateTime time, String clientId, String action,
                        String before, String after, boolean success) {}

    private final List<Entry> entries = new ArrayList<>();

    public void record(String clientId, String action, String before, String after, boolean success) {
        entries.add(new Entry(LocalDateTime.now(), clientId, action, before, after, success));
    }

    public List<Entry> getEntries() {
        return List.copyOf(entries);
    }
}
