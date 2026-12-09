package com.sarobidy.achat.config;

import com.sarobidy.achat.domain.Utilisateur;
import com.sarobidy.achat.repository.UtilisateurRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Chargement de l'identite depuis le referentiel RH. Un compte inactif est refuse
     * et ne peut recevoir aucune autorite Achat.
     */
    @Bean
    public UserDetailsService userDetailsService(UtilisateurRepository utilisateurs) {
        return username -> {
            Utilisateur utilisateur = utilisateurs.findByIdentifiantRh(username)
                    .orElseThrow(() -> new UsernameNotFoundException("Identifiant inconnu : " + username));
            if (!utilisateur.isActif()) {
                throw new UsernameNotFoundException("Compte RH desactive : " + username);
            }
            String[] roles = utilisateur.getRoles().stream().map(Enum::name).toArray(String[]::new);
            return User.builder()
                    .username(utilisateur.getIdentifiantRh())
                    .password(utilisateur.getMotDePasse())
                    .disabled(!utilisateur.isActif())
                    .roles(roles)
                    .build();
        };
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/login", "/acces-refuse", "/error").permitAll()
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/tableau-de-bord", true)
                        .failureUrl("/login?error")
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID"))
                .sessionManagement(session -> session.invalidSessionUrl("/login?expired"));
        return http.build();
    }
}
