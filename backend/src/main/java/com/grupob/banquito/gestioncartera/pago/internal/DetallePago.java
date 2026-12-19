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
import java.time.OffsetDateTime;

@Entity
@Table(name = "detallesPago", schema = "originacionCartera")
public class DetallePago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idDetallePago")
    private Integer idDetallePago;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "idPago")
    private Pago pago;

    @Column(name = "idCuota")
    private Integer idCuota;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "aplicadoSeguro")
    private BigDecimal aplicadoSeguro;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "aplicadoMora")
    private BigDecimal aplicadoMora;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "aplicadoInteres")
    private BigDecimal aplicadoInteres;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "aplicadoCapital")
    private BigDecimal aplicadoCapital;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "anticipado")
    private BigDecimal anticipado;

    @NotNull
    @Column(name = "idOperacion")
    private Integer idOperacion;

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

    public DetallePago() {
    }

    public DetallePago(Integer idDetallePago) {
        this.idDetallePago = idDetallePago;
    }

    public Integer getIdDetallePago() {
        return idDetallePago;
    }

    public void setIdDetallePago(Integer idDetallePago) {
        this.idDetallePago = idDetallePago;
    }

    public Pago getPago() {
        return pago;
    }

    public void setPago(Pago pago) {
        this.pago = pago;
    }

    public Integer getIdCuota() {
        return idCuota;
    }

    public void setIdCuota(Integer idCuota) {
        this.idCuota = idCuota;
    }

    public BigDecimal getAplicadoSeguro() {
        return aplicadoSeguro;
    }

    public void setAplicadoSeguro(BigDecimal aplicadoSeguro) {
        this.aplicadoSeguro = aplicadoSeguro;
    }

    public BigDecimal getAplicadoMora() {
        return aplicadoMora;
    }

    public void setAplicadoMora(BigDecimal aplicadoMora) {
        this.aplicadoMora = aplicadoMora;
    }

    public BigDecimal getAplicadoInteres() {
        return aplicadoInteres;
    }

    public void setAplicadoInteres(BigDecimal aplicadoInteres) {
        this.aplicadoInteres = aplicadoInteres;
    }

    public BigDecimal getAplicadoCapital() {
        return aplicadoCapital;
    }

    public void setAplicadoCapital(BigDecimal aplicadoCapital) {
        this.aplicadoCapital = aplicadoCapital;
    }

    public BigDecimal getAnticipado() {
        return anticipado;
    }

    public void setAnticipado(BigDecimal anticipado) {
        this.anticipado = anticipado;
    }

    public Integer getIdOperacion() {
        return idOperacion;
    }

    public void setIdOperacion(Integer idOperacion) {
        this.idOperacion = idOperacion;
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
