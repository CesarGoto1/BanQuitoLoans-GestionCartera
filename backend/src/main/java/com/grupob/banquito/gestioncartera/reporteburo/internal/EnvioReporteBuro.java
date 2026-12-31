package com.grupob.banquito.gestioncartera.reporteburo.internal;

import com.grupob.banquito.gestioncartera.reporteburo.EnvioReporte;
import com.grupob.banquito.gestioncartera.reporteburo.EstadoEnvio;
import com.grupob.banquito.gestioncartera.reporteburo.ReporteBuro;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "enviosReporteBuro", schema = "originacionCartera")
public class EnvioReporteBuro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idEnvioReporteBuro;
    private String periodo;
    private String nombreArchivo;
    private Integer registros;
    @Enumerated(EnumType.STRING)
    private EstadoEnvio estado;
    private String idCarga;
    private Integer aceptados;
    private Integer rechazados;
    private String mensaje;
    private OffsetDateTime enviadoEn;
    @OneToMany(mappedBy = "envio", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("linea")
    private List<RechazoReporteBuro> detalleRechazados = new ArrayList<>();
    private String usuarioCreacion;
    private OffsetDateTime fechaCreacion;
    private String usuarioModificacion;
    private OffsetDateTime fechaModificacion;

    protected EnvioReporteBuro() {
    }

    public EnvioReporteBuro(ReporteBuro reporte, String usuario) {
        this.periodo = reporte.periodo();
        this.nombreArchivo = reporte.nombreArchivo();
        this.registros = reporte.resumen().registros();
        this.usuarioCreacion = usuario;
        this.enviadoEn = OffsetDateTime.now();
        this.fechaCreacion = enviadoEn;
    }

    void confirmar(CargaBuro carga, String usuario) {
        this.idCarga = carga.idCarga();
        this.estado = carga.estado();
        this.aceptados = carga.aceptados();
        this.rechazados = carga.rechazados();
        this.detalleRechazados.clear();
        carga.detalleRechazados().forEach(rechazo -> detalleRechazados.add(new RechazoReporteBuro(this, rechazo, usuario)));
        if (idEnvioReporteBuro != null) {
            this.usuarioModificacion = usuario;
            this.fechaModificacion = OffsetDateTime.now();
        }
    }

    void fallar(String motivo) {
        this.estado = EstadoEnvio.NO_ENVIADA;
        this.mensaje = motivo;
    }

    EnvioReporte datos() {
        return new EnvioReporte(idEnvioReporteBuro, periodo, nombreArchivo, registros, estado, idCarga, aceptados,
                rechazados, mensaje, enviadoEn, usuarioCreacion,
                detalleRechazados.stream().map(RechazoReporteBuro::datos).toList());
    }
}
