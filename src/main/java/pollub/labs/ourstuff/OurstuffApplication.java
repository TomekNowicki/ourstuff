package pollub.labs.ourstuff;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.theme.lumo.Lumo;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import pollub.labs.ourstuff.config.PasswordConfiguration;
import pollub.labs.ourstuff.config.RuleConfiguration;
import pollub.labs.ourstuff.config.UiConfiguration;
import com.vaadin.flow.component.page.Push;

@SpringBootApplication
@EnableConfigurationProperties({
    UiConfiguration.class,
    RuleConfiguration.class,
    PasswordConfiguration.class
})
@Push
@StyleSheet(Lumo.STYLESHEET)
@StyleSheet("styles.css")
public class OurstuffApplication implements AppShellConfigurator{

    public static void main(String[] args) {
        SpringApplication.run(OurstuffApplication.class, args);
    }
}