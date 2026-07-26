package com.payroll.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private final Jwt jwt = new Jwt();
    private final Cors cors = new Cors();
    private final Payroll payroll = new Payroll();

    public Jwt getJwt() {
        return jwt;
    }

    public Cors getCors() {
        return cors;
    }

    public Payroll getPayroll() {
        return payroll;
    }

    public static class Jwt {
        private String secret;
        private long expirationMs = 86400000;

        public String getSecret() {
            return secret;
        }

        public void setSecret(String secret) {
            this.secret = secret;
        }

        public long getExpirationMs() {
            return expirationMs;
        }

        public void setExpirationMs(long expirationMs) {
            this.expirationMs = expirationMs;
        }
    }

    public static class Cors {
        private String allowedOrigins = "http://localhost:4200";

        public String getAllowedOrigins() {
            return allowedOrigins;
        }

        public void setAllowedOrigins(String allowedOrigins) {
            this.allowedOrigins = allowedOrigins;
        }
    }

    public static class Payroll {
        private int daysInMonth = 30;
        private double overtimeMultiplier = 1.5;

        public int getDaysInMonth() {
            return daysInMonth;
        }

        public void setDaysInMonth(int daysInMonth) {
            this.daysInMonth = daysInMonth;
        }

        public double getOvertimeMultiplier() {
            return overtimeMultiplier;
        }

        public void setOvertimeMultiplier(double overtimeMultiplier) {
            this.overtimeMultiplier = overtimeMultiplier;
        }
    }
}
