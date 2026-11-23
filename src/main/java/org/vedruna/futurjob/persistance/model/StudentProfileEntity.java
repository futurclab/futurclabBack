package org.vedruna.futurjob.persistance.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "Perfil_Estudiantes")
public class StudentProfileEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "idPerfil_Estudiantes")
  Integer studentProfileId;

  @Column(name = "nombre", nullable = false)
  String name;

  // En la BD la columna se llama "apelldo" (errata)
  @Column(name = "apelldo", nullable = false)
  String surname;

  @Column(name = "cv_archivo", nullable = false, length = 200)
  String cvFile;

  @Column(name = "ciudad", nullable = false)
  String city;

  @Column(name = "disponibilidad_horaria", nullable = false, length = 100)
  String availability;

  @Column(name = "presentacion", nullable = false, columnDefinition = "TEXT")
  String presentation;

  @OneToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "Usuario_idUsuario", nullable = false)
  UserEntity user;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "Ciclo_idCiclo", referencedColumnName = "idCiclo", nullable = false)
  CycleEntity cycle;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "Centro_idCentro", referencedColumnName = "idCentro", nullable = false)
  CenterEntity center;

  @ManyToMany
  @JoinTable(
      name = "Estudiante_Habilidad",
      joinColumns = @JoinColumn(name = "Perfil_Estudiantes_idPerfil_Estudiantes"),
      inverseJoinColumns = @JoinColumn(name = "Habilidad_idHabilidad"))
  Set<SkillEntity> skills = new HashSet<>();
}
