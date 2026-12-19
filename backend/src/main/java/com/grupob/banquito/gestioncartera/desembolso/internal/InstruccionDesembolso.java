package com.grupob.banquito.gestioncartera.desembolso.internal;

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
@Table(name = "instruccionesDesembolso", schema = "originacionCartera")
public class InstruccionDesembolso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idInstruccionDesembolso")
    private Integer idInstruccionDesembolso;

    @NotNull
    @Column(name = "idOperacion")
    private Integer idOperacion;

    @NotNull
    @Size(max = 20)
    @Column(name = "cuentaDestino")
    private String cuentaDestino;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "montoNeto")
    private BigDecimal montoNeto;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "estado")
    private EstadoInstruccion estado;

    @Size(max = 100)
    @Column(name = "referenciaExterna")
    private String referenciaExterna;

    @NotNull
    @Column(name = "emitidoEn")
    private OffsetDateTime emitidoEn;

    @Column(name = "confirmadoEn")
    private OffsetDateTime confirmadoEn;

    @NotNull
    @Column(name = "uuidInstruccion")
    private UUID uuidInstruccion;

    @NotNull
    @Size(max = 120)
    @Column(name = "claveIdempotencia")
    private String claveIdempotencia;

    @NotNull
    @Column(name = "fechaNegocio")
    private LocalDate fechaNegocio;

    @Column(name = "uuidTransaccionCuentas")
    private UUID uuidTransaccionCuentas;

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

    public InstruccionDesembolso() {
    }

    public InstruccionDesembolso(Integer idInstruccionDesembolso) {
        this.idInstruccionDesembolso = idInstruccionDesembolso;
    }

    public Integer getIdInstruccionDesembolso() {
        return idInstruccionDesembolso;
    }

    public void setIdInstruccionDesembolso(Integer idInstruccionDesembolso) {
        this.idInstruccionDesembolso = idInstruccionDesembolso;
    }

    public Integer getIdOperacion() {
        return idOperacion;
    }

    public void setIdOperacion(Integer idOperacion) {
        this.idOperacion = idOperacion;
    }

    public String getCuentaDestino() {
        return cuentaDestino;
    }

    public void setCuentaDestino(String cuentaDestino) {
        this.cuentaDestino = cuentaDestino;
    }

    public BigDecimal getMontoNeto() {
        return montoNeto;
    }

    public void setMontoNeto(BigDecimal montoNeto) {
        this.montoNeto = montoNeto;
    }

    public EstadoInstruccion getEstado() {
        return estado;
    }

    public void setEstado(EstadoInstruccion estado) {
        this.estado = estado;
    }

    public String getReferenciaExterna() {
        return referenciaExterna;
    }

    public void setReferenciaExterna(String referenciaExterna) {
        this.referenciaExterna = referenciaExterna;
    }

    public OffsetDateTime getEmitidoEn() {
        return emitidoEn;
    }

    public void setEmitidoEn(OffsetDateTime emitidoEn) {
        this.emitidoEn = emitidoEn;
    }

    public OffsetDateTime getConfirmadoEn() {
        return confirmadoEn;
    }

    public void setConfirmadoEn(OffsetDateTime confirmadoEn) {
        this.confirmadoEn = confirmadoEn;
    }

    public UUID getUuidInstruccion() {
        return uuidInstruccion;
    }

    public void setUuidInstruccion(UUID uuidInstruccion) {
        this.uuidInstruccion = uuidInstruccion;
    }

    public String getClaveIdempotencia() {
        return claveIdempotencia;
    }

    public void setClaveIdempotencia(String claveIdempotencia) {
        this.claveIdempotencia = claveIdempotencia;
    }

    public LocalDate getFechaNegocio() {
        return fechaNegocio;
    }

    public void setFechaNegocio(LocalDate fechaNegocio) {
        this.fechaNegocio = fechaNegocio;
    }

    public UUID getUuidTransaccionCuentas() {
        return uuidTransaccionCuentas;
    }

    public void setUuidTransaccionCuentas(UUID uuidTransaccionCuentas) {
        this.uuidTransaccionCuentas = uuidTransaccionCuentas;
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
