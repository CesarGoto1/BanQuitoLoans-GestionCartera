package com.grupob.banquito.gestioncartera.pago.internal;

import com.grupob.banquito.gestioncartera.operacion.CuotaOperacion;
import com.grupob.banquito.gestioncartera.operacion.DatosOperacion;
import com.grupob.banquito.gestioncartera.operacion.EstadoCartera;
import com.grupob.banquito.gestioncartera.operacion.OperacionService;
import com.grupob.banquito.gestioncartera.pago.OrigenPago;
import com.grupob.banquito.gestioncartera.pago.PagoNoPermitidoException;
import com.grupob.banquito.gestioncartera.pago.PagoRecibido;
import com.grupob.banquito.gestioncartera.pago.PagoService;
import com.grupob.banquito.gestioncartera.pago.ResultadoPago;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PagoServiceImpl implements PagoService {

    private static final Set<OrigenPago> ORIGENES_COBRO = Set.of(OrigenPago.DEBITO_AUTOMATICO, OrigenPago.RECAUDACION_BATCH,
            OrigenPago.ABONO_MANUAL);

    private final PagoRepository pagoRepository;
    private final OperacionService operacionService;
    private final PrelacionPago prelacionPago;
    private final RegistroPago registroPago;

    public PagoServiceImpl(PagoRepository pagoRepository, OperacionService operacionService, PrelacionPago prelacionPago,
            RegistroPago registroPago) {
        this.pagoRepository = pagoRepository;
        this.operacionService = operacionService;
        this.prelacionPago = prelacionPago;
        this.registroPago = registroPago;
    }

    @Override
    @Transactional
    public ResultadoPago aplicarPago(PagoRecibido pagoRecibido) {
        if (pagoRecibido.uuidCobro() == null) {
            throw new PagoNoPermitidoException("El pago debe traer el identificador único del cobro.");
        }
        if (!ORIGENES_COBRO.contains(pagoRecibido.origenPago())) {
            throw new PagoNoPermitidoException("El origen " + pagoRecibido.origenPago() + " no corresponde a un cobro de cuotas.");
        }
        if (pagoRecibido.monto() == null || pagoRecibido.monto().signum() <= 0) {
            throw new PagoNoPermitidoException("El monto del pago debe ser mayor a cero.");
        }
        String clave = pagoRecibido.uuidCobro().toString();
        Optional<Pago> existente = pagoRepository.findByClaveIdempotencia(clave);
        if (existente.isPresent()) {
            if (!existente.get().getIdOperacion().equals(pagoRecibido.idOperacion())) {
                throw new PagoNoPermitidoException("El identificador del cobro ya se usó en otra operación.");
            }
            return registroPago.convertir(existente.get(), true);
        }
        DatosOperacion operacion = operacionService.obtener(pagoRecibido.idOperacion());
        if (operacion.estadoCartera() == EstadoCartera.CANCELADA) {
            throw new PagoNoPermitidoException("La operación " + operacion.numeroOperacion() + " ya está cancelada.");
        }
        List<CuotaOperacion> pendientes = operacionService.listarCuotasPendientes(operacion.idOperacion());
        ResultadoPrelacion prelacion = prelacionPago.aplicar(pendientes, pagoRecibido.monto(), pagoRecibido.fechaPago());
        operacionService.aplicarMontos(operacion.idOperacion(), prelacion.aplicaciones(), pagoRecibido.fechaPago(), pagoRecibido.usuario());
        Pago pago = registroPago.guardar(operacion.idOperacion(), pagoRecibido.uuidCobro(), clave, pagoRecibido.origenPago(),
                pagoRecibido.monto(), prelacion.excedente(), pagoRecibido.fechaPago(),
                operacion.estadoCartera() == EstadoCartera.CASTIGADA,
                prelacion.aplicaciones().stream().map(MovimientoPago::desde).toList(), pagoRecibido.usuario());
        return registroPago.convertir(pago, false);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ResultadoPago> listarPagos(Integer idOperacion, Pageable paginacion) {
        return pagoRepository.findByIdOperacionOrderByIdPagoDesc(idOperacion, paginacion)
                .map(pago -> registroPago.convertir(pago, false));
    }
}
