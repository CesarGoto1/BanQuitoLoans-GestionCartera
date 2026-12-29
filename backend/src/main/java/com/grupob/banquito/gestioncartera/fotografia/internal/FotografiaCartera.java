package com.grupob.banquito.gestioncartera.fotografia.internal;

import com.grupob.banquito.gestioncartera.operacion.EstadoCartera;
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
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "fotografiasCartera", schema = "originacionCartera")
public class FotografiaCartera {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idFotografiaCartera")
    private Integer idFotografiaCartera;

    @NotNull
    @Column(name = "fechaCorte")
    private LocalDate fechaCorte;

    @NotNull
    @Column(name = "idOperacion")
    private Integer idOperacion;

    @NotNull
    @Size(max = 20)
    @Column(name = "numeroOperacion")
    private String numeroOperacion;

    @NotNull
    @Column(name = "idCliente")
    private Integer idCliente;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "estadoCartera")
    private EstadoCartera estadoCartera;

    @NotNull
    @Size(max = 20)
    @Column(name = "codigoTramo")
    private String codigoTramo;

    @NotNull
    @Column(name = "diasMora")
    private Integer diasMora;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "saldoCapital")
    private BigDecimal saldoCapital;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "valorProvision")
    private BigDecimal valorProvision;

    @NotNull
    @Digits(integer = 8, fraction = 4)
    @Column(name = "interesDevengadoAcumulado")
    private BigDecimal interesDevengadoAcumulado;

    @NotNull
    @Digits(integer = 6, fraction = 4)
    @Column(name = "moraAcumulada")
    private BigDecimal moraAcumulada;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "montoOriginal")
    private BigDecimal montoOriginal;

    @NotNull
    @Column(name = "plazoMeses")
    private Integer plazoMeses;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "sistemaAmortizacion")
    private SistemaAmortizacion sistemaAmortizacion;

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

    public FotografiaCartera() {
    }

    public Integer getIdFotografiaCartera() {
        return idFotografiaCartera;
    }

    public void setIdFotografiaCartera(Integer idFotografiaCartera) {
        this.idFotografiaCartera = idFotografiaCartera;
    }

    public LocalDate getFechaCorte() {
        return fechaCorte;
    }

    public void setFechaCorte(LocalDate fechaCorte) {
        this.fechaCorte = fechaCorte;
    }

    public Integer getIdOperacion() {
        return idOperacion;
    }

    public void setIdOperacion(Integer idOperacion) {
        this.idOperacion = idOperacion;
    }

    public String getNumeroOperacion() {
        return numeroOperacion;
    }

    public void setNumeroOperacion(String numeroOperacion) {
        this.numeroOperacion = numeroOperacion;
    }

    public Integer getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Integer idCliente) {
        this.idCliente = idCliente;
    }

    public EstadoCartera getEstadoCartera() {
        return estadoCartera;
    }

    public void setEstadoCartera(EstadoCartera estadoCartera) {
        this.estadoCartera = estadoCartera;
    }

    public String getCodigoTramo() {
        return codigoTramo;
    }

    public void setCodigoTramo(String codigoTramo) {
        this.codigoTramo = codigoTramo;
    }

    public Integer getDiasMora() {
        return diasMora;
    }

    public void setDiasMora(Integer diasMora) {
        this.diasMora = diasMora;
    }

    public BigDecimal getSaldoCapital() {
        return saldoCapital;
    }

    public void setSaldoCapital(BigDecimal saldoCapital) {
        this.saldoCapital = saldoCapital;
    }

    public BigDecimal getValorProvision() {
        return valorProvision;
    }

    public void setValorProvision(BigDecimal valorProvision) {
        this.valorProvision = valorProvision;
    }

    public BigDecimal getInteresDevengadoAcumulado() {
        return interesDevengadoAcumulado;
    }

    public void setInteresDevengadoAcumulado(BigDecimal interesDevengadoAcumulado) {
        this.interesDevengadoAcumulado = interesDevengadoAcumulado;
    }

    public BigDecimal getMoraAcumulada() {
        return moraAcumulada;
    }

    public void setMoraAcumulada(BigDecimal moraAcumulada) {
        this.moraAcumulada = moraAcumulada;
    }

    public BigDecimal getMontoOriginal() {
        return montoOriginal;
    }

    public void setMontoOriginal(BigDecimal montoOriginal) {
        this.montoOriginal = montoOriginal;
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
