package com.grupob.banquito.gestioncartera.devengo.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "ajustesDevengo", schema = "originacionCartera")
public class AjusteDevengo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idAjusteDevengo")
    private Integer idAjusteDevengo;

    @NotNull
    @Column(name = "idCuota")
    private Integer idCuota;

    @NotNull
    @Column(name = "fechaNegocio")
    private LocalDate fechaNegocio;

    @NotNull
    @Digits(integer = 6, fraction = 4)
    @Column(name = "interesDevengado")
    private BigDecimal interesDevengado;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "interesCuota")
    private BigDecimal interesCuota;

    @NotNull
    @Digits(integer = 6, fraction = 4)
    @Column(name = "ajuste")
    private BigDecimal ajuste;

    @NotNull
    @Size(max = 50)
    @Column(name = "usuarioCreacion", updatable = false)
    private String usuarioCreacion;

    @NotNull
    @Column(name = "fechaCreacion", updatable = false)
    private OffsetDateTime fechaCreacion;

    @Size(max = 50)
    @Column(name = "usuarioModificacion")
    private String usuarioModificacion;

    @Column(name = "fechaModificacion")
    private OffsetDateTime fechaModificacion;

    public AjusteDevengo() {
    }

    public AjusteDevengo(Integer idAjusteDevengo) {
        this.idAjusteDevengo = idAjusteDevengo;
    }

    public Integer getIdAjusteDevengo() {
        return idAjusteDevengo;
    }

    public void setIdAjusteDevengo(Integer idAjusteDevengo) {
        this.idAjusteDevengo = idAjusteDevengo;
    }

    public Integer getIdCuota() {
        return idCuota;
    }

    public void setIdCuota(Integer idCuota) {
        this.idCuota = idCuota;
    }

    public LocalDate getFechaNegocio() {
        return fechaNegocio;
    }

    public void setFechaNegocio(LocalDate fechaNegocio) {
        this.fechaNegocio = fechaNegocio;
    }

    public BigDecimal getInteresDevengado() {
        return interesDevengado;
    }

    public void setInteresDevengado(BigDecimal interesDevengado) {
        this.interesDevengado = interesDevengado;
    }

    public BigDecimal getInteresCuota() {
        return interesCuota;
    }

    public void setInteresCuota(BigDecimal interesCuota) {
        this.interesCuota = interesCuota;
    }

    public BigDecimal getAjuste() {
        return ajuste;
    }

    public void setAjuste(BigDecimal ajuste) {
        this.ajuste = ajuste;
    }

    public String getUsuarioCreacion() {
        return usuarioCreacion;
    }

    public void setUsuarioCreacion(String usuarioCreacion) {
        this.usuarioCreacion = usuarioCreacion;
    }

    public OffsetDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(OffsetDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public String getUsuarioModificacion() {
        return usuarioModificacion;
    }

    public void setUsuarioModificacion(String usuarioModificacion) {
        this.usuarioModificacion = usuarioModificacion;
    }

    public OffsetDateTime getFechaModificacion() {
        return fechaModificacion;
    }

    public void setFechaModificacion(OffsetDateTime fechaModificacion) {
        this.fechaModificacion = fechaModificacion;
    }
}
