package com.tienda.tienda_online.Repository;

import com.tienda.tienda_online.Entity.Configuracion_Negocio;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface Configuracion_NegocioRepository extends JpaRepository<Configuracion_Negocio, Integer> {

    Optional<Configuracion_Negocio> findFirstByOrderByIdAsc(); // Obtiene la configuración única del negocio (registro singleton con id = 1)
}
