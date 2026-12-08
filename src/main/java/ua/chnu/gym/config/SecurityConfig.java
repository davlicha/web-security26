package ua.chnu.gym.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/index.html", "/error", "/api/v1/gym/hello").permitAll()
                        // привітання за ролями
                        .requestMatchers("/api/v1/gym/client").hasRole("USER")
                        .requestMatchers("/api/v1/gym/coach").hasRole("ADMIN")
                        .requestMatchers("/api/v1/gym/owner").hasRole("SUPERADMIN")
                        .requestMatchers("/api/v1/gym/staff").hasAnyRole("ADMIN", "SUPERADMIN")
                        // тренування: читати можуть клієнти й тренери, змінювати — лише тренер
                        .requestMatchers(HttpMethod.GET, "/api/v1/workouts/**").hasAnyRole("USER", "ADMIN")
                        .requestMatchers("/api/v1/workouts/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails coach = User.builder()
                .username("coach")
                .password("{noop}coach")
                .roles("ADMIN")
                .build();

        UserDetails client = User.builder()
                .username("client")
                .password("{noop}client")
                .roles("USER")
                .build();

        UserDetails owner = User.builder()
                .username("owner")
                .password("{noop}owner")
                .roles("SUPERADMIN")
                .build();

        return new InMemoryUserDetailsManager(coach, client, owner);
    }
}
