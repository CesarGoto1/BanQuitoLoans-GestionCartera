package com.grupob.banquito.gestioncartera.desembolso.internal;

import com.grupob.banquito.gestioncartera.desembolso.IntegracionNoDisponibleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
@ConditionalOnProperty(name = "gestioncartera.integracion.cuentas", havingValue = "rest")
public class CuentasRestClient implements AcreditacionCuentas {

    private final RestClient restClient;

    public CuentasRestClient(RestClient.Builder constructor, @Value("${gestioncartera.integracion.cuentas-url}") String urlCuentas) {
        this.restClient = constructor.clone().baseUrl(urlCuentas)
                .defaultHeader("X-Identificacion", "gestioncartera")
                .defaultHeader("X-Rol", "ANALISTA")
                .build();
    }

    @Override
    public AcreditacionConfirmada acreditar(OrdenAcreditacion orden) {
        try {
            AcreditacionConfirmada respuesta = restClient.post()
                    .uri("/api/v1/pasivos/desembolsos")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(orden)
                    .retrieve()
                    .body(AcreditacionConfirmada.class);
            if (respuesta == null || respuesta.uuidTransaccion() == null) {
                throw new IntegracionNoDisponibleException("El Core de Cuentas no confirmó la acreditación del desembolso.");
            }
            return respuesta;
        } catch (RestClientException excepcion) {
            throw new IntegracionNoDisponibleException("No se pudo acreditar el desembolso en el Core de Cuentas.");
        }
    }
}
