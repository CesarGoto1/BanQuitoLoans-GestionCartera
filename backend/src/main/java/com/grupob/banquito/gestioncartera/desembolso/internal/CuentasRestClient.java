package com.grupob.banquito.gestioncartera.desembolso.internal;

import com.grupob.banquito.gestioncartera.desembolso.IntegracionNoDisponibleException;
import com.grupob.banquito.gestioncartera.desembolso.SolicitudNoDisponibleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
@ConditionalOnProperty(name = "gestioncartera.integracion.cuentas", havingValue = "rest")
public class CuentasRestClient implements AcreditacionCuentas {

    private static final String CABECERA_IDENTIFICACION = "X-Identificacion";
    private static final String CABECERA_ROL = "X-Rol";
    private static final String ROL_ANALISTA = "ANALISTA";

    private final RestClient restClient;

    public CuentasRestClient(RestClient.Builder constructor, @Value("${gestioncartera.integracion.cuentas-url}") String urlCuentas) {
        this.restClient = constructor.clone().baseUrl(urlCuentas)
                .defaultHeader(CABECERA_ROL, ROL_ANALISTA)
                .build();
    }

    @Override
    public String obtenerCuentaPrincipal(String cedulaCliente, String usuario) {
        try {
            CuentaPrincipal respuesta = restClient.get()
                    .uri("/api/v1/pasivos/clientes/{cedula}/cuenta-principal", cedulaCliente)
                    .header(CABECERA_IDENTIFICACION, usuario)
                    .retrieve()
                    .body(CuentaPrincipal.class);
            if (respuesta == null || respuesta.numeroCuenta() == null || respuesta.numeroCuenta().isBlank()) {
                throw new IntegracionNoDisponibleException("El Core de Pasivos no devolvió la cuenta principal del cliente.");
            }
            return respuesta.numeroCuenta();
        } catch (HttpClientErrorException.NotFound excepcion) {
            throw new SolicitudNoDisponibleException("El cliente " + cedulaCliente
                    + " no tiene una cuenta activa en el Core de Pasivos para recibir el desembolso.");
        } catch (RestClientException excepcion) {
            throw new IntegracionNoDisponibleException("No se pudo consultar la cuenta del cliente en el Core de Pasivos.");
        }
    }

    @Override
    public AcreditacionConfirmada acreditar(OrdenAcreditacion orden, String usuario) {
        try {
            AcreditacionConfirmada respuesta = restClient.post()
                    .uri("/api/v1/pasivos/desembolsos")
                    .header(CABECERA_IDENTIFICACION, usuario)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(orden)
                    .retrieve()
                    .body(AcreditacionConfirmada.class);
            if (respuesta == null || respuesta.uuidTransaccion() == null) {
                throw new IntegracionNoDisponibleException("El Core de Pasivos no confirmó la acreditación del desembolso.");
            }
            return respuesta;
        } catch (RestClientException excepcion) {
            throw new IntegracionNoDisponibleException("No se pudo acreditar el desembolso en el Core de Pasivos.");
        }
    }

    private record CuentaPrincipal(String numeroCuenta) {
    }
}
