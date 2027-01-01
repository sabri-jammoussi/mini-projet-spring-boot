package tn.iit.stages.infrastructure.securite;

import static org.springframework.http.HttpStatus.FORBIDDEN;
import static org.springframework.http.HttpStatus.NO_CONTENT;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.config.annotation.web.configurers.RequestCacheConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.security.web.csrf.CsrfException;

import jakarta.servlet.http.HttpServletResponse;

import tn.iit.stages.domaine.repository.EnseignantRepository;
import tn.iit.stages.domaine.repository.EtudiantRepository;

// Deux connexions séparées : l'API pour les enseignants et les étudiants, les pages SSR pour l'administrateur.
@Configuration
class SecuriteConfig {

    private static final String ENSEIGNANT = "ENSEIGNANT";
    private static final String ETUDIANT = "ETUDIANT";

    // L'API répond par un statut et un message, jamais par une redirection : c'est le client CSR qui affiche la suite.
    @Bean
    @Order(1)
    SecurityFilterChain api(HttpSecurity http, UserDetailsService comptes) throws Exception {
        return http
                .securityMatcher("/api/**")
                .userDetailsService(comptes)
                .authorizeHttpRequests(acces -> acces
                        .requestMatchers("/api/session").hasAnyRole(ENSEIGNANT, ETUDIANT)
                        .requestMatchers("/api/enseignants/{id}/**").access(proprietaire(ENSEIGNANT))
                        .requestMatchers("/api/etudiants/{id}/**").access(proprietaire(ETUDIANT))
                        .anyRequest().denyAll())
                .csrf(CsrfConfigurer::spa)
                .requestCache(RequestCacheConfigurer::disable)
                .formLogin(connexion -> connexion
                        .loginProcessingUrl("/api/connexion")
                        .usernameParameter("email")
                        .passwordParameter("motDePasse")
                        .successHandler((requete, reponse, utilisateur) -> reponse.setStatus(NO_CONTENT.value()))
                        .failureHandler((requete, reponse, echec) ->
                                refuser(reponse, UNAUTHORIZED, "E-mail ou mot de passe incorrect.")))
                .logout(deconnexion -> deconnexion
                        .logoutUrl("/api/deconnexion")
                        .logoutSuccessHandler((requete, reponse, utilisateur) -> reponse.setStatus(NO_CONTENT.value())))
                .exceptionHandling(refus -> refus
                        .authenticationEntryPoint((requete, reponse, cause) ->
                                refuser(reponse, UNAUTHORIZED, "Connectez-vous pour continuer."))
                        .accessDeniedHandler((requete, reponse, cause) ->
                                refuser(reponse, FORBIDDEN, "Cet espace n'est pas le vôtre.")))
                .build();
    }

    @Bean
    @Order(2)
    SecurityFilterChain pages(HttpSecurity http, UserDetailsService administrateurs) throws Exception {
        return http
                .userDetailsService(administrateurs)
                .authorizeHttpRequests(acces -> acces
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .anyRequest().permitAll())
                .formLogin(connexion -> connexion
                        .loginPage("/connexion")
                        .usernameParameter("email")
                        .passwordParameter("motDePasse")
                        .defaultSuccessUrl("/admin"))
                .logout(deconnexion -> deconnexion.logoutUrl("/deconnexion"))
                // Un enseignant ou un étudiant connecté doit se reconnecter en administrateur.
                .exceptionHandling(refus -> refus.accessDeniedHandler((requete, reponse, cause) -> {
                    if (cause instanceof CsrfException) {
                        reponse.sendError(FORBIDDEN.value());
                    } else {
                        reponse.sendRedirect("/connexion");
                    }
                }))
                .build();
    }

    @Bean
    UserDetailsService comptes(EnseignantRepository enseignants, EtudiantRepository etudiants) {
        return email -> enseignants.findByEmailIgnoreCase(email)
                .<UserDetails>map(enseignant -> new CompteConnecte(ENSEIGNANT, enseignant))
                .or(() -> etudiants.findByEmailIgnoreCase(email)
                        .map(etudiant -> new CompteConnecte(ETUDIANT, etudiant)))
                .orElseThrow(() -> new UsernameNotFoundException("Compte inconnu."));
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

    // L'identifiant présent dans l'adresse doit être celui de la personne connectée.
    private static AuthorizationManager<RequestAuthorizationContext> proprietaire(String role) {
        return (utilisateur, requete) -> new AuthorizationDecision(
                utilisateur.get().getPrincipal() instanceof CompteConnecte compte
                        && compte.possede(role, requete.getVariables().get("id")));
    }

    private static void refuser(HttpServletResponse reponse, HttpStatus statut, String message) throws IOException {
        reponse.setStatus(statut.value());
        reponse.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        reponse.setCharacterEncoding(StandardCharsets.UTF_8.name());
        reponse.getWriter().write("{\"status\":%d,\"detail\":\"%s\"}".formatted(statut.value(), message));
    }
}
