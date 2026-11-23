package org.vedruna.futurjob.persistance.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "Centro")
public class CenterEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "idCentro")
  Integer centerId;

  @Column(name = "nombre", nullable = false, unique = true)
  String name;

  @Column(name = "ciudad", nullable = false)
  String city;

  @Column(name = "email_contacto", nullable = false)
  String contactEmail;
}
