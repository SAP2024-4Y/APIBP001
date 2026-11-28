package com.university.api.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Base64;

@Component
public class CursorUtil {

    @Value("${app.pagination.cursor-ttl-hours:24}")
    private long cursorTtlHours;

    public String encode(Long id) {
        long expiresAt = Instant.now().plusSeconds(cursorTtlHours * 3600).toEpochMilli();
        String raw = "id:" + id + ":exp:" + expiresAt;
        return Base64.getUrlEncoder().encodeToString(raw.getBytes());
    }

    public long decode(String cursor) {
        String raw;
        try {
            raw = new String(Base64.getUrlDecoder().decode(cursor));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid pagination cursor: not a valid Base64 string");
        }

        // expected format: id:<number>:exp:<epochMs>
        String[] parts = raw.split(":");
        if (parts.length != 4 || !"id".equals(parts[0]) || !"exp".equals(parts[2])) {
            throw new IllegalArgumentException("Invalid pagination cursor: unrecognised format");
        }

        long id;
        long expiresAt;
        try {
            id = Long.parseLong(parts[1]);
            expiresAt = Long.parseLong(parts[3]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid pagination cursor: corrupt numeric fields");
        }

        if (Instant.now().toEpochMilli() > expiresAt) {
            throw new IllegalArgumentException(
                "Pagination cursor has expired — please restart from the first page");
        }

        return id;
    }
}
