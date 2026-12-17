package com.library.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "library")
public class LibraryProperties {

    private String jwtSecret;
    private int jwtExpireHours = 12;
    private int checkInGraceMinutes = 15;
    private int leaveGraceMinutes = 15;
    private int violationBanThreshold = 3;
    private int banDays = 7;
    private int borrowDays = 30;
    private int maxBorrow = 3;
    private int maxReserveHours = 4;
}
