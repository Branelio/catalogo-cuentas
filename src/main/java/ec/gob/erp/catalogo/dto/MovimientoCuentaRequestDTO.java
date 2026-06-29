package ec.gob.erp.catalogo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

/**
 * DTO de entrada para registrar un movimiento contable.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Datos de entrada para registrar un movimiento contable")
public class MovimientoCuentaRequestDTO {

    @NotNull(message = "El ID de la cuenta contable es obligatorio")
    @Schema(description = "ID de la cuenta contable tipo 'M' (Movimiento)",
            example = "15", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long cuentaContableId;

    @NotNull(message = "El monto del Debe es obligatorio")
    @DecimalMin(value = "0.0", message = "El monto del Debe no puede ser negativo")
    @Schema(description = "Monto registrado en el Debe", example = "10.00")
    private BigDecimal debe;

    @NotNull(message = "El monto del Haber es obligatorio")
    @DecimalMin(value = "0.0", message = "El monto del Haber no puede ser negativo")
    @Schema(description = "Monto registrado en el Haber", example = "0.00")
    private BigDecimal haber;
}
