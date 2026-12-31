package com.grupob.banquito.gestioncartera.reporteburo.internal;

import com.grupob.banquito.gestioncartera.reporteburo.BuroNoDisponibleException;
import com.grupob.banquito.gestioncartera.reporteburo.EnvioReporte.RegistroRechazado;
import com.grupob.banquito.gestioncartera.reporteburo.EstadoEnvio;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Component
public class BuroRestClient {

    private static final int MAXIMO_MOTIVO = 200;

    private final RestClient restClient;
    private final JsonMapper mapper = JsonMapper.builder().build();

    public BuroRestClient(RestClient.Builder constructor, @Value("${gestioncartera.buro.url:}") String url,
            @Value("${gestioncartera.buro.espera-ms:30000}") int esperaMs) {
        if (url.isBlank()) {
            this.restClient = null;
        } else {
            SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
            fabrica.setConnectTimeout(Duration.ofMillis(esperaMs));
            fabrica.setReadTimeout(Duration.ofMillis(esperaMs));
            this.restClient = constructor.clone().baseUrl(url).requestFactory(fabrica).build();
        }
    }

    public CargaBuro cargar(String nombreArchivo, String contenido) {
        LinkedMultiValueMap<String, Object> cuerpo = new LinkedMultiValueMap<>();
        cuerpo.add("archivo", new ByteArrayResource(contenido.getBytes(StandardCharsets.UTF_8)) {
            @Override
            public String getFilename() {
                return nombreArchivo;
            }
        });
        exigirUrl();
        return ejecutar(() -> restClient.post().uri("/cargas").contentType(MediaType.MULTIPART_FORM_DATA)
                .body(cuerpo).retrieve().body(String.class));
    }

    public CargaBuro consultar(String idCarga) {
        exigirUrl();
        return ejecutar(() -> restClient.get().uri("/cargas/{idCarga}", idCarga).retrieve().body(String.class));
    }

    private void exigirUrl() {
        if (restClient == null) {
            throw new BuroNoDisponibleException("La dirección del Buró no está configurada.");
        }
    }

    private CargaBuro ejecutar(Supplier<String> llamada) {
        try {
            return interpretar(mapper.readTree(llamada.get()));
        } catch (HttpStatusCodeException excepcion) {
            throw new BuroNoDisponibleException(mensajeError(excepcion));
        } catch (RestClientException excepcion) {
            throw new BuroNoDisponibleException("El Buró no respondió. Intente nuevamente más tarde.");
        } catch (JacksonException | IllegalArgumentException excepcion) {
            throw new BuroNoDisponibleException("El Buró devolvió una respuesta que no se pudo leer.");
        }
    }

    private String mensajeError(HttpStatusCodeException excepcion) {
        try {
            JsonNode error = mapper.readTree(excepcion.getResponseBodyAsString());
            if (error != null && error.path("mensaje").isString()) {
                return recortar("El Buró rechazó la solicitud: " + error.path("mensaje").asString());
            }
        } catch (JacksonException ignorada) {
            return "El Buró respondió con el error " + excepcion.getStatusCode().value() + ".";
        }
        return "El Buró respondió con el error " + excepcion.getStatusCode().value() + ".";
    }

    static CargaBuro interpretar(JsonNode respuesta) {
        if (respuesta == null || !respuesta.path("idCarga").isString() || !respuesta.path("estado").isString()) {
            throw new IllegalArgumentException();
        }
        List<RegistroRechazado> detalle = rechazados(respuesta);
        Integer cantidad = entero(respuesta, "rechazados", "totalRechazados", "registrosRechazados");
        return new CargaBuro(respuesta.path("idCarga").asString(), EstadoEnvio.valueOf(respuesta.path("estado").asString()),
                entero(respuesta, "aceptados", "totalAceptados", "registrosAceptados"),
                cantidad == null && !detalle.isEmpty() ? Integer.valueOf(detalle.size()) : cantidad, detalle);
    }

    private static Integer entero(JsonNode nodo, String... nombres) {
        for (String nombre : nombres) {
            if (nodo.path(nombre).isIntegralNumber()) {
                return nodo.path(nombre).asInt();
            }
        }
        return null;
    }

    private static List<RegistroRechazado> rechazados(JsonNode respuesta) {
        List<RegistroRechazado> lista = new ArrayList<>();
        for (JsonNode valor : respuesta.values()) {
            if (!valor.isArray()) {
                continue;
            }
            for (JsonNode registro : valor) {
                Integer linea = entero(registro, "linea", "numeroLinea");
                if (linea != null && registro.path("motivo").isString()) {
                    lista.add(new RegistroRechazado(linea, recortar(registro.path("motivo").asString())));
                }
            }
        }
        return List.copyOf(lista);
    }

    private static String recortar(String texto) {
        return texto.length() <= MAXIMO_MOTIVO ? texto : texto.substring(0, MAXIMO_MOTIVO);
    }
}
