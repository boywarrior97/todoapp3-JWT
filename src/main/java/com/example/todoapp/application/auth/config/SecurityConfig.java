
package com.example.todoapp.application.auth.config;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.Customizer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpMethod;

@Configuration //tells Spring this is a configuration for the app
public class SecurityConfig {
   @Bean // tells Spring IOC container to manage the object returned by the method
   public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
// method used to retrieve user details during authentication

        UserDetails user1 = User.builder()
            .username("admin")
            .password(passwordEncoder.encode("admin123"))
            .roles("ADMIN")
            .build();
        
        UserDetails user2 = User.builder()
            .username("John")
            .password(passwordEncoder.encode("john123"))
            .roles("USER")
            .build();
        return new InMemoryUserDetailsManager(user1,user2); //user stored in application memory instead of database

   }

   @Bean public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
   }//hash your passwords so you dont store plaintext 

   @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    } //returns authManager used in AuthController

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() { 
        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("role");
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);

        return converter;
    }
   //role based authorization
   @Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/auth/login", "/error", "/csrf", "/h2-console/**", "/h2-console/").permitAll()//allow everyone to access without authentication requirement
            .requestMatchers(HttpMethod.GET, "/tasks/**")
                .hasAnyRole("USER", "ADMIN")
            .requestMatchers(HttpMethod.POST, "/tasks")
                .hasAnyRole("USER", "ADMIN")
            .requestMatchers(HttpMethod.PUT, "/tasks/**")
                .hasAnyRole("USER", "ADMIN")
            .requestMatchers(HttpMethod.DELETE, "/tasks/**")
                .hasRole("ADMIN")
            .anyRequest().authenticated()
        )

        .csrf(csrf -> csrf
            .ignoringRequestMatchers("/h2-console/**")
        )

        .headers(headers -> headers
            .frameOptions(frame -> frame.sameOrigin())//display interface using frames from the same origin
        )

        .oauth2ResourceServer(oauth2 -> oauth2
            .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
        );//accept bearer tokens, validate, extract, convert

    return http.build();//return the configured security chain
}
}
