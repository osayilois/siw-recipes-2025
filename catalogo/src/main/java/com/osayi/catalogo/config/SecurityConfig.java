package com.osayi.catalogo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.osayi.catalogo.model.AppUser;
import com.osayi.catalogo.repository.CredentialsRepository;

@Configuration
public class SecurityConfig {

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

 @Bean
public UserDetailsService userDetailsService(CredentialsRepository repo) {
    return username -> {
        var creds = repo.findByUsername(username)
                        .orElseGet(() -> repo.findByEmail(username).orElse(null));

        if (creds == null) {
            throw new UsernameNotFoundException("User not found");
        }

        var appUser = creds.getAppUser();
        if (appUser != null && appUser.getStatus() == AppUser.Status.BANNED) {
            // blocco login per utenti bannati
            throw new org.springframework.security.authentication.DisabledException(
                "Utente bannato, contatta l'amministratore"
            );
        }

        return User.withUsername(creds.getUsername())
                   .password(creds.getPassword())
                   .roles(creds.getRole().name())
                   .build();
    };
}


  @Bean
  public DaoAuthenticationProvider authProvider(UserDetailsService uds, PasswordEncoder enc) {
    var p = new DaoAuthenticationProvider();
    p.setUserDetailsService(uds);
    p.setPasswordEncoder(enc);
    return p;
  }

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http.authorizeHttpRequests(auth -> auth

    /* ==========================
       PUBBLICO (ANONIMO)
       ========================== */
    .requestMatchers(
        "/", "/home",
        "/login", "/register",
        "/error", "/favicon.ico"
    ).permitAll()

    // catalogo + dettaglio ricetta (SOLO GET)
  .requestMatchers(
      org.springframework.http.HttpMethod.GET,
      "/recipes", "/recipes/**"
      ).permitAll()

    

    // risorse statiche
    .requestMatchers(
        "/css/**", "/js/**",
        "/images/**", "/img/**",
        "/webjars/**", "/uploads/**"
    ).permitAll()

    // lettura recensioni (GET)
    .requestMatchers(
        org.springframework.http.HttpMethod.GET,
        "/reviews/**",
        "/api/reviews/**"
    ).permitAll()


    /* ==========================
       UTENTE AUTENTICATO
       ========================== */

    // creare / modificare / cancellare recensioni
    .requestMatchers(
        org.springframework.http.HttpMethod.POST,
        "/reviews/**", "/api/reviews/**"
    ).authenticated()

    .requestMatchers(
        org.springframework.http.HttpMethod.PUT,
        "/reviews/**", "/api/reviews/**"
    ).authenticated()

    .requestMatchers(
        org.springframework.http.HttpMethod.DELETE,
        "/reviews/**", "/api/reviews/**"
    ).authenticated()

    // profilo
    .requestMatchers("/profile/**").authenticated()

    // creazione ricette (utente loggato)
  .requestMatchers(
      org.springframework.http.HttpMethod.GET,
      "/recipes/new"
  ).authenticated()

  .requestMatchers(
     org.springframework.http.HttpMethod.POST,
      "/recipes/save"
  ).authenticated()



    /* ==========================
       ADMIN
       ========================== */

       // protezione admin area
    .requestMatchers("/admin/**").hasRole("ADMIN")


    /* ==========================
       FALLBACK
       ========================== */
    .anyRequest().authenticated()
)


      .formLogin(f -> f
        .loginPage("/login").permitAll()
        .loginProcessingUrl("/login")
        .usernameParameter("username")
        .passwordParameter("password")
        .failureUrl("/login?error")
        // nessun successHandler custom: usiamo quello di default che rispetta la "saved request"
      )

      .logout(l -> l
        .logoutUrl("/logout")
        .logoutSuccessUrl("/")
        .invalidateHttpSession(true)
        .deleteCookies("JSESSIONID")
        .permitAll()
      )

      .csrf(Customizer.withDefaults());

    return http.build();
  }
}
