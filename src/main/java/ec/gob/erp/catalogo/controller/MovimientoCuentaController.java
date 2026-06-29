package ec.gob.erp.catalogo.controller;

import ec.gob.erp.catalogo.dto.MovimientoCuentaRequestDTO;
import ec.gob.erp.catalogo.dto.MovimientoCuentaResponseDTO;
import ec.gob.erp.catalogo.service.MovimientoCuentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
 * Controlador REST para la gestión de movimientos contables.
 * Permite registrar transacciones (debe/haber) sobre cuentas tipo Movimiento.
 */
@RestController
@RequestMapping("/api/v1/movimientos")
@RequiredArgsConstructor
@Tag(name = "Movimientos Contables", description = "Gestión de movimientos contables (debe/haber) sobre cuentas de tipo Movimiento")
public class MovimientoCuentaController {

    private final MovimientoCuentaService movimientoCuentaService;

    @PostMapping
    @Operation(
            summary = "Registrar un movimiento contable",
            description = "Registra un nuevo movimiento (debe/haber) sobre una cuenta tipo 'M' (Movimiento). " +
                    "No se permite si la cuenta es tipo 'A' (Agrupadora)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Movimiento registrado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "404", description = "Cuenta contable no encontrada"),
            @ApiResponse(responseCode = "422", description = "Violación de regla de negocio")
    })
    public ResponseEntity<MovimientoCuentaResponseDTO> crear(
            @Valid @RequestBody MovimientoCuentaRequestDTO dto) {
        MovimientoCuentaResponseDTO created = movimientoCuentaService.crear(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener movimiento por ID",
            description = "Retorna los datos de un movimiento contable específico")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Movimiento encontrado"),
            @ApiResponse(responseCode = "404", description = "Movimiento no encontrado")
    })
    public ResponseEntity<MovimientoCuentaResponseDTO> obtenerPorId(
            @Parameter(description = "ID del movimiento", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(movimientoCuentaService.obtenerPorId(id));
    }

    @GetMapping
    @Operation(summary = "Listar todos los movimientos",
            description = "Retorna la lista completa de movimientos contables")
    @ApiResponse(responseCode = "200", description = "Lista de movimientos")
    public ResponseEntity<List<MovimientoCuentaResponseDTO>> listarTodos() {
        return ResponseEntity.ok(movimientoCuentaService.listarTodos());
    }

    @GetMapping("/cuenta/{cuentaId}")
    @Operation(
            summary = "Listar movimientos por cuenta contable",
            description = "Retorna todos los movimientos registrados en una cuenta contable específica"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de movimientos de la cuenta"),
            @ApiResponse(responseCode = "404", description = "Cuenta contable no encontrada")
    })
    public ResponseEntity<List<MovimientoCuentaResponseDTO>> listarPorCuenta(
            @Parameter(description = "ID de la cuenta contable", example = "15")
            @PathVariable Long cuentaId) {
        return ResponseEntity.ok(movimientoCuentaService.listarPorCuenta(cuentaId));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un movimiento contable",
            description = "Elimina un movimiento contable del sistema")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Movimiento eliminado exitosamente"),
            @ApiResponse(responseCode = "404", description = "Movimiento no encontrado")
    })
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "ID del movimiento a eliminar", example = "1")
            @PathVariable Long id) {
        movimientoCuentaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
