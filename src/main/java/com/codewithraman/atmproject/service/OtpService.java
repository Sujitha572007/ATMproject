package com.codewithraman.atmproject.service;

import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpService {

    private static class OtpEntry {
        int code;
        Instant expiresAt;
        OtpEntry(int code, Instant expiresAt) { this.code = code; this.expiresAt = expiresAt; }
    }

    private final Map<String, OtpEntry> store = new ConcurrentHashMap<>();
    private final Random random = new Random();

    public int generate(String key) {
        int code = 1000 + random.nextInt(9000);
        store.put(key, new OtpEntry(code, Instant.now().plusSeconds(300))); // 5 min
        return code;
    }

    public boolean verify(String key, int code) {
        OtpEntry e = store.get(key);
        if (e == null) return false;
        boolean ok = e.code == code && Instant.now().isBefore(e.expiresAt);
        if (ok) store.remove(key); // one-time use
        return ok;
    }
}