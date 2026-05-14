package pollub.labs.ourstuff.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import com.vaadin.flow.spring.security.VaadinSecurityConfigurer;
import pollub.labs.ourstuff.ui.views.LoginProcessView;
import lombok.RequiredArgsConstructor;

@EnableWebSecurity
@RequiredArgsConstructor
@Configuration
public class AppSecurityConfig {

    private final AppUserDetailsService appUserDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder () {
        
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http)
        throws Exception {

        http.userDetailsService(appUserDetailsService);

        http.authorizeHttpRequests(auth ->
            auth.requestMatchers("/public/**").permitAll()
        );

        http.with(VaadinSecurityConfigurer.vaadin(), configurer -> {

            configurer.loginView(LoginProcessView.class);
            configurer.defaultSuccessUrl("/login/successful");
            configurer.enableCsrfConfiguration(true);
        });

        return http.build();
    }
}
