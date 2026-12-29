package com.grupob.banquito.gestioncartera.desembolso.internal;

import com.grupob.banquito.gestioncartera.operacion.SistemaAmortizacion;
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
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "autorizacionesRecibidas", schema = "originacionCartera")
public class AutorizacionRecibida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idAutorizacionRecibida")
    private Integer idAutorizacionRecibida;

    @NotNull
    @Column(name = "uuidDecision")
    private UUID uuidDecision;

    @NotNull
    @Column(name = "uuidDictamenRiesgo")
    private UUID uuidDictamenRiesgo;

    @NotNull
    @Column(name = "idSolicitud")
    private Integer idSolicitud;

    @NotNull
    @Column(name = "versionSolicitud")
    private Integer versionSolicitud;

    @NotNull
    @Column(name = "idCliente")
    private Integer idCliente;

    @NotNull
    @Size(max = 10)
    @Column(name = "cedulaCliente")
    private String cedulaCliente;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "monto")
    private BigDecimal monto;

    @NotNull
    @Column(name = "plazoMeses")
    private Integer plazoMeses;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "sistemaAmortizacion")
    private SistemaAmortizacion sistemaAmortizacion;

    @NotNull
    @Digits(integer = 1, fraction = 4)
    @Column(name = "tea")
    private BigDecimal tea;

    @NotNull
    @Size(max = 12)
    @Column(name = "resultado")
    private String resultado;

    @Column(name = "verificadoEn")
    private OffsetDateTime verificadoEn;

    @NotNull
    @Size(max = 50)
    @Column(name = "usuarioCreacion")
    private String usuarioCreacion;

    @NotNull
    @Column(name = "fechaCreacion")
    private OffsetDateTime fechaCreacion;

    public AutorizacionRecibida() {
    }

    public Integer getIdAutorizacionRecibida() {
        return idAutorizacionRecibida;
    }

    public UUID getUuidDecision() {
        return uuidDecision;
    }

    public void setUuidDecision(UUID uuidDecision) {
        this.uuidDecision = uuidDecision;
    }

    public UUID getUuidDictamenRiesgo() {
        return uuidDictamenRiesgo;
    }

    public void setUuidDictamenRiesgo(UUID uuidDictamenRiesgo) {
        this.uuidDictamenRiesgo = uuidDictamenRiesgo;
    }

    public Integer getIdSolicitud() {
        return idSolicitud;
    }

    public void setIdSolicitud(Integer idSolicitud) {
        this.idSolicitud = idSolicitud;
    }

    public Integer getVersionSolicitud() {
        return versionSolicitud;
    }

    public void setVersionSolicitud(Integer versionSolicitud) {
        this.versionSolicitud = versionSolicitud;
    }

    public Integer getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Integer idCliente) {
        this.idCliente = idCliente;
    }

    public String getCedulaCliente() {
        return cedulaCliente;
    }

    public void setCedulaCliente(String cedulaCliente) {
        this.cedulaCliente = cedulaCliente;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public Integer getPlazoMeses() {
        return plazoMeses;
    }

    public void setPlazoMeses(Integer plazoMeses) {
        this.plazoMeses = plazoMeses;
    }

    public SistemaAmortizacion getSistemaAmortizacion() {
        return sistemaAmortizacion;
    }

    public void setSistemaAmortizacion(SistemaAmortizacion sistemaAmortizacion) {
        this.sistemaAmortizacion = sistemaAmortizacion;
    }

    public BigDecimal getTea() {
        return tea;
    }

    public void setTea(BigDecimal tea) {
        this.tea = tea;
    }

    public String getResultado() {
        return resultado;
    }

    public void setResultado(String resultado) {
        this.resultado = resultado;
    }

    public OffsetDateTime getVerificadoEn() {
        return verificadoEn;
    }

    public void setVerificadoEn(OffsetDateTime verificadoEn) {
        this.verificadoEn = verificadoEn;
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
}
