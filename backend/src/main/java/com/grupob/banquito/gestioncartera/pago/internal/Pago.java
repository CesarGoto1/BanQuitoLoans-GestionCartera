package com.grupob.banquito.gestioncartera.pago.internal;

import com.grupob.banquito.gestioncartera.pago.OrigenPago;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
import java.util.UUID;

@Entity
@Table(name = "pagos", schema = "originacionCartera")
public class Pago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idPago")
    private Integer idPago;

    @NotNull
    @Column(name = "idOperacion")
    private Integer idOperacion;

    @Column(name = "idCobroExterno")
    private UUID idCobroExterno;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "origenPago")
    private OrigenPago origenPago;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "montoRecibido")
    private BigDecimal montoRecibido;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "montoAplicado")
    private BigDecimal montoAplicado;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "excedenteDevuelto")
    private BigDecimal excedenteDevuelto;

    @NotNull
    @Column(name = "fechaPago")
    private LocalDate fechaPago;

    @NotNull
    @Column(name = "registradoEn")
    private OffsetDateTime registradoEn;

    @NotNull
    @Column(name = "esRecuperacion")
    private Boolean esRecuperacion;

    @NotNull
    @Size(max = 120)
    @Column(name = "claveIdempotencia")
    private String claveIdempotencia;

    @Size(max = 4000)
    @Column(name = "comandoPago")
    private String comandoPago;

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

    public Pago() {
    }

    public Pago(Integer idPago) {
        this.idPago = idPago;
    }

    public Integer getIdPago() {
        return idPago;
    }

    public void setIdPago(Integer idPago) {
        this.idPago = idPago;
    }

    public Integer getIdOperacion() {
        return idOperacion;
    }

    public void setIdOperacion(Integer idOperacion) {
        this.idOperacion = idOperacion;
    }

    public UUID getIdCobroExterno() {
        return idCobroExterno;
    }

    public void setIdCobroExterno(UUID idCobroExterno) {
        this.idCobroExterno = idCobroExterno;
    }

    public OrigenPago getOrigenPago() {
        return origenPago;
    }

    public void setOrigenPago(OrigenPago origenPago) {
        this.origenPago = origenPago;
    }

    public BigDecimal getMontoRecibido() {
        return montoRecibido;
    }

    public void setMontoRecibido(BigDecimal montoRecibido) {
        this.montoRecibido = montoRecibido;
    }

    public BigDecimal getMontoAplicado() {
        return montoAplicado;
    }

    public void setMontoAplicado(BigDecimal montoAplicado) {
        this.montoAplicado = montoAplicado;
    }

    public BigDecimal getExcedenteDevuelto() {
        return excedenteDevuelto;
    }

    public void setExcedenteDevuelto(BigDecimal excedenteDevuelto) {
        this.excedenteDevuelto = excedenteDevuelto;
    }

    public LocalDate getFechaPago() {
        return fechaPago;
    }

    public void setFechaPago(LocalDate fechaPago) {
        this.fechaPago = fechaPago;
    }

    public OffsetDateTime getRegistradoEn() {
        return registradoEn;
    }

    public void setRegistradoEn(OffsetDateTime registradoEn) {
        this.registradoEn = registradoEn;
    }

    public Boolean getEsRecuperacion() {
        return esRecuperacion;
    }

    public void setEsRecuperacion(Boolean esRecuperacion) {
        this.esRecuperacion = esRecuperacion;
    }

    public String getClaveIdempotencia() {
        return claveIdempotencia;
    }

    public void setClaveIdempotencia(String claveIdempotencia) {
        this.claveIdempotencia = claveIdempotencia;
    }

    public String getComandoPago() {
        return comandoPago;
    }

    public void setComandoPago(String comandoPago) {
        this.comandoPago = comandoPago;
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
