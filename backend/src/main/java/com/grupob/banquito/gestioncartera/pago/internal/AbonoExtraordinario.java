package com.grupob.banquito.gestioncartera.pago.internal;

import com.grupob.banquito.gestioncartera.operacion.ModalidadAbono;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "abonosExtraordinarios", schema = "originacionCartera")
public class AbonoExtraordinario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idAbonoExtraordinario")
    private Integer idAbonoExtraordinario;

    @NotNull
    @Column(name = "idOperacion")
    private Integer idOperacion;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "idPago")
    private Pago pago;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "modalidad")
    private ModalidadAbono modalidad;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "capitalAbonado")
    private BigDecimal capitalAbonado;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "saldoAnterior")
    private BigDecimal saldoAnterior;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "saldoNuevo")
    private BigDecimal saldoNuevo;

    @NotNull
    @Column(name = "fechaNegocio")
    private LocalDate fechaNegocio;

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

    public AbonoExtraordinario() {
    }

    public AbonoExtraordinario(Integer idAbonoExtraordinario) {
        this.idAbonoExtraordinario = idAbonoExtraordinario;
    }

    public Integer getIdAbonoExtraordinario() {
        return idAbonoExtraordinario;
    }

    public void setIdAbonoExtraordinario(Integer idAbonoExtraordinario) {
        this.idAbonoExtraordinario = idAbonoExtraordinario;
    }

    public Integer getIdOperacion() {
        return idOperacion;
    }

    public void setIdOperacion(Integer idOperacion) {
        this.idOperacion = idOperacion;
    }

    public Pago getPago() {
        return pago;
    }

    public void setPago(Pago pago) {
        this.pago = pago;
    }

    public ModalidadAbono getModalidad() {
        return modalidad;
    }

    public void setModalidad(ModalidadAbono modalidad) {
        this.modalidad = modalidad;
    }

    public BigDecimal getCapitalAbonado() {
        return capitalAbonado;
    }

    public void setCapitalAbonado(BigDecimal capitalAbonado) {
        this.capitalAbonado = capitalAbonado;
    }

    public BigDecimal getSaldoAnterior() {
        return saldoAnterior;
    }

    public void setSaldoAnterior(BigDecimal saldoAnterior) {
        this.saldoAnterior = saldoAnterior;
    }

    public BigDecimal getSaldoNuevo() {
        return saldoNuevo;
    }

    public void setSaldoNuevo(BigDecimal saldoNuevo) {
        this.saldoNuevo = saldoNuevo;
    }

    public LocalDate getFechaNegocio() {
        return fechaNegocio;
    }

    public void setFechaNegocio(LocalDate fechaNegocio) {
        this.fechaNegocio = fechaNegocio;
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
