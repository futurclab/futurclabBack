package org.vedruna.futurjob.controller.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.vedruna.futurjob.controller.AdminProfileController;
import org.vedruna.futurjob.controller.converter.AdminProfileConverter;
import org.vedruna.futurjob.controller.dto.AdminProfileDto;
import org.vedruna.futurjob.service.AdminProfileService;

/**
 * Implementación de {@link AdminProfileController}: convierte DTO a entidad y delega en el
 * servicio, pasándole los ids de las relaciones.
 */
@CrossOrigin
@RestController
@AllArgsConstructor
public class AdminProfileControllerImpl implements AdminProfileController {

  /** Servicio con la lógica de perfiles de administrador. */
  private final AdminProfileService adminProfileService;

  /** Converter entre entidad y DTO. */
  private final AdminProfileConverter adminProfileConverter;

  /**
   * Devuelve todos los perfiles de administrador.
   *
   * <p>Obtiene los datos del servicio, los convierte a DTO y responde 200.
   *
   * @return respuesta HTTP 200 con la lista de DTOs
   */
  @Override
  public ResponseEntity<List<AdminProfileDto>> getAll() {
    return ResponseEntity.ok(
        adminProfileConverter.toDtoList(adminProfileService.getAllAdminProfiles()));
  }

  /**
   * Devuelve un perfil de administrador por su id.
   *
   * <p>Si no existe, el servicio lanza una excepción que el manejador convierte en 404.
   *
   * @param id identificador del perfil de administrador
   * @return respuesta HTTP 200 con el DTO del perfil de administrador
   */
  @Override
  public ResponseEntity<AdminProfileDto> getById(Integer id) {
    return ResponseEntity.ok(
        adminProfileConverter.toDto(adminProfileService.getAdminProfileById(id)));
  }

  /**
   * Crea un perfil de administrador nuevo.
   *
   * <p>Convierte el DTO en entidad, delega en el servicio (que resuelve las relaciones por id) y
   * responde 201.
   *
   * @param dto datos del perfil de administrador recibidos en el cuerpo de la petición, ya
   *     validados
   * @return respuesta HTTP 201 con el DTO del perfil de administrador creado
   */
  @Override
  public ResponseEntity<AdminProfileDto> create(AdminProfileDto dto) {
    AdminProfileDto created =
        adminProfileConverter.toDto(
            adminProfileService.createAdminProfile(
                adminProfileConverter.toEntity(dto), dto.getUserId()));
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  /**
   * Edita el perfil de administrador completo.
   *
   * <p>Delega en el servicio, que sustituye todos los campos del registro existente, y responde
   * 200.
   *
   * @param id identificador del perfil de administrador
   * @param dto datos del perfil de administrador recibidos en el cuerpo de la petición, ya
   *     validados
   * @return respuesta HTTP 200 con el DTO del perfil de administrador actualizado
   */
  @Override
  public ResponseEntity<AdminProfileDto> update(Integer id, AdminProfileDto dto) {
    return ResponseEntity.ok(
        adminProfileConverter.toDto(
            adminProfileService.updateAdminProfile(
                id, adminProfileConverter.toEntity(dto), dto.getUserId())));
  }

  /**
   * Borra el perfil de administrador con el id indicado.
   *
   * <p>Delega en el servicio y responde 204 sin cuerpo.
   *
   * @param id identificador del perfil de administrador
   * @return respuesta HTTP 204 sin contenido
   */
  @Override
  public ResponseEntity<Void> delete(Integer id) {
    adminProfileService.deleteAdminProfile(id);
    return ResponseEntity.noContent().build();
  }
}
