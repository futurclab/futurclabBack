package org.vedruna.futurjob.controller.converter;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.vedruna.futurjob.controller.dto.UserCreateDto;
import org.vedruna.futurjob.controller.dto.UserDto;
import org.vedruna.futurjob.controller.dto.UserUpdateDto;
import org.vedruna.futurjob.controller.dto.authdto.LoginRequestDto;
import org.vedruna.futurjob.controller.dto.authdto.RegisterRequestDto;
import org.vedruna.futurjob.persistance.model.UserEntity;

/**
 * Convierte entre {@link UserEntity} y los distintos DTO de usuario (respuesta, login, registro y
 * administración). MapStruct genera la implementación y la registra como bean de Spring.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserConverter {

  /**
   * Convierte un usuario en su DTO de respuesta, que nunca incluye la contraseña.
   *
   * @param user entidad a convertir.
   * @return DTO con el nombre del rol en lugar de la entidad {@code Rol}.
   */
  @Mapping(source = "userRol.rolName", target = "userRolName")
  UserDto toDto(UserEntity user);

  /**
   * Convierte una lista de usuarios en una lista de DTOs de respuesta.
   *
   * @param users entidades a convertir.
   * @return lista de DTOs.
   */
  List<UserDto> toDtoList(List<UserEntity> users);

  /**
   * Convierte la petición de login en una entidad con el usuario y la contraseña.
   *
   * @param request datos de login.
   * @return entidad con las credenciales.
   */
  UserEntity loginToEntity(LoginRequestDto request);

  /**
   * Convierte la petición de registro en una entidad.
   *
   * @param request datos de registro.
   * @return entidad con los datos recibidos.
   */
  UserEntity registerToEntity(RegisterRequestDto request);

  /**
   * Convierte el DTO de creación de un administrador en entidad. El servicio asigna el rol, las
   * fechas y los indicadores de cuenta, y cifra la contraseña.
   *
   * @param dto datos del nuevo usuario.
   * @return entidad con nombre de usuario, email y contraseña en claro.
   */
  @Mapping(target = "userId", ignore = true)
  @Mapping(target = "createDate", ignore = true)
  @Mapping(target = "accountExpirationDate", ignore = true)
  @Mapping(target = "isLocked", ignore = true)
  @Mapping(target = "credentialsExpirationDate", ignore = true)
  @Mapping(target = "isEnabled", ignore = true)
  @Mapping(target = "userRol", ignore = true)
  UserEntity createToEntity(UserCreateDto dto);

  /**
   * Convierte el DTO de edición de un administrador en entidad. El servicio asigna el rol y cifra
   * la contraseña si se ha enviado.
   *
   * @param dto nuevos datos del usuario.
   * @return entidad con los datos recibidos, sin id, fecha de alta ni rol.
   */
  @Mapping(target = "userId", ignore = true)
  @Mapping(target = "createDate", ignore = true)
  @Mapping(target = "userRol", ignore = true)
  UserEntity updateToEntity(UserUpdateDto dto);
}
