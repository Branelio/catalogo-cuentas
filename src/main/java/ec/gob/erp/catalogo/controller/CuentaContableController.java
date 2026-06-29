package ec.gob.erp.catalogo.controller;

import ec.gob.erp.catalogo.dto.CuentaContableRequestDTO;
import ec.gob.erp.catalogo.dto.CuentaContableResponseDTO;
import ec.gob.erp.catalogo.dto.CuentaContableTreeResponseDTO;
import ec.gob.erp.catalogo.service.CuentaContableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para la gestión del Catálogo General de Cuentas Contables.
 *
 * Endpoints principales:
 * - CRUD de cuentas contables con autogeneración de códigos.
 * - Consulta paginada con filtros dinámicos.
 * - Consulta del catálogo en formato de árbol jerárquico.
 * - Consulta del subárbol desde un nodo específico.
 */
@RestController
@RequestMapping("/api/v1/cuentas")
@RequiredArgsConstructor
@Tag(name = "Cuentas Contables", description = "Gestión del Catálogo General de Cuentas Contables del ERP Gubernamental")
public class CuentaContableController {

    private final CuentaContableService cuentaContableService;

    // ═══════════════════════════════════════════════════════════════════════
    // CRUD
    // ═══════════════════════════════════════════════════════════════════════

    @PostMapping
    @Operation(
            summary = "Crear una cuenta contable",
            description = "Crea una nueva cuenta contable. El código se genera automáticamente " +
                    "a partir de la cuenta padre y la configuración del nivel correspondiente. " +
                    "Envíe únicamente el ID del padre (o null para raíz), la descripción y opcionalmente el tipo."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cuenta creada exitosamente con código autogenerado"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "404", description = "Cuenta padre no encontrada"),
            @ApiResponse(responseCode = "422", description = "Violación de regla de negocio")
    })
    public ResponseEntity<CuentaContableResponseDTO> crear(
            @Valid @RequestBody CuentaContableRequestDTO dto) {
        CuentaContableResponseDTO created = cuentaContableService.crear(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Obtener cuenta por ID",
            description = "Retorna los datos de una cuenta contable específica en formato plano"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cuenta encontrada"),
            @ApiResponse(responseCode = "404", description = "Cuenta no encontrada")
    })
    public ResponseEntity<CuentaContableResponseDTO> obtenerPorId(
            @Parameter(description = "ID de la cuenta contable", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(cuentaContableService.obtenerPorId(id));
    }

    @GetMapping("/codigo/{codigo}")
    @Operation(
            summary = "Obtener cuenta por código contable",
            description = "Busca una cuenta contable por su código (ruta materializada)"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cuenta encontrada"),
            @ApiResponse(responseCode = "404", description = "Cuenta no encontrada con el código proporcionado")
    })
    public ResponseEntity<CuentaContableResponseDTO> obtenerPorCodigo(
            @Parameter(description = "Código contable completo", example = "111.01.02")
            @PathVariable String codigo) {
        return ResponseEntity.ok(cuentaContableService.obtenerPorCodigo(codigo));
    }

    @GetMapping
    @Operation(
            summary = "Listar todas las cuentas (formato plano)",
            description = "Retorna un listado plano de todas las cuentas activas, ordenadas por código"
    )
    @ApiResponse(responseCode = "200", description = "Lista de cuentas contables")
    public ResponseEntity<List<CuentaContableResponseDTO>> listarTodas() {
        return ResponseEntity.ok(cuentaContableService.listarTodas());
    }

    @GetMapping("/paginado")
    @Operation(
            summary = "Listar cuentas con paginación y filtros",
            description = "Retorna un listado paginado de cuentas contables con filtros opcionales " +
                    "por código, descripción, nivel y tipo. Ideal para la vista del catálogo completo."
    )
    @ApiResponse(responseCode = "200", description = "Página de cuentas contables")
    public ResponseEntity<Page<CuentaContableResponseDTO>> listarPaginado(
            @Parameter(description = "Filtro parcial por código", example = "111")
            @RequestParam(required = false) String codigo,
            @Parameter(description = "Filtro parcial por descripción", example = "banco")
            @RequestParam(required = false) String descripcion,
            @Parameter(description = "Filtro exacto por número de nivel", example = "4")
            @RequestParam(required = false) Integer nivel,
            @Parameter(description = "Filtro por tipo: A (Agrupadora) o M (Movimiento)", example = "M")
            @RequestParam(required = false) Character tipo,
            @Parameter(description = "Número de página (0-based)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Tamaño de página", example = "200")
            @RequestParam(defaultValue = "200") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(cuentaContableService.listarPaginado(codigo, descripcion, nivel, tipo, pageable));
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar una cuenta contable",
            description = "Actualiza la descripción, tipo, estado, transacción recíproca, apertura inicial " +
                    "y/o asociación presupuestaria de una cuenta. " +
                    "El código NO se modifica. Aplica validación: no se permite cambiar tipo 'A' a 'M' si tiene subcuentas."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cuenta actualizada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "404", description = "Cuenta no encontrada"),
            @ApiResponse(responseCode = "422", description = "Violación de regla de negocio (ej: tiene subcuentas)")
    })
    public ResponseEntity<CuentaContableResponseDTO> actualizar(
            @Parameter(description = "ID de la cuenta a actualizar", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody CuentaContableRequestDTO dto) {
        return ResponseEntity.ok(cuentaContableService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar una cuenta contable",
            description = "Elimina una cuenta contable. No se permite eliminar cuentas que tengan subcuentas asociadas."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Cuenta eliminada exitosamente"),
            @ApiResponse(responseCode = "404", description = "Cuenta no encontrada"),
            @ApiResponse(responseCode = "422", description = "No se puede eliminar porque tiene subcuentas")
    })
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "ID de la cuenta a eliminar", example = "1")
            @PathVariable Long id) {
        cuentaContableService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // ═══════════════════════════════════════════════════════════════════════
    // CONSULTAS EN ÁRBOL
    // ═══════════════════════════════════════════════════════════════════════

    @GetMapping("/arbol")
    @Operation(
            summary = "Obtener catálogo en formato de árbol",
            description = "Retorna el catálogo completo de cuentas contables estructurado como un árbol " +
                    "jerárquico con nodos anidados. Ideal para que el frontend renderice un TreeView."
    )
    @ApiResponse(responseCode = "200", description = "Árbol completo del catálogo contable")
    public ResponseEntity<List<CuentaContableTreeResponseDTO>> obtenerArbolCompleto() {
        return ResponseEntity.ok(cuentaContableService.obtenerArbolCompleto());
    }

    @GetMapping("/arbol/{id}")
    @Operation(
            summary = "Obtener subárbol desde un nodo específico",
            description = "Retorna el subárbol de cuentas contables partiendo desde la cuenta indicada " +
                    "(incluyéndola como raíz del subárbol)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Subárbol del nodo solicitado"),
            @ApiResponse(responseCode = "404", description = "Cuenta no encontrada")
    })
    public ResponseEntity<CuentaContableTreeResponseDTO> obtenerArbolDesdeNodo(
            @Parameter(description = "ID de la cuenta raíz del subárbol", example = "3")
            @PathVariable Long id) {
        return ResponseEntity.ok(cuentaContableService.obtenerArbolDesdeNodo(id));
    }
}
