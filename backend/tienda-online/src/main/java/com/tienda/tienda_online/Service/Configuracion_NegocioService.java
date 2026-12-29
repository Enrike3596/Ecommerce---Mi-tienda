package com.tienda.tienda_online.Service; // Declara el paquete al que pertenece esta clase.

import com.tienda.tienda_online.Dtos.Configuracion_NegocioDTO; // Importa el DTO que transporta los datos de configuración del negocio.
import com.tienda.tienda_online.Entity.Configuracion_Negocio; // Importa la entidad JPA de configuración del negocio.
import com.tienda.tienda_online.Repository.Configuracion_NegocioRepository; // Importa el repositorio de Spring Data JPA para configuración del negocio.
import org.springframework.stereotype.Service; // Importa @Service para marcar esta clase como componente de lógica de negocio.
import org.springframework.transaction.annotation.Transactional; // Importa @Transactional para gestionar transacciones de base de datos.
import java.util.Optional; // Importa Optional para manejar valores que pueden estar ausentes de forma segura.

@Service // @Service indica a Spring que esta clase es un bean de servicio gestionado por el contenedor.
public class Configuracion_NegocioService {

    private final Configuracion_NegocioRepository configuracionNegocioRepository; // Atributo final con la referencia al repositorio de configuración del negocio.

    // Constructor que recibe el repositorio; Spring lo inyecta automáticamente al crear el servicio.
    public Configuracion_NegocioService(Configuracion_NegocioRepository configuracionNegocioRepository) {
        this.configuracionNegocioRepository = configuracionNegocioRepository; // Asigna el repositorio inyectado al atributo de la clase.
    }

    // @Transactional(readOnly = true) porque solo lee la configuración sin modificarla.
    @Transactional(readOnly = true)
    public Configuracion_NegocioDTO obtenerConfiguracion() { // Obtiene la configuración única del negocio (registro singleton con id = 1).
        Configuracion_Negocio configuracion = configuracionNegocioRepository.findFirstByOrderByIdAsc() // Busca la primera configuración ordenada por ID ascendente (el registro único).
                .orElseThrow(() -> new RuntimeException("No se encontró configuración del negocio")); // Si no existe, lanza una excepción informativa.
        return convertirEntidadADTO(configuracion); // Convierte la entidad en DTO y la devuelve.
    }

    // @Transactional porque crea o actualiza la configuración del negocio en la base de datos.
    @Transactional
    public Configuracion_NegocioDTO guardar(Configuracion_NegocioDTO dto) { // Guarda o actualiza la configuración del negocio a partir de los datos del DTO.
        Configuracion_Negocio configuracion;

        Optional<Configuracion_Negocio> existente = configuracionNegocioRepository.findFirstByOrderByIdAsc(); // Intenta obtener la configuración existente (registro singleton).
        if (existente.isPresent()) { // Si ya existe una configuración...
            configuracion = existente.get(); // ...se recupera la entidad existente para actualizarla en lugar de crear una nueva.
        } else { // Si no existe ninguna configuración...
            configuracion = new Configuracion_Negocio(); // ...se instancia una nueva entidad de configuración vacía.
        }

        configuracion.setId(dto.getId()); // Asigna el ID de la configuración (siempre 1 porque es un registro singleton).
        configuracion.setDescuentoPorcentaje(dto.getDescuentoPorcentaje()); // Asigna el porcentaje de descuento aplicable (por ejemplo 10.00 = 10 %).
        configuracion.setUmbralDescuento(dto.getUmbralDescuento()); // Asigna el monto mínimo de compra en COP para aplicar el descuento.
        configuracion.setCostoEnvio(dto.getCostoEnvio()); // Asigna el costo de envío en COP cuando no se supera el umbral.
        configuracion.setCantidadMaximaItem(dto.getCantidadMaximaItem()); // Asigna la cantidad máxima de unidades permitidas por ítem en el carrito.

        Configuracion_Negocio configuracionGuardada = configuracionNegocioRepository.save(configuracion); // Guarda o actualiza la entidad en la base de datos y devuelve la entidad persistida.
        return convertirEntidadADTO(configuracionGuardada); // Convierte la entidad guardada en DTO y la devuelve.
    }

    // Método privado auxiliar que convierte una entidad Configuracion_Negocio en su DTO Configuracion_NegocioDTO.
    private Configuracion_NegocioDTO convertirEntidadADTO(Configuracion_Negocio configuracion) {
        Configuracion_NegocioDTO dto = new Configuracion_NegocioDTO(); // Crea una instancia vacía del DTO.
        dto.setId(configuracion.getId()); // Copia el ID de la entidad al DTO (siempre 1 por ser registro singleton).
        dto.setDescuentoPorcentaje(configuracion.getDescuentoPorcentaje()); // Copia el porcentaje de descuento al DTO.
        dto.setUmbralDescuento(configuracion.getUmbralDescuento()); // Copia el umbral de descuento al DTO.
        dto.setCostoEnvio(configuracion.getCostoEnvio()); // Copia el costo de envío al DTO.
        dto.setCantidadMaximaItem(configuracion.getCantidadMaximaItem()); // Copia la cantidad máxima por ítem al DTO.
        dto.setActualizadoEn(configuracion.getActualizadoEn()); // Copia la fecha de última actualización al DTO.
        return dto; // Devuelve el DTO poblado.
    }
}
