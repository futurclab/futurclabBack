package org.vedruna.futurjob.service;

import java.util.List;
import org.vedruna.futurjob.persistance.model.ApplicationEntity;
import org.vedruna.futurjob.persistance.model.UserEntity;

/** Lógica de negocio de solicitudes. */
public interface ApplicationService {

  /**
   * Devuelve todos los registros.
   *
   * @return lista de registros (vacía si no hay ninguno).
   */
  List<ApplicationEntity> getAllApplications();

  /**
   * Busca un registro por su id.
   *
   * @param id identificador del registro.
   * @return el registro encontrado.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si no existe.
   */
  ApplicationEntity getApplicationById(Integer id);

  /**
   * Crea un registro nuevo asociado a sus relaciones.
   *
   * @param application datos del registro.
   * @param offerId id de la oferta a la que se postula.
   * @param studentId id de el estudiante que se postula.
   * @return el registro guardado, con su id generado.
   * @throws org.vedruna.futurjob.persistance.exception.DuplicateResourceException si ya existe un
   *     registro equivalente.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si alguna relación
   *     no existe.
   */
  ApplicationEntity createApplication(
      ApplicationEntity application, Integer offerId, Integer studentId);

  /**
   * Edita un registro completo.
   *
   * @param id identificador del registro a editar.
   * @param application nuevos datos del registro.
   * @param offerId id de la oferta a la que se postula.
   * @param studentId id de el estudiante que se postula.
   * @return el registro actualizado.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si el registro o
   *     alguna relación no existen.
   * @throws org.vedruna.futurjob.persistance.exception.DuplicateResourceException si ya existe otro
   *     registro equivalente.
   */
  ApplicationEntity updateApplication(
      Integer id, ApplicationEntity application, Integer offerId, Integer studentId);

  /**
   * Borra un registro.
   *
   * @param id identificador del registro a borrar.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si no existe.
   */
  void deleteApplication(Integer id);

  /**
   * Un estudiante se postula a una oferta. Crea la solicitud en estado {@code PENDIENTE} con la
   * fecha de hoy.
   *
   * @param user usuario autenticado, que debe tener perfil de estudiante.
   * @param offerId id de la oferta a la que se postula.
   * @param message mensaje del estudiante a la empresa.
   * @return solicitud creada.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si el usuario no
   *     tiene perfil de estudiante o la oferta no existe.
   * @throws org.vedruna.futurjob.persistance.exception.InvalidOperationException si la oferta no
   *     está abierta y aprobada.
   * @throws org.vedruna.futurjob.persistance.exception.DuplicateResourceException si ya se había
   *     postulado a esa oferta.
   */
  ApplicationEntity applyToOffer(UserEntity user, Integer offerId, String message);

  /**
   * La empresa dueña de la oferta (o un administrador) acepta o rechaza una solicitud pendiente.
   *
   * @param user usuario autenticado que responde.
   * @param applicationId id de la solicitud.
   * @param newStatus nuevo estado: {@code ACEPTADA} o {@code RECHAZADA}.
   * @return solicitud actualizada.
   * @throws org.vedruna.futurjob.persistance.exception.ResourceNotFoundException si la solicitud no
   *     existe.
   * @throws org.springframework.security.access.AccessDeniedException si el usuario no es admin ni
   *     la empresa dueña de la oferta.
   * @throws org.vedruna.futurjob.persistance.exception.InvalidOperationException si la solicitud ya
   *     fue respondida o el nuevo estado no es válido.
   */
  ApplicationEntity respondToApplication(UserEntity user, Integer applicationId, String newStatus);
}
