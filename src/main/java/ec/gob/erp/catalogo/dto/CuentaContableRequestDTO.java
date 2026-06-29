package ec.gob.erp.catalogo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * DTO de entrada para la creación y actualización de una cuenta contable.
 * El código se genera automáticamente en el backend a partir del padre y las reglas de nivel.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Datos de entrada para crear o actualizar una cuenta contable")
public class CuentaContableRequestDTO {

    @Schema(description = "ID de la cuenta padre (null para cuentas de nivel 1 / raíces)",
            example = "5", nullable = true)
    private Long cuentaPadreId;

    @Schema(description = "Código contable completo (ruta materializada)",
            example = "111.01.02", nullable = true)
    private String codigo;

    @Schema(description = "Número de nivel jerárquico",
            example = "4", nullable = true)
    private Integer nivelNumero;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(max = 500, message = "La descripción no debe exceder 500 caracteres")
    @Schema(description = "Descripción de la cuenta contable",
            example = "Activos Corrientes", requiredMode = Schema.RequiredMode.REQUIRED)
    private String descripcion;

    @Schema(description = "Tipo de cuenta: 'A' = Agrupadora, 'M' = Movimiento. " +
            "Por defecto 'A' si se omite al crear.",
            example = "A", allowableValues = {"A", "M"})
    private Character tipo;

    @Schema(description = "Secuencia manual (opcional). Si no se envía, se autogenera.",
            example = "1", nullable = true)
    private Integer secuencia;

    @Schema(description = "Indica si la cuenta permite transacciones recíprocas",
            example = "false")
    private Boolean transaccionReciproca;

    @Schema(description = "Indica si la cuenta participa en la apertura inicial del ejercicio",
            example = "false")
    private Boolean aperturaInicial;

    @Schema(description = "Código presupuestario asociado al Débito",
            example = "87.01.03", nullable = true)
    private String itemDebito;

    @Schema(description = "Código presupuestario asociado al Crédito",
            example = "27.01.03", nullable = true)
    private String itemCredito;

    @Schema(description = "Estado de la cuenta: true = activa, false = inactiva",
            example = "true")
    private Boolean estado;
}
