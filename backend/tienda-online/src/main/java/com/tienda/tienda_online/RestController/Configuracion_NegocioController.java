package com.tienda.tienda_online.RestController; // Declara el paquete al que pertenece este controlador REST.

import com.tienda.tienda_online.Dtos.Configuracion_NegocioDTO; // Importa el DTO que transporta los datos de configuración del negocio.
import com.tienda.tienda_online.Service.Configuracion_NegocioService; // Importa el servicio de lógica de negocio de configuración del negocio.
import jakarta.validation.Valid; // Importa @Valid para validar los DTOs de entrada según las restricciones definidas.
import org.springframework.http.ResponseEntity; // Importa ResponseEntity para construir respuestas HTTP con código de estado y cuerpo.
import org.springframework.web.bind.annotation.*; // Importa todas las anotaciones de Spring MVC para endpoints REST.

@RestController // @RestController indica que esta clase expone endpoints REST y serializa los objetos devueltos a JSON automáticamente.
@RequestMapping("/api/configuracion-negocio") // @RequestMapping define la ruta base de este controlador: todas las rutas comenzarán con /api/configuracion-negocio.
public class Configuracion_NegocioController {

    private final Configuracion_NegocioService configuracionNegocioService; // Atributo final que almacena la referencia al servicio de configuración del negocio.

    // Constructor que recibe el servicio; Spring lo inyecta automáticamente al crear el controlador.
    public Configuracion_NegocioController(Configuracion_NegocioService configuracionNegocioService) {
        this.configuracionNegocioService = configuracionNegocioService; // Asigna el servicio inyectado al atributo de la clase para usarlo en los endpoints.
    }

    // @GetMapping expone GET /api/configuracion-negocio para obtener la configuración única del negocio (registro singleton).
    @GetMapping
    public ResponseEntity<Configuracion_NegocioDTO> obtenerConfiguracion() { // Endpoint que obtiene la configuración única del negocio (registro singleton con id = 1).
        Configuracion_NegocioDTO configuracion = configuracionNegocioService.obtenerConfiguracion(); // Llama al servicio para obtener la configuración del negocio.
        return ResponseEntity.ok(configuracion); // Devuelve HTTP 200 OK con la configuración del negocio en el cuerpo.
    }

    // @PostMapping expone POST /api/configuracion-negocio para guardar o actualizar la configuración del negocio.
    @PostMapping
    public ResponseEntity<Configuracion_NegocioDTO> guardar(@Valid @RequestBody Configuracion_NegocioDTO dto) { // Endpoint que guarda o actualiza la configuración del negocio a partir del JSON recibido en el cuerpo.
        // @Valid valida el DTO de entrada (@NotNull, @DecimalMin, @DecimalMax, @PositiveOrZero, @Min, etc.) antes de ejecutar el método.
        // @RequestBody Configuracion_NegocioDTO dto deserializa el JSON del cuerpo de la petición en un objeto Configuracion_NegocioDTO.
        Configuracion_NegocioDTO configuracionGuardada = configuracionNegocioService.guardar(dto); // Llama al servicio para guardar o actualizar la configuración aplicando las validaciones de negocio.
        return ResponseEntity.status(org.springframework.http.HttpStatus.CREATED).body(configuracionGuardada); // Devuelve HTTP 201 Created con la configuración guardada en el cuerpo.
    }
}
