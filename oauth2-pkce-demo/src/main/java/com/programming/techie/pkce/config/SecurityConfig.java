package com.programming.techie.pkce.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity

                // 🔒 1️⃣ Désactivation de la protection CSRF
                //    Pas utile pour une API REST, car on n’utilise pas de sessions ni de cookies.
                .csrf(csrf -> csrf.disable())

                // 🌍 2️⃣ Configuration du CORS (Cross-Origin Resource Sharing)
                //    Permet à ton frontend Angular (port 4200) d'appeler l'API backend (port 8080)
                .cors(cors -> cors.configurationSource(request -> {
                    var corsConfig = new org.springframework.web.cors.CorsConfiguration();

                    // ✅ Autorise uniquement Angular à faire des requêtes vers le backend
                    corsConfig.setAllowedOrigins(List.of("http://localhost:4200"));

                    // ✅ Méthodes HTTP autorisées
                    corsConfig.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));

                    // ✅ Autorise tous les headers (dont Authorization pour le token Bearer)
                    corsConfig.setAllowedHeaders(List.of("*"));

                    // ✅ Autorise l’envoi de cookies ou d’identifiants (souvent inutile pour REST)
                    corsConfig.setAllowCredentials(true);

                    return corsConfig;
                }))

                // 🛡️ 3️⃣ Configuration des autorisations d'accès
                //    Ici, on protège toutes les routes, mais on pourrait en laisser certaines publiques
                .authorizeHttpRequests(httpRequests -> httpRequests
                        // Exemple :
                        // .requestMatchers(HttpMethod.GET, "/hello").permitAll() // route publique
                        .anyRequest().authenticated() // toutes les autres nécessitent un token JWT valide
                )

                // 🧾 4️⃣ Politique de session : STATLESS
                //    Le serveur ne stocke aucune session utilisateur — chaque requête est indépendante.
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 🔑 5️⃣ Activation du Resource Server JWT
                //    Cela indique à Spring que ce backend va VALIDER les tokens JWT envoyés dans les requêtes.
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))

                // 🏁 6️⃣ Construction finale du filtre de sécurité
                .build();
    }
}