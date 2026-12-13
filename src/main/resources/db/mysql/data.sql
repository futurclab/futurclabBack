USE futurclab;

INSERT INTO
    rol (idRol, Nombre)
VALUES (1, 'ADMIN'),
    (2, 'USER'),
    (3, 'STUDENT'),
    (4, 'COMPANY');

INSERT INTO
    usuario (
        idUsuario,
        gmail,
        contrasena,
        activo,
        fecha_inscrito,
        Rol_idRol,
        bloqueado,
        fecha_expiracion_cuenta,
        fecha_expiracion_credenciales,
        nombre_usuario
    )
VALUES (
        1,
        'admin@localhost.es',
        '$2a$10$8vnKWH.lMbjuKq2oGUfrvOdbQ0ab0GqTzpjYRs0s3PssZny3E4DHW',
        1,
        '2025-10-30',
        1,
        0,
        '2999-12-31',
        '2999-12-31',
        'admin'
    );

INSERT INTO
    rama (nombre)
VALUES (
        'Servicios Socioculturales y a la Comunidad'
    ),
    (
        'Informatica y Comunicaciones'
    ),
    ('Sanidad');

INSERT INTO
    ciclo (nombre, Rama_idRama)
VALUES ('Integracion Social', 1),
    (
        'Desarrollo de Aplicaciones Multiplataforma',
        2
    ),
    (
        'Cuidados Auxiliares de Enfermeria',
        3
    );