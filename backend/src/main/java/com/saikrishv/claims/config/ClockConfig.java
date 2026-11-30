package com.saikrishv.claims.config;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClockConfig {

    /** Set app.today=YYYY-MM-DD to pin the date (used in tests and demos). */
    @Bean
    public Clock clock(@Value("${app.today:}") String today) {
        ZoneId zone = ZoneId.systemDefault();
        if (today.isBlank()) {
            return Clock.system(zone);
        }
        return Clock.fixed(LocalDate.parse(today).atStartOfDay(zone).toInstant(), zone);
    }
}
