package com.grupob.banquito.gestioncartera.desembolso.internal;

import com.grupob.banquito.gestioncartera.desembolso.IntegracionNoDisponibleException;
import com.grupob.banquito.gestioncartera.desembolso.SolicitudNoDisponibleException;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Component
@ConditionalOnProperty(name = "gestioncartera.integracion.originacion", havingValue = "simulada", matchIfMissing = true)
public class OriginacionSimuladaGrpcClient implements ConsultaSolicitudAprobada, AvisoDesembolsoOriginacion {

    private static final String ARCHIVO_SOLICITUDES = "simulacion/solicitudes-aprobadas.json";

    private final JsonMapper jsonMapper;

    public OriginacionSimuladaGrpcClient(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @Override
    public SolicitudAprobada obtener(Integer idSolicitud) {
        return leerSolicitudes().stream()
                .filter(solicitud -> solicitud.idSolicitud().equals(idSolicitud))
                .findFirst()
                .orElseThrow(() -> new SolicitudNoDisponibleException("La solicitud " + idSolicitud + " no existe o no está aprobada."));
    }

    private List<SolicitudAprobada> leerSolicitudes() {
        try (InputStream entrada = new ClassPathResource(ARCHIVO_SOLICITUDES).getInputStream()) {
            return jsonMapper.readValue(entrada, new TypeReference<List<SolicitudAprobada>>() {
            });
        } catch (IOException excepcion) {
            throw new IntegracionNoDisponibleException("No se encontraron las solicitudes simuladas de Originación.");
        }
    }

    @Override
    public void registrarDesembolso(Integer idSolicitud, String numeroOperacion, String usuario) {
    }
}
