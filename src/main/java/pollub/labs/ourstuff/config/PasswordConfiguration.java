package pollub.labs.ourstuff.config;

import org.springframework.context.annotation.PropertySource;
import org.springframework.boot.context.properties.ConfigurationProperties;

@PropertySource("classpath:ourstuff.properties")
@ConfigurationProperties(prefix = "password")
public record PasswordConfiguration(
    int minLength,
    String pattern,
    String background
) {}