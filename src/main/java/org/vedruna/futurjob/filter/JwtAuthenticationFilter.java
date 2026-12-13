package org.vedruna.futurjob.filter;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import org.vedruna.futurjob.service.impl.JwtServiceImpl;

/**
 * Filtro que comprueba el Access Token JWT recibido en las peticiones HTTP.
 *
 * <p>Si el token es válido y la cuenta sigue activa, establece la autenticación del usuario en el
 * SecurityContext de Spring Security.
 */
@Component
@AllArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

  /** Servicio encargado de validar y extraer información de los JWT. */
  private final JwtServiceImpl jwtService;

  /** Servicio que carga los datos del usuario desde la base de datos. */
  private final UserDetailsService userDetailsService;

  /** Prefijo utilizado en la cabecera Authorization. */
  private static final String BEARER_PREFIX = "Bearer ";

  /**
   * Intercepta las peticiones y comprueba la validez del Access Token.
   *
   * <p>Comprueba también que el usuario siga habilitado, que su cuenta no esté bloqueada y que ni
   * la cuenta ni las credenciales hayan caducado.
   *
   * @param request petición HTTP entrante.
   * @param response respuesta HTTP saliente.
   * @param filterChain cadena de filtros de Spring Security.
   * @throws ServletException si ocurre un error del servlet.
   * @throws IOException si ocurre un error de entrada o salida.
   */
  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {

    final String token = getTokenFromRequest(request);

    if (token != null) {
      try {
        String username = jwtService.getUsernameFromAccessToken(token);

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

          UserDetails userDetails = userDetailsService.loadUserByUsername(username);

          boolean accountIsValid =
              userDetails.isEnabled()
                  && userDetails.isAccountNonLocked()
                  && userDetails.isAccountNonExpired()
                  && userDetails.isCredentialsNonExpired();

          if (accountIsValid && jwtService.isAccessTokenValid(token, userDetails)) {

            UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(
                    userDetails, null, userDetails.getAuthorities());

            authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            SecurityContextHolder.getContext().setAuthentication(authToken);

            log.info("Usuario autenticado exitosamente: {}", username);

          } else {
            log.warn(
                "Acceso rechazado: la cuenta del usuario '{}' está bloqueada, "
                    + "deshabilitada o caducada",
                username);
          }
        }

      } catch (JwtException e) {
        log.warn("JWT inválido o expirado en {}: {}", request.getRequestURI(), e.getMessage());

      } catch (UsernameNotFoundException e) {
        log.warn("Usuario del token no encontrado: {}", e.getMessage());

      } catch (Exception e) {
        log.error("Error durante la validación del JWT: {}", e.getMessage());
      }
    }

    filterChain.doFilter(request, response);
  }

  /**
   * Extrae el JWT de la cabecera Authorization.
   *
   * @param request petición HTTP que contiene la cabecera.
   * @return token sin el prefijo Bearer, o null si no existe.
   */
  private String getTokenFromRequest(HttpServletRequest request) {

    final String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

    if (StringUtils.hasText(authHeader) && authHeader.startsWith(BEARER_PREFIX)) {
      return authHeader.substring(BEARER_PREFIX.length());
    }

    return null;
  }
}
