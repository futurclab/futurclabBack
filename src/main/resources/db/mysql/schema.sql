-- MySQL Workbench Forward Engineering

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- -----------------------------------------------------
-- Schema mydb
-- -----------------------------------------------------
-- -----------------------------------------------------
-- Schema futurclab
-- -----------------------------------------------------

-- -----------------------------------------------------
-- Schema futurclab
-- -----------------------------------------------------
CREATE SCHEMA IF NOT EXISTS `futurclab` DEFAULT CHARACTER SET utf8mb3 ;
USE `futurclab` ;

-- -----------------------------------------------------
-- Table `futurclab`.`centro`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `futurclab`.`centro` (
  `idCentro` INT NOT NULL,
  `nombre` VARCHAR(45) NOT NULL,
  `ciudad` VARCHAR(45) NOT NULL,
  `email_contacto` VARCHAR(45) NOT NULL,
  PRIMARY KEY (`idCentro`),
  UNIQUE INDEX `nombre_UNIQUE` (`nombre` ASC) VISIBLE)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `futurclab`.`rama`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `futurclab`.`rama` (
  `idRama` INT NOT NULL,
  `nombre` VARCHAR(45) NOT NULL,
  PRIMARY KEY (`idRama`),
  UNIQUE INDEX `nombre_UNIQUE` (`nombre` ASC) VISIBLE)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `futurclab`.`ciclo`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `futurclab`.`ciclo` (
  `idCiclo` INT NOT NULL,
  `nombre` VARCHAR(45) NOT NULL,
  `Rama_idRama` INT NOT NULL,
  PRIMARY KEY (`idCiclo`),
  UNIQUE INDEX `nombre_UNIQUE` (`nombre` ASC) VISIBLE,
  INDEX `fk_Ciclo_Rama1_idx` (`Rama_idRama` ASC) VISIBLE,
  CONSTRAINT `fk_Ciclo_Rama1`
    FOREIGN KEY (`Rama_idRama`)
    REFERENCES `futurclab`.`rama` (`idRama`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `futurclab`.`habilidad`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `futurclab`.`habilidad` (
  `idHabilidad` INT NOT NULL,
  `nombre` VARCHAR(45) NOT NULL,
  PRIMARY KEY (`idHabilidad`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `futurclab`.`rol`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `futurclab`.`rol` (
  `idRol` INT NOT NULL,
  `Nombre` VARCHAR(45) NOT NULL,
  PRIMARY KEY (`idRol`),
  UNIQUE INDEX `Nombre_UNIQUE` (`Nombre` ASC) VISIBLE)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `futurclab`.`usuario`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `futurclab`.`usuario` (
  `idUsuario` INT NOT NULL,
  `gmail` VARCHAR(45) NOT NULL,
  `contrasena` VARCHAR(45) NOT NULL,
  `activo` TINYINT(1) NOT NULL,
  `fecha_inscrito` DATE NOT NULL,
  `Rol_idRol` INT NOT NULL,
  `bloqueado` TINYINT(1) NOT NULL,
  `fecha_expiracion_cuenta` DATE NOT NULL,
  `fecha_expiracion_credenciales` DATE NOT NULL,
  `nombre_usuario` VARCHAR(45) NOT NULL,
  PRIMARY KEY (`idUsuario`),
  UNIQUE INDEX `gmail_UNIQUE` (`gmail` ASC) VISIBLE,
  UNIQUE INDEX `nombre_usuario_UNIQUE` (`nombre_usuario` ASC) VISIBLE,
  INDEX `fk_Usuario_Rol1_idx` (`Rol_idRol` ASC) VISIBLE,
  CONSTRAINT `fk_Usuario_Rol1`
    FOREIGN KEY (`Rol_idRol`)
    REFERENCES `futurclab`.`rol` (`idRol`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `futurclab`.`perfil_estudiantes`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `futurclab`.`perfil_estudiantes` (
  `idPerfil_Estudiantes` INT NOT NULL,
  `nombre` VARCHAR(45) NOT NULL,
  `apellido` VARCHAR(45) NOT NULL,
  `cv_archivo` VARCHAR(200) NOT NULL,
  `ciudad` VARCHAR(45) NOT NULL,
  `disponibilidad_horaria` VARCHAR(100) NOT NULL,
  `presentacion` TEXT NOT NULL,
  `Usuario_idUsuario` INT NOT NULL,
  `Ciclo_idCiclo` INT NOT NULL,
  `Centro_idCentro` INT NOT NULL,
  PRIMARY KEY (`idPerfil_Estudiantes`),
  INDEX `fk_Perfil_Estudiantes_Usuario1_idx` (`Usuario_idUsuario` ASC) VISIBLE,
  INDEX `fk_Perfil_Estudiantes_Ciclo1_idx` (`Ciclo_idCiclo` ASC) VISIBLE,
  INDEX `fk_Perfil_Estudiantes_Centro1_idx` (`Centro_idCentro` ASC) VISIBLE,
  CONSTRAINT `fk_Perfil_Estudiantes_Centro1`
    FOREIGN KEY (`Centro_idCentro`)
    REFERENCES `futurclab`.`centro` (`idCentro`),
  CONSTRAINT `fk_Perfil_Estudiantes_Ciclo1`
    FOREIGN KEY (`Ciclo_idCiclo`)
    REFERENCES `futurclab`.`ciclo` (`idCiclo`),
  CONSTRAINT `fk_Perfil_Estudiantes_Usuario1`
    FOREIGN KEY (`Usuario_idUsuario`)
    REFERENCES `futurclab`.`usuario` (`idUsuario`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `futurclab`.`estudiante_habilidad`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `futurclab`.`estudiante_habilidad` (
  `Habilidad_idHabilidad` INT NOT NULL,
  `Perfil_Estudiantes_idPerfil_Estudiantes` INT NOT NULL,
  PRIMARY KEY (`Habilidad_idHabilidad`, `Perfil_Estudiantes_idPerfil_Estudiantes`),
  INDEX `fk_Estudiante_Habilidad_Habilidad1_idx` (`Habilidad_idHabilidad` ASC) VISIBLE,
  INDEX `fk_Estudiante_Habilidad_Perfil_Estudiantes1_idx` (`Perfil_Estudiantes_idPerfil_Estudiantes` ASC) VISIBLE,
  CONSTRAINT `fk_Estudiante_Habilidad_Habilidad1`
    FOREIGN KEY (`Habilidad_idHabilidad`)
    REFERENCES `futurclab`.`habilidad` (`idHabilidad`),
  CONSTRAINT `fk_Estudiante_Habilidad_Perfil_Estudiantes1`
    FOREIGN KEY (`Perfil_Estudiantes_idPerfil_Estudiantes`)
    REFERENCES `futurclab`.`perfil_estudiantes` (`idPerfil_Estudiantes`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `futurclab`.`perfil_empresa`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `futurclab`.`perfil_empresa` (
  `idPerfil_Empresa` INT NOT NULL,
  `Nombre` VARCHAR(45) NOT NULL,
  `sector` VARCHAR(45) NOT NULL,
  `sitio_web` VARCHAR(45) NOT NULL,
  `ciudad` VARCHAR(45) NOT NULL,
  `descripcion` VARCHAR(45) NOT NULL,
  `cif` VARCHAR(15) NOT NULL,
  `telefono` VARCHAR(45) NOT NULL,
  `direccion` VARCHAR(45) NOT NULL,
  `Usuario_idUsuario` INT NOT NULL,
  PRIMARY KEY (`idPerfil_Empresa`),
  UNIQUE INDEX `Nombre_UNIQUE` (`Nombre` ASC) VISIBLE,
  UNIQUE INDEX `sitio_web_UNIQUE` (`sitio_web` ASC) VISIBLE,
  UNIQUE INDEX `cif_UNIQUE` (`cif` ASC) VISIBLE,
  UNIQUE INDEX `telefono_UNIQUE` (`telefono` ASC) VISIBLE,
  INDEX `fk_Perfil_Empresa_Usuario_idx` (`Usuario_idUsuario` ASC) VISIBLE,
  CONSTRAINT `fk_Perfil_Empresa_Usuario`
    FOREIGN KEY (`Usuario_idUsuario`)
    REFERENCES `futurclab`.`usuario` (`idUsuario`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `futurclab`.`oferta`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `futurclab`.`oferta` (
  `idOferta` INT NOT NULL,
  `titulo` VARCHAR(45) NOT NULL,
  `descripcion` VARCHAR(45) NOT NULL,
  `tarea` VARCHAR(45) NOT NULL,
  `requisito` VARCHAR(45) NOT NULL,
  `ciudad` VARCHAR(45) NOT NULL,
  `remuneracion` TINYINT(1) NOT NULL,
  `fecha_publicacion` DATE NOT NULL,
  `horario` VARCHAR(50) NOT NULL,
  `estado` VARCHAR(45) NOT NULL,
  `estado_moredacion` VARCHAR(45) NOT NULL,
  `Rama_idRama` INT NOT NULL,
  `Perfil_Empresa_idPerfil_Empresa` INT NOT NULL,
  `salario` DECIMAL(8,2) NULL,
  PRIMARY KEY (`idOferta`),
  INDEX `fk_Oferta_Rama1_idx` (`Rama_idRama` ASC) VISIBLE,
  INDEX `fk_Oferta_Perfil_Empresa1_idx` (`Perfil_Empresa_idPerfil_Empresa` ASC) VISIBLE,
  CONSTRAINT `fk_Oferta_Perfil_Empresa1`
    FOREIGN KEY (`Perfil_Empresa_idPerfil_Empresa`)
    REFERENCES `futurclab`.`perfil_empresa` (`idPerfil_Empresa`),
  CONSTRAINT `fk_Oferta_Rama1`
    FOREIGN KEY (`Rama_idRama`)
    REFERENCES `futurclab`.`rama` (`idRama`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `futurclab`.`perfil_administradores`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `futurclab`.`perfil_administradores` (
  `idPerfil_Administradores` INT NOT NULL,
  `nombre` VARCHAR(45) NOT NULL,
  `apellido` VARCHAR(45) NOT NULL,
  `Usuario_idUsuario` INT NOT NULL,
  PRIMARY KEY (`idPerfil_Administradores`),
  INDEX `fk_Perfil_Administradores_Usuario1_idx` (`Usuario_idUsuario` ASC) VISIBLE,
  CONSTRAINT `fk_Perfil_Administradores_Usuario1`
    FOREIGN KEY (`Usuario_idUsuario`)
    REFERENCES `futurclab`.`usuario` (`idUsuario`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;


-- -----------------------------------------------------
-- Table `futurclab`.`solicitudes`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `futurclab`.`solicitudes` (
  `idSolicitud` INT NOT NULL,
  `fecha_solicitud` VARCHAR(45) NOT NULL,
  `estado` VARCHAR(45) NOT NULL,
  `mensaje` VARCHAR(45) NOT NULL,
  `Oferta_idOferta` INT NOT NULL,
  `Perfil_Estudiantes_idPerfil_Estudiantes` INT NOT NULL,
  PRIMARY KEY (`idSolicitud`),
  INDEX `fk_Solicitudes_Oferta1_idx` (`Oferta_idOferta` ASC) VISIBLE,
  INDEX `fk_Solicitudes_Perfil_Estudiantes1_idx` (`Perfil_Estudiantes_idPerfil_Estudiantes` ASC) VISIBLE,
  CONSTRAINT `fk_Solicitudes_Oferta1`
    FOREIGN KEY (`Oferta_idOferta`)
    REFERENCES `futurclab`.`oferta` (`idOferta`),
  CONSTRAINT `fk_Solicitudes_Perfil_Estudiantes1`
    FOREIGN KEY (`Perfil_Estudiantes_idPerfil_Estudiantes`)
    REFERENCES `futurclab`.`perfil_estudiantes` (`idPerfil_Estudiantes`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb3;


SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
