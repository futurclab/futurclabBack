package org.vedruna.futurjob.controller.impl;

import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.vedruna.futurjob.controller.BranchController;
import org.vedruna.futurjob.controller.converter.BranchConverter;
import org.vedruna.futurjob.controller.dto.BranchDto;
import org.vedruna.futurjob.service.BranchService;

/** Implementación de {@link BranchController}: convierte DTO a entidad y delega en el servicio. */
@CrossOrigin
@RestController
@AllArgsConstructor
public class BranchControllerImpl implements BranchController {

  /** Servicio con la lógica de ramas. */
  private final BranchService branchService;

  /** Converter entre entidad y DTO. */
  private final BranchConverter branchConverter;

  /**
   * Devuelve todas las ramas.
   *
   * <p>Obtiene los datos del servicio, los convierte a DTO y responde 200.
   *
   * @return respuesta HTTP 200 con la lista de DTOs
   */
  @Override
  public ResponseEntity<List<BranchDto>> getAll() {
    return ResponseEntity.ok(branchConverter.toDtoList(branchService.getAllBranches()));
  }

  /**
   * Devuelve una rama por su id.
   *
   * <p>Si no existe, el servicio lanza una excepción que el manejador convierte en 404.
   *
   * @param id identificador de la rama
   * @return respuesta HTTP 200 con el DTO de la rama
   */
  @Override
  public ResponseEntity<BranchDto> getById(Integer id) {
    return ResponseEntity.ok(branchConverter.toDto(branchService.getBranchById(id)));
  }

  /**
   * Crea una rama nueva.
   *
   * <p>Convierte el DTO en entidad, delega en el servicio (que resuelve las relaciones por id) y
   * responde 201.
   *
   * @param dto datos de la rama recibidos en el cuerpo de la petición, ya validados
   * @return respuesta HTTP 201 con el DTO de la rama creada
   */
  @Override
  public ResponseEntity<BranchDto> create(BranchDto dto) {
    BranchDto created =
        branchConverter.toDto(branchService.createBranch(branchConverter.toEntity(dto)));
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  /**
   * Edita la rama completo.
   *
   * <p>Delega en el servicio, que sustituye todos los campos del registro existente, y responde
   * 200.
   *
   * @param id identificador de la rama
   * @param dto datos de la rama recibidos en el cuerpo de la petición, ya validados
   * @return respuesta HTTP 200 con el DTO de la rama actualizada
   */
  @Override
  public ResponseEntity<BranchDto> update(Integer id, BranchDto dto) {
    return ResponseEntity.ok(
        branchConverter.toDto(branchService.updateBranch(id, branchConverter.toEntity(dto))));
  }

  /**
   * Borra la rama con el id indicado.
   *
   * <p>Delega en el servicio y responde 204 sin cuerpo.
   *
   * @param id identificador de la rama
   * @return respuesta HTTP 204 sin contenido
   */
  @Override
  public ResponseEntity<Void> delete(Integer id) {
    branchService.deleteBranch(id);
    return ResponseEntity.noContent().build();
  }
}
