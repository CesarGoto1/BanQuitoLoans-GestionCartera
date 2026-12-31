package com.grupob.banquito.gestioncartera.reporteburo.internal;

import com.grupob.banquito.gestioncartera.reporteburo.EnvioReporte.RegistroRechazado;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

@Entity
@Table(name = "rechazosReporteBuro", schema = "originacionCartera")
public class RechazoReporteBuro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idRechazoReporteBuro;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "idEnvioReporteBuro", nullable = false)
    private EnvioReporteBuro envio;
    private Integer linea;
    private String motivo;
    private String usuarioCreacion;
    private OffsetDateTime fechaCreacion;

    protected RechazoReporteBuro() {
    }

    RechazoReporteBuro(EnvioReporteBuro envio, RegistroRechazado rechazo, String usuario) {
        this.envio = envio;
        this.linea = rechazo.linea();
        this.motivo = rechazo.motivo();
        this.usuarioCreacion = usuario;
        this.fechaCreacion = OffsetDateTime.now();
    }

    RegistroRechazado datos() {
        return new RegistroRechazado(linea, motivo);
    }
}
