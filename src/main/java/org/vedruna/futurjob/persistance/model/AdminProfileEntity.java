package org.vedruna.futurjob.persistance.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "Perfil_Administradores")
public class AdminProfileEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "idPerfil_Administradores")
  Integer adminProfileId;

  @Column(name = "nombre", nullable = false)
  String name;

  // En la BD la columna se llama "apelllido" (errata, 3 eles)
  @Column(name = "apelllido", nullable = false)
  String surname;

  @OneToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "Usuario_idUsuario", nullable = false)
  UserEntity user;
}
