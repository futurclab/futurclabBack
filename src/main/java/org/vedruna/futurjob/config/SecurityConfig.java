package org.vedruna.futurjob.config;

import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.vedruna.futurjob.filter.JwtAuthenticationFilter;

/**
 * Configuración principal de Spring Security.
 *
 * <p>Define las reglas de acceso HTTP, la política de sesiones sin estado y la integración del
 * filtro encargado de validar los JWT.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@AllArgsConstructor
public class SecurityConfig {

  /** Filtro encargado de validar los Access Token JWT. */
  private final JwtAuthenticationFilter jwtAuthenticationFilter;

  /** Proveedor que autentica usuarios mediante UserDetailsService y BCrypt. */
  private final AuthenticationProvider authProvider;

  /**
   * Configura la cadena de filtros de seguridad.
   *
   * <p>Los endpoints de autenticación, documentación, health, info y el endpoint público de prueba
   * no requieren autenticación. El resto requiere un usuario autenticado y los permisos específicos
   * se controlan mediante @PreAuthorize.
   *
   * @param http configuración HTTP de Spring Security.
   * @return cadena de filtros configurada.
   * @throws Exception si ocurre un error durante la configuración.
   */
  @Bean
  SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    return http.csrf(csrf -> csrf.disable())
        .authorizeHttpRequests(
            authReq ->
                authReq
                    .requestMatchers(
                        HttpMethod.POST,
                        "/api/v1/auth/register",
                        "/api/v1/auth/login",
                        "/api/v1/auth/refresh")
                    .permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/main/public")
                    .permitAll()
                    .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html")
                    .permitAll()
                    .requestMatchers("/actuator/health/**", "/actuator/info")
                    .permitAll()
                    .requestMatchers("/actuator/**")
                    .hasRole("ADMIN")
                    .anyRequest()
                    .authenticated())
        .sessionManagement(
            sessionManager -> sessionManager.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authenticationProvider(authProvider)
        .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
        .build();
  }
}
