package pollub.labs.ourstuff.config;

import org.springframework.context.annotation.PropertySource;
import org.springframework.boot.context.properties.ConfigurationProperties;

@PropertySource("classpath:ourstuff.properties")
@ConfigurationProperties(prefix = "rule")
public record RuleConfiguration(
    byte minDaysLoan,
    byte maxDaysLoan,
    byte defaultDaysLoad,
    byte minOfferedItems,
    byte maxBorrowsOrBookings,
    byte maxLateBorrows
) {}
