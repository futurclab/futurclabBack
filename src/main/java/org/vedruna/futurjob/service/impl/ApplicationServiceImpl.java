package org.vedruna.futurjob.service.impl;

import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.vedruna.futurjob.persistance.exception.DuplicateResourceException;
import org.vedruna.futurjob.persistance.exception.InvalidOperationException;
import org.vedruna.futurjob.persistance.exception.ResourceNotFoundException;
import org.vedruna.futurjob.persistance.model.ApplicationEntity;
import org.vedruna.futurjob.persistance.model.OfferEntity;
import org.vedruna.futurjob.persistance.model.StudentProfileEntity;
import org.vedruna.futurjob.persistance.model.UserEntity;
import org.vedruna.futurjob.persistance.repository.ApplicationRepository;
import org.vedruna.futurjob.persistance.repository.OfferRepository;
import org.vedruna.futurjob.persistance.repository.StudentProfileRepository;
import org.vedruna.futurjob.service.ApplicationService;

/**
 * Implementación de {@link ApplicationService}.
 *
 * <p>{@code @Slf4j}: habilita el logger {@code log} (Lombok). {@code @Service}: la registra como
 * bean de servicio. {@code @AllArgsConstructor}: genera el constructor para inyectar los
 * repositorios.
 */
@Slf4j
@Service
@AllArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {

  /** Estado de una oferta que admite solicitudes. */
  static final String OFFER_OPEN = "ABIERTA";

  /** Estado de moderación necesario para que una oferta sea visible y admita solicitudes. */
  static final String MODERATION_APPROVED = "APROBADA";

  /** Estado inicial de toda solicitud. */
  static final String PENDING = "PENDIENTE";

  /** Estado de una solicitud aceptada por la empresa. */
  static final String ACCEPTED = "ACEPTADA";

  /** Estado de una solicitud rechazada por la empresa. */
  static final String REJECTED = "RECHAZADA";

  /** Nombre del rol de administrador, que puede responder a cualquier solicitud. */
  static final String ADMIN_ROLE = "ADMIN";

  /** Repositorio de solicitudes. */
  private final ApplicationRepository applicationRepository;

  /** Repositorio para comprobar que existe la oferta a la que se postula. */
  private final OfferRepository offerRepository;

  /** Repositorio para comprobar que existe el estudiante que se postula. */
  private final StudentProfileRepository studentProfileRepository;

  /**
   * Devuelve todas las solicitudes.
   *
   * @return lista con todas las solicitudes
   */
  @Override
  public List<ApplicationEntity> getAllApplications() {
    log.info("Listando todos los registros de solicitudes");
    return applicationRepository.findAll();
  }

  /**
   * Busca una solicitud por su identificador.
   *
   * @param id identificador de la solicitud
   * @return la solicitud encontrada
   * @throws ResourceNotFoundException si no existe una solicitud con ese id
   */
  @Override
  public ApplicationEntity getApplicationById(Integer id) {
    log.info("Buscando una solicitud con id {}", id);
    return applicationRepository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Solicitud", id));
  }

  /**
   * Crea una solicitud nueva.
   *
   * <p>Lógica: rechaza la operación si el estudiante ya había solicitado esa oferta en otra
   * solicitud; busca por id la oferta y el estudiante y los asigna; y guarda el registro.
   *
   * @param application datos de la solicitud (los campos a guardar)
   * @param offerId id de la oferta
   * @param studentId id del perfil de estudiante
   * @return la solicitud guardada
   * @throws DuplicateResourceException si el estudiante ya había solicitado esa oferta en otra
   *     solicitud
   * @throws ResourceNotFoundException si no existe la oferta o el estudiante
   */
  @Override
  public ApplicationEntity createApplication(
      ApplicationEntity application, Integer offerId, Integer studentId) {
    log.info("Creando una solicitud");
    ensureNotAlreadyApplied(offerId, studentId, null);
    assignRelations(application, offerId, studentId);
    return applicationRepository.save(application);
  }

  /**
   * Edita la solicitud completo.
   *
   * <p>Lógica: busca la solicitud existente; rechaza la operación si el estudiante ya había
   * solicitado esa oferta en otra solicitud; copia los campos recibidos sobre el registro
   * existente; vuelve a asignar por id la oferta y el estudiante; y guarda los cambios.
   *
   * @param id identificador de la solicitud
   * @param application datos de la solicitud (los campos a guardar)
   * @param offerId id de la oferta
   * @param studentId id del perfil de estudiante
   * @return la solicitud actualizada
   * @throws ResourceNotFoundException si no existe una solicitud con ese id o no existe la oferta o
   *     el estudiante
   * @throws DuplicateResourceException si el estudiante ya había solicitado esa oferta en otra
   *     solicitud
   */
  @Override
  public ApplicationEntity updateApplication(
      Integer id, ApplicationEntity application, Integer offerId, Integer studentId) {
    log.info("Editando una solicitud con id {}", id);
    ApplicationEntity existing = getApplicationById(id);
    ensureNotAlreadyApplied(offerId, studentId, id);
    existing.setApplicationDate(application.getApplicationDate());
    existing.setStatus(application.getStatus());
    existing.setMessage(application.getMessage());
    assignRelations(existing, offerId, studentId);
    return applicationRepository.save(existing);
  }

  /**
   * Borra la solicitud con el id indicado.
   *
   * @param id identificador de la solicitud
   * @throws ResourceNotFoundException si no existe una solicitud con ese id
   */
  @Override
  public void deleteApplication(Integer id) {
    log.info("Borrando una solicitud con id {}", id);
    applicationRepository.delete(getApplicationById(id));
  }

  /**
   * Comprueba que el estudiante no haya solicitado ya esa oferta (en otra solicitud distinta de la
   * que se edita).
   *
   * @param offerId id de la oferta.
   * @param studentId id del perfil de estudiante.
   * @param currentId id de la solicitud que se está editando, o {@code null} si se está creando.
   * @throws DuplicateResourceException si el estudiante ya solicitó esa oferta.
   */
  private void ensureNotAlreadyApplied(Integer offerId, Integer studentId, Integer currentId) {
    applicationRepository
        .findByOfferOfferIdAndStudentStudentProfileId(offerId, studentId)
        .filter(found -> !found.getApplicationId().equals(currentId))
        .ifPresent(
            found -> {
              throw new DuplicateResourceException(
                  "Solicitud", "oferta y estudiante", offerId + " / " + studentId);
            });
  }

  /**
   * Busca las relaciones por id y las asigna al registro.
   *
   * @param application registro al que se asignan las relaciones.
   * @param offerId id de la oferta a la que se postula.
   * @param studentId id de el estudiante que se postula.
   * @throws ResourceNotFoundException si alguna de las relaciones no existe.
   */
  private void assignRelations(ApplicationEntity application, Integer offerId, Integer studentId) {
    application.setOffer(
        offerRepository
            .findById(offerId)
            .orElseThrow(() -> new ResourceNotFoundException("Oferta", offerId)));
    application.setStudent(
        studentProfileRepository
            .findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException("Perfil de estudiante", studentId)));
  }

  /**
   * Un estudiante se postula a una oferta.
   *
   * <p>Obtiene el perfil del estudiante a partir del usuario autenticado, comprueba que la oferta
   * está {@code ABIERTA} y {@code APROBADA} y que no se había postulado ya, y crea la solicitud
   * {@code PENDIENTE} con la fecha de hoy.
   *
   * @param user usuario autenticado, que debe tener perfil de estudiante.
   * @param offerId id de la oferta a la que se postula.
   * @param message mensaje del estudiante a la empresa.
   * @return solicitud creada.
   * @throws ResourceNotFoundException si el usuario no tiene perfil de estudiante o la oferta no
   *     existe.
   * @throws InvalidOperationException si la oferta no está abierta y aprobada.
   * @throws DuplicateResourceException si ya se había postulado a esa oferta.
   */
  @Override
  @Transactional
  public ApplicationEntity applyToOffer(UserEntity user, Integer offerId, String message) {
    log.info("El usuario '{}' se postula a la oferta {}", user.getUsername(), offerId);

    StudentProfileEntity student =
        studentProfileRepository
            .findByUserUserId(user.getUserId())
            .orElseThrow(
                () ->
                    new ResourceNotFoundException(
                        "El usuario '" + user.getUsername() + "' no tiene perfil de estudiante"));

    OfferEntity offer =
        offerRepository
            .findById(offerId)
            .orElseThrow(() -> new ResourceNotFoundException("Oferta", offerId));

    if (!OFFER_OPEN.equals(offer.getStatus())
        || !MODERATION_APPROVED.equals(offer.getModerationStatus())) {
      log.warn("Postulación rechazada: la oferta {} no está abierta y aprobada", offerId);
      throw new InvalidOperationException("La oferta no está abierta a solicitudes.");
    }

    ensureNotAlreadyApplied(offerId, student.getStudentProfileId(), null);

    ApplicationEntity application = new ApplicationEntity();
    application.setApplicationDate(LocalDate.now());
    application.setStatus(PENDING);
    application.setMessage(message);
    application.setOffer(offer);
    application.setStudent(student);

    return applicationRepository.save(application);
  }

  /**
   * Acepta o rechaza una solicitud pendiente.
   *
   * <p>Solo puede hacerlo un administrador o la empresa dueña de la oferta. La solicitud debe estar
   * {@code PENDIENTE}; una vez respondida ya no se puede cambiar.
   *
   * @param user usuario autenticado que responde.
   * @param applicationId id de la solicitud.
   * @param newStatus nuevo estado: {@code ACEPTADA} o {@code RECHAZADA}.
   * @return solicitud actualizada.
   * @throws ResourceNotFoundException si la solicitud no existe.
   * @throws AccessDeniedException si el usuario no es admin ni la empresa dueña de la oferta.
   * @throws InvalidOperationException si la solicitud ya fue respondida o el estado no es válido.
   */
  @Override
  @Transactional
  public ApplicationEntity respondToApplication(
      UserEntity user, Integer applicationId, String newStatus) {
    log.info(
        "El usuario '{}' responde la solicitud {} con '{}'",
        user.getUsername(),
        applicationId,
        newStatus);

    ApplicationEntity application = getApplicationById(applicationId);

    boolean isAdmin =
        user.getUserRol() != null && ADMIN_ROLE.equals(user.getUserRol().getRolName());
    boolean isOwner =
        user.getUserId() != null
            && user.getUserId().equals(application.getOffer().getCompany().getUser().getUserId());

    if (!isAdmin && !isOwner) {
      log.warn(
          "El usuario '{}' intentó responder la solicitud {} sin ser dueño de la oferta",
          user.getUsername(),
          applicationId);
      throw new AccessDeniedException("Solo la empresa dueña de la oferta puede responder.");
    }

    if (!ACCEPTED.equals(newStatus) && !REJECTED.equals(newStatus)) {
      throw new InvalidOperationException("El nuevo estado debe ser ACEPTADA o RECHAZADA.");
    }

    if (!PENDING.equals(application.getStatus())) {
      log.warn("La solicitud {} ya estaba respondida ({})", applicationId, application.getStatus());
      throw new InvalidOperationException("La solicitud ya fue respondida.");
    }

    application.setStatus(newStatus);
    return applicationRepository.save(application);
  }
}
