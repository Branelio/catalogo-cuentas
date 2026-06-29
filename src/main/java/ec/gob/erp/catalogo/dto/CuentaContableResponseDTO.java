package ec.gob.erp.catalogo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

/**
 * DTO plano de respuesta para una cuenta contable (sin subCuentas anidadas).
 * Útil para listados, búsquedas y operaciones CRUD simples.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Respuesta plana de una cuenta contable")
public class CuentaContableResponseDTO {

    @Schema(description = "ID de la cuenta", example = "12")
    private Long id;

    @Schema(description = "ID de la cuenta padre", example = "5")
    private Long cuentaPadreId;

    @Schema(description = "Código de la cuenta padre (grupo)", example = "111.01")
    private String grupo;

    @Schema(description = "Número de nivel jerárquico", example = "4")
    private Integer nivelNumero;

    @Schema(description = "Nombre conceptual del nivel", example = "Cuenta de Nivel 1")
    private String nivelNombre;

    @Schema(description = "Código contable completo (ruta materializada)", example = "111.01.02")
    private String codigo;

    @Schema(description = "Secuencia dentro del padre", example = "2")
    private Integer secuencia;

    @Schema(description = "Descripción de la cuenta", example = "Banco Central del Ecuador")
    private String descripcion;

    @Schema(description = "Tipo de cuenta: 'A' o 'M'", example = "M")
    private Character tipo;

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
}
