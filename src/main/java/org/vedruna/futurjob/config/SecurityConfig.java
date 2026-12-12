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
 * Clase de configuración principal para Spring Security.
 *
 * <p>Define la cadena de filtros de seguridad que se aplicarán a todas las peticiones HTTP,
 * configurando el acceso a los endpoints, la gestión de sesiones como sin estado (stateless) y la
 * integración del filtro JWT.
 *
 * <p>{@code @EnableMethodSecurity} activa las anotaciones {@code @PreAuthorize} de los
 * controladores, que restringen cada endpoint por rol.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@AllArgsConstructor
public class SecurityConfig {

  /** Filtro personalizado para procesar y validar JSON Web Tokens (JWT). */
  private final JwtAuthenticationFilter jwtAuthenticationFilter;

  /**
   * Proveedor de autenticación configurado para la carga de usuarios y codificación de contraseñas
   * (definido en ApplicationConfig).
   */
  private final AuthenticationProvider authProvider;

  /**
   * Define la cadena de filtros de seguridad (SecurityFilterChain) que interceptará todas las
   * peticiones HTTP.
   *
   * <p>Reglas de acceso:
   *
   * <ul>
   *   <li>Públicos: registro, login y refresh del token, la documentación Swagger/OpenAPI y los
   *       endpoints {@code health} e {@code info} de actuator.
   *   <li>Solo ADMIN: el resto de endpoints de actuator (por ejemplo, {@code metrics}).
   *   <li>Cualquier otra petición requiere estar autenticado; el rol necesario lo decide cada
   *       controlador con {@code @PreAuthorize}.
   * </ul>
   *
   * @param http Objeto para configurar Spring Security a nivel HTTP.
   * @return La cadena de filtros de seguridad construida.
   * @throws Exception Si ocurre un error durante la configuración.
   */
  @Bean
  SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    return http
        // 1. Deshabilita la protección CSRF (necesario para APIs REST sin sesiones)
        .csrf(csrf -> csrf.disable())
        // 2. Configura las reglas de autorización para las peticiones HTTP
        .authorizeHttpRequests(
            authReq ->
                authReq
                    // Endpoints públicos de autenticación (registro, login y refresh)
                    .requestMatchers(
                        HttpMethod.POST,
                        "/api/v1/auth/register",
                        "/api/v1/auth/login",
                        "/api/v1/auth/refresh")
                    .permitAll()
                    // Documentación OpenAPI y interfaz de Swagger (incluye sus recursos estáticos)
                    .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html")
                    .permitAll()
                    // Observabilidad: solo health e info son públicos
                    .requestMatchers("/actuator/health/**", "/actuator/info")
                    .permitAll()
                    // El resto de endpoints de actuator (metrics, etc.) solo para administradores
                    .requestMatchers("/actuator/**")
                    .hasRole("ADMIN")
                    // Cualquier otra petición requiere autenticación
                    .anyRequest()
                    .authenticated())
        // 3. Configura la gestión de sesiones como STATELESS
        // Esto es crucial para el uso de JWT, ya que no se almacenan estados de sesión
        // en el
        // servidor
        .sessionManagement(
            sessionManager -> sessionManager.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        // 4. Asigna el proveedor de autenticación personalizado
        .authenticationProvider(authProvider)
        // 5. Agrega el filtro JWT antes del filtro estándar de autenticación por nombre
        // de usuario
        // y contraseña
        // Esto asegura que cada petición con un JWT sea autenticada antes de llegar a
        // los recursos.
        .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
        .build();
  }
}
