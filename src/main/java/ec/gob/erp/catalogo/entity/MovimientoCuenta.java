package ec.gob.erp.catalogo.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Entidad que representa un movimiento contable (asiento) sobre una cuenta.
 * Cada movimiento registra un monto en el Debe y/o en el Haber.
 *
 * Regla de negocio:
 *   Solo se pueden registrar movimientos en cuentas tipo 'M' (Movimiento).
 */
@Entity
@Table(name = "movimiento_cuenta", indexes = {
        @Index(name = "idx_movimiento_cuenta_contable", columnList = "cuenta_contable_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovimientoCuenta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Cuenta contable a la que pertenece este movimiento.
     * Debe ser una cuenta tipo 'M' (Movimiento).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cuenta_contable_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_movimiento_cuenta_contable"))
    private CuentaContable cuentaContable;

    /**
     * Monto registrado en el Debe (columna izquierda de la partida doble).
     */
    @Column(nullable = false, precision = 19, scale = 2)
    @Builder.Default
    private BigDecimal debe = BigDecimal.ZERO;

    /**
     * Monto registrado en el Haber (columna derecha de la partida doble).
     */
    @Column(nullable = false, precision = 19, scale = 2)
    @Builder.Default
    private BigDecimal haber = BigDecimal.ZERO;
}
