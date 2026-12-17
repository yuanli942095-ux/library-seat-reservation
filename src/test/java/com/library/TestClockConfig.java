package com.library;

import com.library.domain.MutableClock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("test")
public class TestClockConfig {

    @Bean
    public MutableClock mutableClock() {
        return new MutableClock();
    }
}
