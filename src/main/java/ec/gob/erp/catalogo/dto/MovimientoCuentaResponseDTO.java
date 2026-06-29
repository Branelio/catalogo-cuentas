package ec.gob.erp.catalogo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;

/**
 * DTO de respuesta para un movimiento contable.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Respuesta de un movimiento contable")
public class MovimientoCuentaResponseDTO {

    @Schema(description = "ID del movimiento", example = "1")
    private Long id;

    @Schema(description = "ID de la cuenta contable", example = "15")
    private Long cuentaContableId;

    @Schema(description = "Código de la cuenta contable", example = "111.01.02")
    private String cuentaContableCodigo;

    @Schema(description = "Descripción de la cuenta contable", example = "Recursos Fiscales")
    private String cuentaContableDescripcion;

    @Schema(description = "Monto en el Debe", example = "10.00")
    private BigDecimal debe;

    @Schema(description = "Monto en el Haber", example = "0.00")
    private BigDecimal haber;
}
