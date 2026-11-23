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
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "Solicitudes")
public class ApplicationEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "idSolicitud")
  Integer applicationId;

  // En la BD es "fecha_solocitud" (errata) y de tipo VARCHAR(45)
  @Column(name = "fecha_solocitud", nullable = false)
  String applicationDate;

  @Column(name = "estado", nullable = false)
  String status;

  @Column(name = "mensaje", nullable = false)
  String message;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "Oferta_idOferta", referencedColumnName = "idOferta", nullable = false)
  OfferEntity offer;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(
      name = "Perfil_Estudiantes_idPerfil_Estudiantes",
      referencedColumnName = "idPerfil_Estudiantes",
      nullable = false)
  StudentProfileEntity student;
}
