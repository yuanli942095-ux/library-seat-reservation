package com.library.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class ClockConfig {

    @Bean
    @Profile("!test")
    public Clock clock() {
        return Clock.system(ZoneId.of("Asia/Shanghai"));
    }
}
