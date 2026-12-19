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
@Table(name = "devengosDiarios", schema = "originacionCartera")
public class DevengoDiario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idDevengoDiario")
    private Integer idDevengoDiario;

    @NotNull
    @Column(name = "idOperacion")
    private Integer idOperacion;

    @NotNull
    @Column(name = "fechaDevengo")
    private LocalDate fechaDevengo;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "saldoBase")
    private BigDecimal saldoBase;

    @NotNull
    @Digits(integer = 6, fraction = 4)
    @Column(name = "tasaNominal")
    private BigDecimal tasaNominal;

    @NotNull
    @Column(name = "baseDias")
    private Integer baseDias;

    @NotNull
    @Digits(integer = 6, fraction = 4)
    @Column(name = "interesDevengado")
    private BigDecimal interesDevengado;

    @NotNull
    @Column(name = "reconocidoEnResultados")
    private Boolean reconocidoEnResultados;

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

    public DevengoDiario() {
    }

    public DevengoDiario(Integer idDevengoDiario) {
        this.idDevengoDiario = idDevengoDiario;
    }

    public Integer getIdDevengoDiario() {
        return idDevengoDiario;
    }

    public void setIdDevengoDiario(Integer idDevengoDiario) {
        this.idDevengoDiario = idDevengoDiario;
    }

    public Integer getIdOperacion() {
        return idOperacion;
    }

    public void setIdOperacion(Integer idOperacion) {
        this.idOperacion = idOperacion;
    }

    public LocalDate getFechaDevengo() {
        return fechaDevengo;
    }

    public void setFechaDevengo(LocalDate fechaDevengo) {
        this.fechaDevengo = fechaDevengo;
    }

    public BigDecimal getSaldoBase() {
        return saldoBase;
    }

    public void setSaldoBase(BigDecimal saldoBase) {
        this.saldoBase = saldoBase;
    }

    public BigDecimal getTasaNominal() {
        return tasaNominal;
    }

    public void setTasaNominal(BigDecimal tasaNominal) {
        this.tasaNominal = tasaNominal;
    }

    public Integer getBaseDias() {
        return baseDias;
    }

    public void setBaseDias(Integer baseDias) {
        this.baseDias = baseDias;
    }

    public BigDecimal getInteresDevengado() {
        return interesDevengado;
    }

    public void setInteresDevengado(BigDecimal interesDevengado) {
        this.interesDevengado = interesDevengado;
    }

    public Boolean getReconocidoEnResultados() {
        return reconocidoEnResultados;
    }

    public void setReconocidoEnResultados(Boolean reconocidoEnResultados) {
        this.reconocidoEnResultados = reconocidoEnResultados;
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
