package org.vedruna.futurjob.persistance.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** Entidad que representa un centro educativo (tabla {@code centro}). */
@Getter
@Setter
@Entity
@Table(name = "centro")
public class CenterEntity {

  /** Identificador único del centro (clave primaria autoincremental). */
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "idCentro")
  Integer centerId;

  /** Nombre del centro. No puede repetirse. */
  @Column(name = "nombre", nullable = false, unique = true, length = 100)
  String name;

  /** Ciudad en la que se encuentra el centro. */
  @Column(name = "ciudad", nullable = false, length = 100)
  String city;

  /** Correo electrónico de contacto del centro. */
  @Column(name = "email_contacto", nullable = false, length = 150)
  String contactEmail;
}
