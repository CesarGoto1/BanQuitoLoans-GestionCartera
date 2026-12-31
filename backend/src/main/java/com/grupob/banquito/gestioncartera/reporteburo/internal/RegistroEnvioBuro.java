package com.grupob.banquito.gestioncartera.reporteburo.internal;

import com.grupob.banquito.gestioncartera.reporteburo.EnvioNoEncontradoException;
import com.grupob.banquito.gestioncartera.reporteburo.EnvioReporte;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class RegistroEnvioBuro {

    private final EnvioReporteBuroRepository envioReporteBuroRepository;

    public RegistroEnvioBuro(EnvioReporteBuroRepository envioReporteBuroRepository) {
        this.envioReporteBuroRepository = envioReporteBuroRepository;
    }

    @Transactional
    public EnvioReporte guardar(EnvioReporteBuro envio) {
        return envioReporteBuroRepository.save(envio).datos();
    }

    @Transactional(readOnly = true)
    public EnvioReporte obtener(Integer idEnvio) {
        return buscar(idEnvio).datos();
    }

    @Transactional
    public EnvioReporte confirmar(Integer idEnvio, CargaBuro carga, String usuario) {
        EnvioReporteBuro envio = buscar(idEnvio);
        envio.confirmar(carga, usuario);
        return envio.datos();
    }

    @Transactional(readOnly = true)
    public Page<EnvioReporte> listar(Pageable paginacion) {
        return envioReporteBuroRepository.findAllByOrderByIdEnvioReporteBuroDesc(paginacion).map(EnvioReporteBuro::datos);
    }

    private EnvioReporteBuro buscar(Integer idEnvio) {
        return envioReporteBuroRepository.findById(idEnvio)
                .orElseThrow(() -> new EnvioNoEncontradoException("No existe el envío " + idEnvio + "."));
    }
}
