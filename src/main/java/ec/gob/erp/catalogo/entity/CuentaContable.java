package ec.gob.erp.catalogo.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Entidad principal del catálogo de cuentas contables.
 * Implementa un árbol jerárquico autorreferenciado con ruta materializada (código).
 *
 * Tipo:
 *   'A' = Agrupadora (nodos intermedios con hijas)
 *   'M' = Movimiento  (hojas que reciben transacciones)
 */
@Entity
@Table(name = "cuenta_contable", uniqueConstraints = {
        @UniqueConstraint(name = "uk_cuenta_contable_codigo", columnNames = "codigo")
}, indexes = {
        @Index(name = "idx_cuenta_contable_padre", columnList = "cuenta_padre_id"),
        @Index(name = "idx_cuenta_contable_tipo", columnList = "tipo"),
        @Index(name = "idx_cuenta_contable_estado", columnList = "estado")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CuentaContable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Referencia a la cuenta padre. Null para cuentas de nivel 1 (raíces).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cuenta_padre_id",
            foreignKey = @ForeignKey(name = "fk_cuenta_padre"))
    @JsonIgnore
    private CuentaContable cuentaPadre;

    /**
     * Lista de subcuentas (hijas directas).
     */
    @OneToMany(mappedBy = "cuentaPadre", cascade = CascadeType.ALL, orphanRemoval = false)
    @OrderBy("codigo ASC")
    @Builder.Default
    private List<CuentaContable> subCuentas = new ArrayList<>();

    /**
     * Nivel jerárquico al que pertenece esta cuenta.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nivel_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_cuenta_nivel"))
    private NivelCatalogo nivel;

    /**
     * Código contable completo (ruta materializada).
     * Ejemplo: "111.01.02"
     */
    @Column(nullable = false, unique = true, length = 50)
    private String codigo;

    /**
     * Descripción de la cuenta contable.
     */
    @Column(nullable = false, length = 500)
    private String descripcion;

    /**
     * Tipo de cuenta: 'A' (Agrupadora) o 'M' (Movimiento).
     */
    @Column(nullable = false, length = 1)
    private Character tipo;

    /**
     * Indica si la cuenta permite transacciones recíprocas.
     */
    @Column(name = "transaccion_reciproca", nullable = false)
    @Builder.Default
    private Boolean transaccionReciproca = false;

    /**
     * Estado de la cuenta: true = activa, false = inactiva.
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean estado = true;

    /**
     * Secuencia numérica de la cuenta dentro de su padre.
     * Se usa para generar el código contable.
     */
    @Column(nullable = false)
    private Integer secuencia;

    /**
     * Indica si la cuenta participa en la apertura inicial del ejercicio.
     */
    @Column(name = "apertura_inicial", nullable = false)
    @Builder.Default
    private Boolean aperturaInicial = false;

    /**
     * Código presupuestario asociado al Débito (Asociación Presupuestaria).
     * Ej: "87.01.03", "11", "51"
     */
    @Column(name = "item_debito", length = 50)
    private String itemDebito;

    /**
     * Código presupuestario asociado al Crédito (Asociación Presupuestaria).
     * Ej: "27.01.03", "11", "51"
     */
    @Column(name = "item_credito", length = 50)
    private String itemCredito;

    // ─── Métodos de conveniencia ────────────────────────────────────────

    public boolean tieneSubCuentas() {
        return subCuentas != null && !subCuentas.isEmpty();
    }

    public boolean esAgrupadora() {
        return tipo != null && tipo == 'A';
    }

    public boolean esMovimiento() {
        return tipo != null && tipo == 'M';
    }
}
