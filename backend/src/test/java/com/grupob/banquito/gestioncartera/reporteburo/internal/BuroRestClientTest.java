package com.grupob.banquito.gestioncartera.reporteburo.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sun.net.httpserver.HttpServer;
import com.grupob.banquito.gestioncartera.reporteburo.BuroNoDisponibleException;
import com.grupob.banquito.gestioncartera.reporteburo.EstadoEnvio;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

class BuroRestClientTest {

    private final AtomicReference<String> recibido = new AtomicReference<>("");
    private HttpServer servidor;
    private int codigo = 202;
    private String respuesta = "{\"idCarga\":\"CAR-000017\",\"periodo\":\"202611\",\"entidad\":\"BANCO_GRUPO_B\",\"estado\":\"RECIBIDA\"}";
    private BuroRestClient cliente;

    @BeforeEach
    void iniciar() throws IOException {
        servidor = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        servidor.createContext("/api/v1/cargas", intercambio -> {
            recibido.set(intercambio.getRequestHeaders().getFirst("Content-Type") + "\n"
                    + new String(intercambio.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] cuerpo = respuesta.getBytes(StandardCharsets.UTF_8);
            intercambio.getResponseHeaders().add("Content-Type", "application/json");
            intercambio.sendResponseHeaders(codigo, cuerpo.length);
            intercambio.getResponseBody().write(cuerpo);
            intercambio.close();
        });
        servidor.start();
        cliente = new BuroRestClient(RestClient.builder(),
                "http://127.0.0.1:" + servidor.getAddress().getPort() + "/api/v1", 2000);
    }

    @AfterEach
    void detener() {
        servidor.stop(0);
    }

    @Test
    void subeElArchivoEnElCampoArchivo() {
        CargaBuro carga = cliente.cargar("BURO_202611_BANCO_GRUPO_B.txt", "CEDULA|1|\n");

        assertThat(carga.idCarga()).isEqualTo("CAR-000017");
        assertThat(carga.estado()).isEqualTo(EstadoEnvio.RECIBIDA);
        assertThat(recibido.get()).startsWith("multipart/form-data")
                .contains("name=\"archivo\"").contains("filename=\"BURO_202611_BANCO_GRUPO_B.txt\"").contains("CEDULA|1|\n");
    }

    @Test
    void leeElResultadoDeLaCarga() {
        codigo = 200;
        respuesta = """
                {"idCarga":"CAR-000017","estado":"PROCESADA_CON_ERRORES","total":5,"aceptados":4,"rechazados":1,
                 "detalleRechazados":[{"linea":3,"motivo":"Fecha inválida"}]}""";

        CargaBuro carga = cliente.consultar("CAR-000017");

        assertThat(carga.estado()).isEqualTo(EstadoEnvio.PROCESADA_CON_ERRORES);
        assertThat(carga.aceptados()).isEqualTo(4);
        assertThat(carga.rechazados()).isEqualTo(1);
        assertThat(carga.detalleRechazados()).singleElement().satisfies(rechazo -> {
            assertThat(rechazo.linea()).isEqualTo(3);
            assertThat(rechazo.motivo()).isEqualTo("Fecha inválida");
        });
    }

    @Test
    void explicaElErrorDelBuro() {
        codigo = 422;
        respuesta = "{\"codigo\":\"BUR-422\",\"mensaje\":\"Entidad no registrada\"}";

        assertThatThrownBy(() -> cliente.cargar("BURO_202611_X.txt", "")).isInstanceOf(BuroNoDisponibleException.class)
                .hasMessage("El Buró rechazó la solicitud: Entidad no registrada");
    }

    @Test
    void informaCuandoLaRespuestaNoSirveElBuroNoEstaONoHayDireccion() {
        respuesta = "<html>";
        assertThatThrownBy(() -> cliente.consultar("CAR-1")).isInstanceOf(BuroNoDisponibleException.class);
        servidor.stop(0);
        assertThatThrownBy(() -> cliente.consultar("CAR-1")).isInstanceOf(BuroNoDisponibleException.class)
                .hasMessageContaining("no respondió");
        assertThatThrownBy(() -> new BuroRestClient(RestClient.builder(), "", 2000).consultar("CAR-1"))
                .isInstanceOf(BuroNoDisponibleException.class).hasMessageContaining("no está configurada");
    }
}
