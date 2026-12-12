package org.vedruna.futurjob.controller.converter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.vedruna.futurjob.controller.dto.UserCreateDto;
import org.vedruna.futurjob.controller.dto.UserDto;
import org.vedruna.futurjob.controller.dto.UserUpdateDto;
import org.vedruna.futurjob.persistance.model.RolEntity;
import org.vedruna.futurjob.persistance.model.UserEntity;

/** Tests de los métodos de administración de {@link UserConverter}. */
class UserConverterAdminTest {

    private UserConverter converter;

    @BeforeEach
    void setUp() {
        converter = new UserConverterImpl();
    }

    @Test
    void toDtoList_mapsEveryElementWithoutPassword() {
        RolEntity rol = new RolEntity();
        rol.setRolName("USER");
        UserEntity user = new UserEntity();
        user.setUserId(1);
        user.setUsername("john");
        user.setPassword("secret");
        user.setUserRol(rol);

        List<UserDto> dtos = converter.toDtoList(List.of(user));

        assertEquals(1, dtos.size());
        assertEquals(1, dtos.get(0).getUserId());
        assertEquals("john", dtos.get(0).getUsername());
        assertEquals("USER", dtos.get(0).getUserRolName());
    }

    @Test
    void toDtoList_nullList_returnsNull() {
        assertNull(converter.toDtoList(null));
    }

    @Test
    void createToEntity_mapsCredentialsAndIgnoresTheRest() {
        UserCreateDto dto = new UserCreateDto();
        dto.setUsername("john");
        dto.setEmail("john@example.com");
        dto.setPassword("rawPassword");
        dto.setRolId(2);

        UserEntity entity = converter.createToEntity(dto);

        assertNotNull(entity);
        assertEquals("john", entity.getUsername());
        assertEquals("john@example.com", entity.getEmail());
        assertEquals("rawPassword", entity.getPassword());
        assertNull(entity.getUserId());
        assertNull(entity.getUserRol());
        assertNull(entity.getIsLocked());
        assertNull(entity.getIsEnabled());
        assertNull(entity.getCreateDate());
    }

    @Test
    void createToEntity_nullDto_returnsNull() {
        assertNull(converter.createToEntity(null));
    }

    @Test
    void updateToEntity_mapsAllEditableFields() {
        UserUpdateDto dto = new UserUpdateDto();
        dto.setUsername("john");
        dto.setEmail("john@example.com");
        dto.setPassword("newPassword");
        dto.setRolId(2);
        dto.setIsLocked(true);
        dto.setIsEnabled(false);
        dto.setAccountExpirationDate(LocalDate.of(2030, 1, 1));
        dto.setCredentialsExpirationDate(LocalDate.of(2029, 1, 1));

        UserEntity entity = converter.updateToEntity(dto);

        assertNotNull(entity);
        assertEquals("john", entity.getUsername());
        assertEquals("john@example.com", entity.getEmail());
        assertEquals("newPassword", entity.getPassword());
        assertTrue(entity.getIsLocked());
        assertFalse(entity.getIsEnabled());
        assertEquals(LocalDate.of(2030, 1, 1), entity.getAccountExpirationDate());
        assertEquals(LocalDate.of(2029, 1, 1), entity.getCredentialsExpirationDate());
        assertNull(entity.getUserId());
        assertNull(entity.getUserRol());
        assertNull(entity.getCreateDate());
    }

    @Test
    void updateToEntity_nullDto_returnsNull() {
        assertNull(converter.updateToEntity(null));
    }
}