package org.vedruna.futurjob.controller.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.vedruna.futurjob.controller.converter.UserConverter;
import org.vedruna.futurjob.controller.dto.UserCreateDto;
import org.vedruna.futurjob.controller.dto.UserDto;
import org.vedruna.futurjob.controller.dto.UserUpdateDto;
import org.vedruna.futurjob.persistance.model.UserEntity;
import org.vedruna.futurjob.service.UserService;

@ExtendWith(MockitoExtension.class)
class UserControllerImplTest {

    @Mock
    private UserService service;

    @Mock
    private UserConverter converter;

    @InjectMocks
    private UserControllerImpl controller;

    @Test
    void getAll_returns200WithDtos() {
        List<UserEntity> entities = List.of(new UserEntity());
        List<UserDto> dtos = List.of(new UserDto());
        when(service.getAllUsers()).thenReturn(entities);
        when(converter.toDtoList(entities)).thenReturn(dtos);

        ResponseEntity<List<UserDto>> response = controller.getAll();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(dtos, response.getBody());
    }

    @Test
    void getById_returns200WithDto() {
        UserEntity entity = new UserEntity();
        UserDto dto = new UserDto();
        when(service.getUserById(1)).thenReturn(entity);
        when(converter.toDto(entity)).thenReturn(dto);

        ResponseEntity<UserDto> response = controller.getById(1);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(dto, response.getBody());
    }

    @Test
    void create_returns201WithCreatedDto() {
        UserCreateDto input = new UserCreateDto();
        input.setRolId(2);
        UserEntity toSave = new UserEntity();
        UserEntity saved = new UserEntity();
        UserDto output = new UserDto();
        when(converter.createToEntity(input)).thenReturn(toSave);
        when(service.createUser(toSave, 2)).thenReturn(saved);
        when(converter.toDto(saved)).thenReturn(output);

        ResponseEntity<UserDto> response = controller.create(input);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSame(output, response.getBody());
    }

    @Test
    void update_returns200WithUpdatedDto() {
        UserUpdateDto input = new UserUpdateDto();
        input.setRolId(2);
        UserEntity incoming = new UserEntity();
        UserEntity updated = new UserEntity();
        UserDto output = new UserDto();
        when(converter.updateToEntity(input)).thenReturn(incoming);
        when(service.updateUser(10, incoming, 2)).thenReturn(updated);
        when(converter.toDto(updated)).thenReturn(output);

        ResponseEntity<UserDto> response = controller.update(10, input);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(output, response.getBody());
    }

    @Test
    void delete_returns204AndDelegatesToService() {
        ResponseEntity<Void> response = controller.delete(1);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(service).deleteUser(1);
    }
}