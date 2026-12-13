SET FOREIGN_KEY_CHECKS = 0;

DROP DATABASE IF EXISTS futurclab;

CREATE DATABASE futurclab DEFAULT CHARACTER SET utf8mb4;

USE futurclab;

CREATE TABLE centro (
    idCentro INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    ciudad VARCHAR(100) NOT NULL,
    email_contacto VARCHAR(150) NOT NULL,
    PRIMARY KEY (idCentro),
    UNIQUE INDEX nombre_UNIQUE (nombre)
) ENGINE = InnoDB;

CREATE TABLE rama (
    idRama INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    PRIMARY KEY (idRama),
    UNIQUE INDEX nombre_UNIQUE (nombre)
) ENGINE = InnoDB;

CREATE TABLE ciclo (
    idCiclo INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(150) NOT NULL,
    Rama_idRama INT NOT NULL,
    PRIMARY KEY (idCiclo),
    UNIQUE INDEX nombre_UNIQUE (nombre),
    CONSTRAINT fk_Ciclo_Rama1 FOREIGN KEY (Rama_idRama) REFERENCES rama (idRama)
) ENGINE = InnoDB;

CREATE TABLE habilidad (
    idHabilidad INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    PRIMARY KEY (idHabilidad),
    UNIQUE INDEX nombre_UNIQUE (nombre)
) ENGINE = InnoDB;

CREATE TABLE rol (
    idRol INT NOT NULL AUTO_INCREMENT,
    Nombre VARCHAR(45) NOT NULL,
    PRIMARY KEY (idRol),
    UNIQUE INDEX Nombre_UNIQUE (Nombre)
) ENGINE = InnoDB;

CREATE TABLE usuario (
    idUsuario INT NOT NULL AUTO_INCREMENT,
    gmail VARCHAR(150) NOT NULL,
    contrasena VARCHAR(255) NOT NULL,
    activo TINYINT(1) NOT NULL,
    fecha_inscrito DATE NOT NULL,
    Rol_idRol INT NOT NULL,
    bloqueado TINYINT(1) NOT NULL,
    fecha_expiracion_cuenta DATE NOT NULL,
    fecha_expiracion_credenciales DATE NOT NULL,
    nombre_usuario VARCHAR(45) NOT NULL,
    PRIMARY KEY (idUsuario),
    UNIQUE INDEX gmail_UNIQUE (gmail),
    UNIQUE INDEX nombre_usuario_UNIQUE (nombre_usuario),
    CONSTRAINT fk_Usuario_Rol1 FOREIGN KEY (Rol_idRol) REFERENCES rol (idRol)
) ENGINE = InnoDB;

CREATE TABLE perfil_estudiantes (
    idPerfil_Estudiantes INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(255) NOT NULL,
    apellido VARCHAR(255) NOT NULL,
    cv_archivo VARCHAR(200) NOT NULL,
    ciudad VARCHAR(255) NOT NULL,
    disponibilidad_horaria VARCHAR(100) NOT NULL,
    presentacion TEXT NOT NULL,
    Usuario_idUsuario INT NOT NULL,
    Ciclo_idCiclo INT NOT NULL,
    Centro_idCentro INT NOT NULL,
    PRIMARY KEY (idPerfil_Estudiantes),
    UNIQUE INDEX Usuario_UNIQUE (Usuario_idUsuario),
    CONSTRAINT fk_Perfil_Estudiantes_Centro1 FOREIGN KEY (Centro_idCentro) REFERENCES centro (idCentro),
    CONSTRAINT fk_Perfil_Estudiantes_Ciclo1 FOREIGN KEY (Ciclo_idCiclo) REFERENCES ciclo (idCiclo),
    CONSTRAINT fk_Perfil_Estudiantes_Usuario1 FOREIGN KEY (Usuario_idUsuario) REFERENCES usuario (idUsuario)
) ENGINE = InnoDB;

CREATE TABLE estudiante_habilidad (
    Habilidad_idHabilidad INT NOT NULL,
    Perfil_Estudiantes_idPerfil_Estudiantes INT NOT NULL,
    PRIMARY KEY (
        Habilidad_idHabilidad,
        Perfil_Estudiantes_idPerfil_Estudiantes
    ),
    CONSTRAINT fk_EH_Habilidad FOREIGN KEY (Habilidad_idHabilidad) REFERENCES habilidad (idHabilidad),
    CONSTRAINT fk_EH_Perfil FOREIGN KEY (
        Perfil_Estudiantes_idPerfil_Estudiantes
    ) REFERENCES perfil_estudiantes (idPerfil_Estudiantes)
) ENGINE = InnoDB;

