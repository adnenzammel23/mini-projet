package tn.iit.stages.web.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

/**
 * Sécurité propre à /api/** : réponses JSON au lieu des redirections HTML, rôles par endpoint
 * et jeton CSRF lisible par la CSR. La session est la même que celle des pages Thymeleaf ;
 * toutes les autres URL restent gérées par {@code config.SecurityConfig}.
 */
@Configuration
public class ApiSecurityConfig {
    private final ObjectMapper json;

    public ApiSecurityConfig(ObjectMapper json) { this.json = json; }

    @Bean
    @Order(1)
    SecurityFilterChain apiSecurityFilterChain(HttpSecurity http) throws Exception {
        // La CSR lit le cookie XSRF-TOKEN et renvoie sa valeur dans l’en-tête X-XSRF-TOKEN.
        CookieCsrfTokenRepository jetons = CookieCsrfTokenRepository.withHttpOnlyFalse();
        jetons.setCookiePath("/");
        CsrfTokenRequestAttributeHandler lectureJeton = new CsrfTokenRequestAttributeHandler();
        lectureJeton.setCsrfRequestAttributeName(null); // dépose le cookie dès la première réponse

        return http
                .securityMatcher("/api/**")
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/moi").authenticated()
                        .requestMatchers("/api/mon-stage/**", "/api/etapes/**", "/api/livrables/**").hasRole("ETUDIANT")
                        .requestMatchers("/api/stages/**", "/api/statistiques").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .csrf(csrf -> csrf.csrfTokenRepository(jetons).csrfTokenRequestHandler(lectureJeton))
                // Sinon, après une connexion SSR, Spring redirigerait vers la dernière URL /api refusée.
                .requestCache(cache -> cache.disable())
                .exceptionHandling(erreurs -> erreurs
                        .authenticationEntryPoint((req, res, e) ->
                                ecrire(res, HttpStatus.UNAUTHORIZED, "Vous devez vous connecter"))
                        .accessDeniedHandler((req, res, e) ->
                                ecrire(res, HttpStatus.FORBIDDEN, "Vous n’avez pas accès à cette ressource")))
                .formLogin(form -> form
                        .loginProcessingUrl("/api/login")
                        .successHandler((req, res, auth) -> res.setStatus(HttpStatus.NO_CONTENT.value()))
                        .failureHandler((req, res, e) ->
                                ecrire(res, HttpStatus.UNAUTHORIZED, "Email ou mot de passe incorrect")))
                .logout(logout -> logout
                        .logoutUrl("/api/logout")
                        .logoutSuccessHandler((req, res, auth) -> res.setStatus(HttpStatus.NO_CONTENT.value())))
                .build();
    }

    private void ecrire(HttpServletResponse reponse, HttpStatus statut, String message) throws IOException {
        reponse.setStatus(statut.value());
        reponse.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        reponse.setCharacterEncoding(StandardCharsets.UTF_8.name());
        json.writeValue(reponse.getWriter(), ProblemDetail.forStatusAndDetail(statut, message));
    }
}
