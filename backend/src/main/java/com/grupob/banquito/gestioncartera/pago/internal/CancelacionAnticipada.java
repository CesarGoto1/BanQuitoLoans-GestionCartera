package com.grupob.banquito.gestioncartera.pago.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "cancelacionesAnticipadas", schema = "originacionCartera")
public class CancelacionAnticipada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idCancelacionAnticipada")
    private Integer idCancelacionAnticipada;

    @NotNull
    @Column(name = "idOperacion")
    private Integer idOperacion;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "idPago")
    private Pago pago;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "valorCancelacion")
    private BigDecimal valorCancelacion;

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

    public CancelacionAnticipada() {
    }

    public CancelacionAnticipada(Integer idCancelacionAnticipada) {
        this.idCancelacionAnticipada = idCancelacionAnticipada;
    }

    public Integer getIdCancelacionAnticipada() {
        return idCancelacionAnticipada;
    }

    public void setIdCancelacionAnticipada(Integer idCancelacionAnticipada) {
        this.idCancelacionAnticipada = idCancelacionAnticipada;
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

    public BigDecimal getValorCancelacion() {
        return valorCancelacion;
    }

    public void setValorCancelacion(BigDecimal valorCancelacion) {
        this.valorCancelacion = valorCancelacion;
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