CREATE TABLE perfil_empresa (
    idPerfil_Empresa INT NOT NULL AUTO_INCREMENT,
    Nombre VARCHAR(255) NOT NULL,
    sector VARCHAR(255) NOT NULL,
    sitio_web VARCHAR(255) NOT NULL,
    ciudad VARCHAR(255) NOT NULL,
    descripcion TEXT NOT NULL,
    cif VARCHAR(15) NOT NULL,
    telefono VARCHAR(45) NOT NULL,
    direccion VARCHAR(255) NOT NULL,
    Usuario_idUsuario INT NOT NULL,
    PRIMARY KEY (idPerfil_Empresa),
    UNIQUE INDEX Nombre_UNIQUE (Nombre),
    UNIQUE INDEX sitio_web_UNIQUE (sitio_web),
    UNIQUE INDEX cif_UNIQUE (cif),
    UNIQUE INDEX telefono_UNIQUE (telefono),
    UNIQUE INDEX Usuario_UNIQUE (Usuario_idUsuario),
    CONSTRAINT fk_Perfil_Empresa_Usuario FOREIGN KEY (Usuario_idUsuario) REFERENCES usuario (idUsuario)
) ENGINE = InnoDB;

CREATE TABLE oferta (
    idOferta INT NOT NULL AUTO_INCREMENT,
    titulo VARCHAR(255) NOT NULL,
    descripcion TEXT NOT NULL,
    tarea TEXT NOT NULL,
    requisito TEXT NOT NULL,
    ciudad VARCHAR(255) NOT NULL,
    remuneracion TINYINT(1) NOT NULL,
    fecha_publicacion DATE NOT NULL,
    horario VARCHAR(50) NOT NULL,
    estado VARCHAR(255) NOT NULL,
    estado_moredacion VARCHAR(255) NOT NULL,
    Rama_idRama INT NOT NULL,
    Perfil_Empresa_idPerfil_Empresa INT NOT NULL,
    salario DECIMAL(8, 2) NULL,
    PRIMARY KEY (idOferta),
    CONSTRAINT fk_Oferta_Perfil_Empresa1 FOREIGN KEY (
        Perfil_Empresa_idPerfil_Empresa
    ) REFERENCES perfil_empresa (idPerfil_Empresa),
    CONSTRAINT fk_Oferta_Rama1 FOREIGN KEY (Rama_idRama) REFERENCES rama (idRama)
) ENGINE = InnoDB;

CREATE TABLE perfil_administradores (
    idPerfil_Administradores INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(255) NOT NULL,
    apellido VARCHAR(255) NOT NULL,
    Usuario_idUsuario INT NOT NULL,
    PRIMARY KEY (idPerfil_Administradores),
    UNIQUE INDEX Usuario_UNIQUE (Usuario_idUsuario),
    CONSTRAINT fk_Perfil_Administradores_Usuario1 FOREIGN KEY (Usuario_idUsuario) REFERENCES usuario (idUsuario)
) ENGINE = InnoDB;

CREATE TABLE solicitudes (
    idSolicitud INT NOT NULL AUTO_INCREMENT,
    fecha_solicitud DATE NOT NULL,
    estado VARCHAR(255) NOT NULL,
    mensaje TEXT NOT NULL,
    Oferta_idOferta INT NOT NULL,
    Perfil_Estudiantes_idPerfil_Estudiantes INT NOT NULL,
    PRIMARY KEY (idSolicitud),
    UNIQUE INDEX uq_solicitud (
        Oferta_idOferta,
        Perfil_Estudiantes_idPerfil_Estudiantes
    ),
    CONSTRAINT fk_Solicitudes_Oferta1 FOREIGN KEY (Oferta_idOferta) REFERENCES oferta (idOferta),
    CONSTRAINT fk_Solicitudes_Perfil_Estudiantes1 FOREIGN KEY (
        Perfil_Estudiantes_idPerfil_Estudiantes
    ) REFERENCES perfil_estudiantes (idPerfil_Estudiantes)
) ENGINE = InnoDB;

SET FOREIGN_KEY_CHECKS = 1;