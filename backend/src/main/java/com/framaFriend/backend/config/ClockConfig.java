package com.framaFriend.backend.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClockConfig {

    // One shared clock, so tests can replace it with a controllable one
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
