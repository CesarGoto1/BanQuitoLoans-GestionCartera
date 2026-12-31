package com.grupob.banquito.gestioncartera.reporteburo.internal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnvioReporteBuroRepository extends JpaRepository<EnvioReporteBuro, Integer> {

    Page<EnvioReporteBuro> findAllByOrderByIdEnvioReporteBuroDesc(Pageable paginacion);
}
