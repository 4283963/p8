package com.parking.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "parking.security")
@Data
public class SecurityProperties {

    private String hardwareApiKey = "HARDWARE_2024_SECURE_KEY";

    private String hardwareHeader = "X-Hardware-Api-Key";

    private String userTokenHeader = "X-User-Token";
}
