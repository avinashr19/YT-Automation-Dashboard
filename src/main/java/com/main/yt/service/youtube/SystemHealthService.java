package com.main.yt.service.youtube;

import com.main.yt.dto.SystemHealth;
import org.springframework.stereotype.Service;

import java.io.File;
import java.lang.management.ManagementFactory;

@Service
public class SystemHealthService {

    public SystemHealth getHealth() {
        Runtime rt = Runtime.getRuntime();

        long usedMemory = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
        long maxMemory = rt.maxMemory() / (1024 * 1024);

        File root = new File("/");
        long freeDisk = root.getFreeSpace() / (1024 * 1024 * 1024);

        long uptimeMs = ManagementFactory.getRuntimeMXBean().getUptime();

        return new SystemHealth(
                formatUptime(uptimeMs),
                usedMemory + "/" + maxMemory,
                freeDisk,
                System.getProperty("java.version")
        );
    }

    private String formatUptime(long ms) {
        long hours = ms / (1000 * 60 * 60);
        long minutes = (ms / (1000 * 60)) % 60;
        return hours + "h " + minutes + "m";
    }
}

