package ec.gob.erp.catalogo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO recursivo de respuesta para la representación en árbol del catálogo de cuentas.
 * Cada nodo contiene una lista de subCuentas que a su vez son nodos del mismo tipo,
 * permitiendo al frontend renderizar el árbol completo.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Nodo del árbol de cuentas contables con subCuentas anidadas")
public class CuentaContableTreeResponseDTO {

    @Schema(description = "ID de la cuenta", example = "1")
    private Long id;

    @Schema(description = "Código contable completo", example = "111.01")
    private String codigo;

    @Schema(description = "Secuencia dentro del padre", example = "1")
    private Integer secuencia;

    @Schema(description = "Descripción de la cuenta", example = "Activos Corrientes")
    private String descripcion;

    @Schema(description = "Tipo de cuenta: 'A' o 'M'", example = "A")
    private Character tipo;

    @Schema(description = "Número de nivel jerárquico", example = "2")
    private Integer nivelNumero;

    @Schema(description = "Nombre conceptual del nivel", example = "Grupo")
    private String nivelNombre;

    @Schema(description = "Permite transacciones recíprocas", example = "false")
    private Boolean transaccionReciproca;

    @Schema(description = "Participa en apertura inicial", example = "false")
    private Boolean aperturaInicial;

    @Schema(description = "Código presupuestario de Débito", example = "87.01.03")
    private String itemDebito;

    @Schema(description = "Código presupuestario de Crédito", example = "27.01.03")
    private String itemCredito;

    @Schema(description = "Estado de la cuenta", example = "true")
    private Boolean estado;

    @Schema(description = "Lista de subcuentas hijas (nodos anidados)")
    @Builder.Default
    private List<CuentaContableTreeResponseDTO> subCuentas = new ArrayList<>();
}
