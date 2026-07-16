package com.swiggy.discover.service;

import org.springframework.stereotype.Component;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

@Component
public class RateLimiter {
    private final Semaphore semaphore;
    private final int maxTokens;

    public RateLimiter() {
        this.maxTokens = 30; // 30 requests per minute for free tier
        this.semaphore = new Semaphore(maxTokens);
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        scheduler.scheduleAtFixedRate(() -> {
            int toRelease = maxTokens - semaphore.availablePermits();
            if (toRelease > 0) {
                semaphore.release(toRelease);
            }
        }, 1, 1, TimeUnit.MINUTES);
    }

    public void acquire() {
        try {
            semaphore.acquire();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Rate limiter interrupted", e);
        }
    }
}
