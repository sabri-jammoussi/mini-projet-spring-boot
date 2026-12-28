package tn.iit.stages.infrastructure.securite;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

// Seul l'espace d'administration demande une connexion. L'API reste ouverte au client CSR,
// qui n'a pas de session : la protection CSRF n'y a donc pas d'objet.
@Configuration
class SecuriteConfig {

    @Bean
    SecurityFilterChain filtres(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(acces -> acces
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .anyRequest().permitAll())
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))
                .formLogin(connexion -> connexion
                        .loginPage("/connexion")
                        .usernameParameter("email")
                        .passwordParameter("motDePasse")
                        .defaultSuccessUrl("/admin"))
                .logout(deconnexion -> deconnexion.logoutUrl("/deconnexion"))
                .build();
    }

    @Bean
    UserDetailsService administrateurs(@Value("${app.admin.email}") String email,
                                       @Value("${app.admin.password-hash}") String empreinte) {
        return new InMemoryUserDetailsManager(
                User.withUsername(email).password(empreinte).roles("ADMIN").build());
    }

    @Bean
    PasswordEncoder encodeur() {
        return new BCryptPasswordEncoder();
    }
}
