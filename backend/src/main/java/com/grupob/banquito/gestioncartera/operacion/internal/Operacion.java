package com.grupob.banquito.gestioncartera.operacion.internal;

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
import jakarta.persistence.Version;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "operaciones", schema = "originacionCartera")
public class Operacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idOperacion")
    private Integer idOperacion;

    @NotNull
    @Size(max = 20)
    @Column(name = "numeroOperacion")
    private String numeroOperacion;

    @NotNull
    @Column(name = "idSolicitud")
    private Integer idSolicitud;

    @NotNull
    @Column(name = "uuidDecision")
    private UUID uuidDecision;

    @NotNull
    @Column(name = "idCliente")
    private Integer idCliente;

    @NotNull
    @Size(max = 10)
    @Column(name = "cedulaCliente")
    private String cedulaCliente;

    @NotNull
    @Size(max = 20)
    @Column(name = "cuentaDestino")
    private String cuentaDestino;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "montoAprobado")
    private BigDecimal montoAprobado;

    @NotNull
    @Column(name = "plazoMeses")
    private Integer plazoMeses;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "sistemaAmortizacion")
    private SistemaAmortizacion sistemaAmortizacion;

    @NotNull
    @Digits(integer = 1, fraction = 4)
    @Column(name = "teaAsignada")
    private BigDecimal teaAsignada;

    @Digits(integer = 6, fraction = 4)
    @Column(name = "tasaNominal")
    private BigDecimal tasaNominal;

    @Digits(integer = 6, fraction = 4)
    @Column(name = "tasaMensual")
    private BigDecimal tasaMensual;

    @NotNull
    @Digits(integer = 1, fraction = 4)
    @Column(name = "factorSeguro")
    private BigDecimal factorSeguro;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "seguroMensual")
    private BigDecimal seguroMensual;

    @NotNull
    @Digits(integer = 1, fraction = 4)
    @Column(name = "porcentajeSolca")
    private BigDecimal porcentajeSolca;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "contribucionSolca")
    private BigDecimal contribucionSolca;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "montoNeto")
    private BigDecimal montoNeto;

    @NotNull
    @Digits(integer = 8, fraction = 2)
    @Column(name = "saldoCapital")
    private BigDecimal saldoCapital;

    @NotNull
    @Column(name = "diasMora")
    private Integer diasMora;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "estadoCartera")
    private EstadoCartera estadoCartera;

    @Column(name = "fechaDesembolso")
    private LocalDate fechaDesembolso;

    @Column(name = "fechaCancelacion")
    private LocalDate fechaCancelacion;

    @Column(name = "fechaCastigo")
    private LocalDate fechaCastigo;

    @Digits(integer = 8, fraction = 2)
    @Column(name = "montoCastigado")
    private BigDecimal montoCastigado;

    @Column(name = "fechaUltimaMora")
    private LocalDate fechaUltimaMora;

    @Version
    @Column(name = "version")
    private Integer version;

    @NotNull
    @Column(name = "versionIntegridad")
    private Integer versionIntegridad;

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

    public Operacion() {
    }

    public Operacion(Integer idOperacion) {
        this.idOperacion = idOperacion;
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

    public Integer getIdSolicitud() {
        return idSolicitud;
    }

    public void setIdSolicitud(Integer idSolicitud) {
        this.idSolicitud = idSolicitud;
    }

    public UUID getUuidDecision() {
        return uuidDecision;
    }

    public void setUuidDecision(UUID uuidDecision) {
        this.uuidDecision = uuidDecision;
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

    public String getCuentaDestino() {
        return cuentaDestino;
    }

    public void setCuentaDestino(String cuentaDestino) {
        this.cuentaDestino = cuentaDestino;
    }

    public BigDecimal getMontoAprobado() {
        return montoAprobado;
    }

    public void setMontoAprobado(BigDecimal montoAprobado) {
        this.montoAprobado = montoAprobado;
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

    public BigDecimal getTeaAsignada() {
        return teaAsignada;
    }

    public void setTeaAsignada(BigDecimal teaAsignada) {
        this.teaAsignada = teaAsignada;
    }

    public BigDecimal getTasaNominal() {
        return tasaNominal;
    }

    public void setTasaNominal(BigDecimal tasaNominal) {
        this.tasaNominal = tasaNominal;
    }

    public BigDecimal getTasaMensual() {
        return tasaMensual;
    }

    public void setTasaMensual(BigDecimal tasaMensual) {
        this.tasaMensual = tasaMensual;
    }

    public BigDecimal getFactorSeguro() {
        return factorSeguro;
    }

    public void setFactorSeguro(BigDecimal factorSeguro) {
        this.factorSeguro = factorSeguro;
    }

    public BigDecimal getSeguroMensual() {
        return seguroMensual;
    }

    public void setSeguroMensual(BigDecimal seguroMensual) {
        this.seguroMensual = seguroMensual;
    }

    public BigDecimal getPorcentajeSolca() {
        return porcentajeSolca;
    }

    public void setPorcentajeSolca(BigDecimal porcentajeSolca) {
        this.porcentajeSolca = porcentajeSolca;
    }

    public BigDecimal getContribucionSolca() {
        return contribucionSolca;
    }

    public void setContribucionSolca(BigDecimal contribucionSolca) {
        this.contribucionSolca = contribucionSolca;
    }

    public BigDecimal getMontoNeto() {
        return montoNeto;
    }

    public void setMontoNeto(BigDecimal montoNeto) {
        this.montoNeto = montoNeto;
    }

    public BigDecimal getSaldoCapital() {
        return saldoCapital;
    }

    public void setSaldoCapital(BigDecimal saldoCapital) {
        this.saldoCapital = saldoCapital;
    }

    public Integer getDiasMora() {
        return diasMora;
    }

    public void setDiasMora(Integer diasMora) {
        this.diasMora = diasMora;
    }

    public EstadoCartera getEstadoCartera() {
        return estadoCartera;
    }

    public void setEstadoCartera(EstadoCartera estadoCartera) {
        this.estadoCartera = estadoCartera;
    }

    public LocalDate getFechaDesembolso() {
        return fechaDesembolso;
    }

    public void setFechaDesembolso(LocalDate fechaDesembolso) {
        this.fechaDesembolso = fechaDesembolso;
    }

    public LocalDate getFechaCancelacion() {
        return fechaCancelacion;
    }

    public void setFechaCancelacion(LocalDate fechaCancelacion) {
        this.fechaCancelacion = fechaCancelacion;
    }

    public BigDecimal getMontoCastigado() {
        return montoCastigado;
    }

    public void setMontoCastigado(BigDecimal montoCastigado) {
        this.montoCastigado = montoCastigado;
    }

    public LocalDate getFechaCastigo() {
        return fechaCastigo;
    }

    public void setFechaCastigo(LocalDate fechaCastigo) {
        this.fechaCastigo = fechaCastigo;
    }

    public LocalDate getFechaUltimaMora() {
        return fechaUltimaMora;
    }

    public void setFechaUltimaMora(LocalDate fechaUltimaMora) {
        this.fechaUltimaMora = fechaUltimaMora;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public Integer getVersionIntegridad() {
        return versionIntegridad;
    }

    public void setVersionIntegridad(Integer versionIntegridad) {
        this.versionIntegridad = versionIntegridad;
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
