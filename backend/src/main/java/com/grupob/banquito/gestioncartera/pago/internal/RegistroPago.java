package com.grupob.banquito.gestioncartera.pago.internal;

import com.grupob.banquito.gestioncartera.operacion.CuotaOperacion;
import com.grupob.banquito.gestioncartera.operacion.DatosOperacion;
import com.grupob.banquito.gestioncartera.operacion.OperacionService;
import com.grupob.banquito.gestioncartera.pago.DetalleAplicado;
import com.grupob.banquito.gestioncartera.pago.OrigenPago;
import com.grupob.banquito.gestioncartera.pago.ResultadoPago;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class RegistroPago {

    private final PagoRepository pagoRepository;
    private final DetallePagoRepository detallePagoRepository;
    private final OperacionService operacionService;

    public RegistroPago(PagoRepository pagoRepository, DetallePagoRepository detallePagoRepository, OperacionService operacionService) {
        this.pagoRepository = pagoRepository;
        this.detallePagoRepository = detallePagoRepository;
        this.operacionService = operacionService;
    }

    public Pago guardar(Integer idOperacion, UUID idCobroExterno, String claveIdempotencia, OrigenPago origenPago, BigDecimal montoRecibido,
            BigDecimal excedente, LocalDate fechaPago, boolean esRecuperacion, List<MovimientoPago> movimientos, String usuario) {
        OffsetDateTime ahora = OffsetDateTime.now();
        Pago pago = new Pago();
        pago.setIdOperacion(idOperacion);
        pago.setIdCobroExterno(idCobroExterno);
        pago.setOrigenPago(origenPago);
        pago.setMontoRecibido(montoRecibido);
        pago.setMontoAplicado(montoRecibido.subtract(excedente));
        pago.setExcedenteDevuelto(excedente);
        pago.setFechaPago(fechaPago);
        pago.setRegistradoEn(ahora);
        pago.setEsRecuperacion(esRecuperacion);
        pago.setClaveIdempotencia(claveIdempotencia);
        pago.setUsuarioCreacion(usuario);
        pago.setFechaCreacion(ahora);
        Pago guardado = pagoRepository.save(pago);
        detallePagoRepository.saveAll(movimientos.stream()
                .filter(movimiento -> movimiento.total().signum() > 0)
                .map(movimiento -> crearDetalle(guardado, movimiento, usuario, ahora))
                .toList());
        return guardado;
    }

    public ResultadoPago convertir(Pago pago, boolean repetido) {
        DatosOperacion operacion = operacionService.obtener(pago.getIdOperacion());
        Map<Integer, Integer> numerosCuota = operacionService.listarCuotas(pago.getIdOperacion()).stream()
                .collect(Collectors.toMap(CuotaOperacion::idCuota, CuotaOperacion::numeroCuota));
        List<DetalleAplicado> detalles = detallePagoRepository.findByPagoIdPagoOrderByIdDetallePago(pago.getIdPago()).stream()
                .map(detalle -> new DetalleAplicado(detalle.getIdCuota() == null ? null : numerosCuota.get(detalle.getIdCuota()),
                        detalle.getAplicadoSeguro(), detalle.getAplicadoMora(), detalle.getAplicadoInteres(), detalle.getAplicadoCapital(),
                        detalle.getAnticipado()))
                .toList();
        return new ResultadoPago(pago.getIdPago(), pago.getIdOperacion(), pago.getOrigenPago(), pago.getMontoRecibido(),
                pago.getMontoAplicado(), pago.getExcedenteDevuelto(), pago.getFechaPago(), pago.getEsRecuperacion(), repetido,
                operacion.estadoCartera(), detalles);
    }

    private DetallePago crearDetalle(Pago pago, MovimientoPago movimiento, String usuario, OffsetDateTime ahora) {
        DetallePago detalle = new DetallePago();
        detalle.setPago(pago);
        detalle.setIdOperacion(pago.getIdOperacion());
        detalle.setIdCuota(movimiento.idCuota());
        detalle.setAplicadoSeguro(movimiento.aplicadoSeguro());
        detalle.setAplicadoMora(movimiento.aplicadoMora());
        detalle.setAplicadoInteres(movimiento.aplicadoInteres());
        detalle.setAplicadoCapital(movimiento.aplicadoCapital());
        detalle.setAnticipado(movimiento.anticipado());
        detalle.setUsuarioCreacion(usuario);
        detalle.setFechaCreacion(ahora);
        return detalle;
    }
}
