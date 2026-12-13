package org.vedruna.futurjob.controller.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.vedruna.futurjob.controller.CompanyProfileController;
import org.vedruna.futurjob.controller.converter.CompanyProfileConverter;
import org.vedruna.futurjob.controller.dto.CompanyProfileDto;
import org.vedruna.futurjob.service.CompanyProfileService;

/**
 * Implementación de {@link CompanyProfileController}: convierte DTO a entidad y delega en el
 * servicio, pasándole el id del usuario.
 */
@CrossOrigin
@RestController
@AllArgsConstructor
public class CompanyProfileControllerImpl implements CompanyProfileController {

  /** Servicio con la lógica de perfiles de empresa. */
  private final CompanyProfileService companyProfileService;

  /** Converter entre entidad y DTO. */
  private final CompanyProfileConverter companyProfileConverter;

  /**
   * Devuelve todos los perfiles de empresa.
   *
   * <p>Obtiene los datos del servicio, los convierte a DTO y responde 200.
   *
   * @return respuesta HTTP 200 con la lista de DTOs
   */
  @Override
  public ResponseEntity<List<CompanyProfileDto>> getAll() {
    return ResponseEntity.ok(
        companyProfileConverter.toDtoList(companyProfileService.getAllCompanyProfiles()));
  }

  /**
   * Devuelve un perfil de empresa por su id.
   *
   * <p>Si no existe, el servicio lanza una excepción que el manejador convierte en 404.
   *
   * @param id identificador del perfil de empresa
   * @return respuesta HTTP 200 con el DTO del perfil de empresa
   */
  @Override
  public ResponseEntity<CompanyProfileDto> getById(Integer id) {
    return ResponseEntity.ok(
        companyProfileConverter.toDto(companyProfileService.getCompanyProfileById(id)));
  }

  /**
   * Crea un perfil de empresa nuevo.
   *
   * <p>Convierte el DTO en entidad, delega en el servicio (que resuelve las relaciones por id) y
   * responde 201.
   *
   * @param dto datos del perfil de empresa recibidos en el cuerpo de la petición, ya validados
   * @return respuesta HTTP 201 con el DTO del perfil de empresa creado
   */
  @Override
  public ResponseEntity<CompanyProfileDto> create(CompanyProfileDto dto) {
    CompanyProfileDto created =
        companyProfileConverter.toDto(
            companyProfileService.createCompanyProfile(
                companyProfileConverter.toEntity(dto), dto.getUserId()));
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  /**
   * Edita el perfil de empresa completo.
   *
   * <p>Delega en el servicio, que sustituye todos los campos del registro existente, y responde
   * 200.
   *
   * @param id identificador del perfil de empresa
   * @param dto datos del perfil de empresa recibidos en el cuerpo de la petición, ya validados
   * @return respuesta HTTP 200 con el DTO del perfil de empresa actualizado
   */
  @Override
  public ResponseEntity<CompanyProfileDto> update(Integer id, CompanyProfileDto dto) {
    return ResponseEntity.ok(
        companyProfileConverter.toDto(
            companyProfileService.updateCompanyProfile(
                id, companyProfileConverter.toEntity(dto), dto.getUserId())));
  }

  /**
   * Borra el perfil de empresa con el id indicado.
   *
   * <p>Delega en el servicio y responde 204 sin cuerpo.
   *
   * @param id identificador del perfil de empresa
   * @return respuesta HTTP 204 sin contenido
   */
  @Override
  public ResponseEntity<Void> delete(Integer id) {
    companyProfileService.deleteCompanyProfile(id);
    return ResponseEntity.noContent().build();
  }
}
