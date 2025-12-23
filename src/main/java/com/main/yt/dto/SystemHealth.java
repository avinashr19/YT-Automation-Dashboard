package com.main.yt.dto;

public record SystemHealth(
        String uptime,
        String memoryUsed,
        long diskFree,
        String jvm
) {}

