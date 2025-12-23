package com.main.yt.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@ConfigurationProperties(prefix = "upload")
public class UploadScheduleProperties {

    /**
     * Timezone for uploads (e.g. Asia/Kolkata)
     */
    private String timezone;

    /**
     * Upload times in HH:mm format
     * Example: 08:30, 12:30, 17:00, 21:30
     */
    private List<String> times;

    /**
     * Random delay configuration
     */
    private Jitter jitter = new Jitter();

    // ===== Getters & Setters =====

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public List<String> getTimes() {
        return times;
    }

    public void setTimes(List<String> times) {
        this.times = times;
    }

    public Jitter getJitter() {
        return jitter;
    }

    public void setJitter(Jitter jitter) {
        this.jitter = jitter;
    }

    // ===== Nested Jitter Class =====
    public static class Jitter {

        /**
         * Minimum random delay in minutes
         */
        private int minMinutes = 0;

        /**
         * Maximum random delay in minutes
         */
        private int maxMinutes = 0;

        public int getMinMinutes() {
            return minMinutes;
        }

        public void setMinMinutes(int minMinutes) {
            this.minMinutes = minMinutes;
        }

        public int getMaxMinutes() {
            return maxMinutes;
        }

        public void setMaxMinutes(int maxMinutes) {
            this.maxMinutes = maxMinutes;
        }
    }
}

