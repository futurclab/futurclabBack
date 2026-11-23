package org.vedruna.futurjob.persistance.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "Oferta")
public class OfferEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "idOferta")
  Integer offerId;

  @Column(name = "titulo", nullable = false)
  String title;

  @Column(name = "descripcion", nullable = false)
  String description;

  @Column(name = "tarea", nullable = false)
  String tasks;

  @Column(name = "requisito", nullable = false)
  String requirements;

  @Column(name = "ciudad", nullable = false)
  String city;

  @Column(name = "remuneracion", nullable = false)
  Boolean paid;

  @Column(name = "fecha_publicacion", nullable = false)
  LocalDate publicationDate;

  @Column(name = "horario", nullable = false, length = 50)
  String schedule;

  @Column(name = "estado", nullable = false)
  String status;

  // En la BD la columna se llama "estado_moredacion" (errata, probablemente "moderacion")
  @Column(name = "estado_moredacion", nullable = false)
  String moderationStatus;

  @Column(name = "salario", nullable = false, precision = 8, scale = 2)
  BigDecimal salary;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "Rama_idRama", referencedColumnName = "idRama", nullable = false)
  BranchEntity branch;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(
      name = "Perfil_Empresa_idPerfil_Empresa",
      referencedColumnName = "idPerfil_Empresa",
      nullable = false)
  CompanyProfileEntity company;
}
