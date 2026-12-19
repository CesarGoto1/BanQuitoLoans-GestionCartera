package com.grupob.banquito.gestioncartera;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModularidadTest {

    @Test
    void verificaLaEstructuraDeModulos() {
        ApplicationModules.of(GestionCarteraApplication.class).verify();
    }
}
