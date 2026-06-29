package ec.gob.erp.catalogo.controller;

import ec.gob.erp.catalogo.dto.NivelCatalogoDTO;
import ec.gob.erp.catalogo.service.NivelCatalogoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para la gestión de niveles del catálogo contable.
 * Permite configurar la estructura de dígitos y separadores por nivel.
 */
@RestController
@RequestMapping("/api/v1/niveles")
@RequiredArgsConstructor
@Tag(name = "Niveles del Catálogo", description = "Gestión de la configuración de niveles jerárquicos del catálogo contable")
public class NivelCatalogoController {

    private final NivelCatalogoService nivelCatalogoService;

    @PostMapping
    @Operation(summary = "Crear un nuevo nivel",
            description = "Registra un nuevo nivel en la configuración del catálogo contable")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Nivel creado exitosamente"),
            @ApiResponse(responseCode = "422", description = "Violación de regla de negocio")
    })
    public ResponseEntity<NivelCatalogoDTO> crear(@Valid @RequestBody NivelCatalogoDTO dto) {
        NivelCatalogoDTO created = nivelCatalogoService.crear(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener nivel por ID",
            description = "Retorna la configuración de un nivel específico")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Nivel encontrado"),
            @ApiResponse(responseCode = "404", description = "Nivel no encontrado")
    })
    public ResponseEntity<NivelCatalogoDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(nivelCatalogoService.obtenerPorId(id));
    }

    @GetMapping
    @Operation(summary = "Listar todos los niveles",
            description = "Retorna la lista completa de niveles configurados")
    @ApiResponse(responseCode = "200", description = "Lista de niveles")
    public ResponseEntity<List<NivelCatalogoDTO>> listarTodos() {
        return ResponseEntity.ok(nivelCatalogoService.listarTodos());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un nivel",
            description = "Modifica la configuración de un nivel existente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Nivel actualizado exitosamente"),
            @ApiResponse(responseCode = "404", description = "Nivel no encontrado")
    })
    public ResponseEntity<NivelCatalogoDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody NivelCatalogoDTO dto) {
        return ResponseEntity.ok(nivelCatalogoService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un nivel",
            description = "Elimina un nivel del catálogo")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Nivel eliminado exitosamente"),
            @ApiResponse(responseCode = "404", description = "Nivel no encontrado")
    })
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        nivelCatalogoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
