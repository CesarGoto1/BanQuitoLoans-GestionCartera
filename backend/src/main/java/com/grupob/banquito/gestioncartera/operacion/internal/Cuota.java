package com.grupob.banquito.gestioncartera.operacion.internal;

import com.grupob.banquito.gestioncartera.operacion.EstadoCuota;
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
@Table(name = "cuotas", schema = "originacionCartera")
public class Cuota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idCuota")
    private Integer idCuota;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "idOperacion")
    private Operacion operacion;

    @NotNull
    @Column(name = "numeroCuota")
    private Integer numeroCuota;

    @NotNull
    @Column(name = "fechaVencimiento")
    private LocalDate fechaVencimiento;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "valorCapital")
    private BigDecimal valorCapital;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "valorInteres")
    private BigDecimal valorInteres;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "valorSeguro")
    private BigDecimal valorSeguro;

    @NotNull
    @Digits(integer = 6, fraction = 4)
    @Column(name = "moraAcumulada")
    private BigDecimal moraAcumulada;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "capitalPagado")
    private BigDecimal capitalPagado;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "interesPagado")
    private BigDecimal interesPagado;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "seguroPagado")
    private BigDecimal seguroPagado;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "moraPagada")
    private BigDecimal moraPagada;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "estadoCuota")
    private EstadoCuota estadoCuota;

    @Digits(integer = 8, fraction = 2)
    @Column(name = "saldoCapitalPosterior")
    private BigDecimal saldoCapitalPosterior;

    @Column(name = "fechaPagoCompleto")
    private LocalDate fechaPagoCompleto;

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

    public Cuota() {
    }

    public Cuota(Integer idCuota) {
        this.idCuota = idCuota;
    }

    public Integer getIdCuota() {
        return idCuota;
    }

    public void setIdCuota(Integer idCuota) {
        this.idCuota = idCuota;
    }

    public Operacion getOperacion() {
        return operacion;
    }

    public void setOperacion(Operacion operacion) {
        this.operacion = operacion;
    }

    public Integer getNumeroCuota() {
        return numeroCuota;
    }

    public void setNumeroCuota(Integer numeroCuota) {
        this.numeroCuota = numeroCuota;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public BigDecimal getValorCapital() {
        return valorCapital;
    }

    public void setValorCapital(BigDecimal valorCapital) {
        this.valorCapital = valorCapital;
    }

    public BigDecimal getValorInteres() {
        return valorInteres;
    }

    public void setValorInteres(BigDecimal valorInteres) {
        this.valorInteres = valorInteres;
    }

    public BigDecimal getValorSeguro() {
        return valorSeguro;
    }

    public void setValorSeguro(BigDecimal valorSeguro) {
        this.valorSeguro = valorSeguro;
    }

    public BigDecimal getMoraAcumulada() {
        return moraAcumulada;
    }

    public void setMoraAcumulada(BigDecimal moraAcumulada) {
        this.moraAcumulada = moraAcumulada;
    }

    public BigDecimal getCapitalPagado() {
        return capitalPagado;
    }

    public void setCapitalPagado(BigDecimal capitalPagado) {
        this.capitalPagado = capitalPagado;
    }

    public BigDecimal getInteresPagado() {
        return interesPagado;
    }

    public void setInteresPagado(BigDecimal interesPagado) {
        this.interesPagado = interesPagado;
    }

    public BigDecimal getSeguroPagado() {
        return seguroPagado;
    }

    public void setSeguroPagado(BigDecimal seguroPagado) {
        this.seguroPagado = seguroPagado;
    }

    public BigDecimal getMoraPagada() {
        return moraPagada;
    }

    public void setMoraPagada(BigDecimal moraPagada) {
        this.moraPagada = moraPagada;
    }

    public EstadoCuota getEstadoCuota() {
        return estadoCuota;
    }

    public void setEstadoCuota(EstadoCuota estadoCuota) {
        this.estadoCuota = estadoCuota;
    }

    public BigDecimal getSaldoCapitalPosterior() {
        return saldoCapitalPosterior;
    }

    public void setSaldoCapitalPosterior(BigDecimal saldoCapitalPosterior) {
        this.saldoCapitalPosterior = saldoCapitalPosterior;
    }

    public LocalDate getFechaPagoCompleto() {
        return fechaPagoCompleto;
    }

    public void setFechaPagoCompleto(LocalDate fechaPagoCompleto) {
        this.fechaPagoCompleto = fechaPagoCompleto;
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
