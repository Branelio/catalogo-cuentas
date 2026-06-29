package ec.gob.erp.catalogo.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entidad que define la estructura de niveles del catálogo de cuentas contables.
 * Cada nivel especifica cuántos dígitos conforman el código en ese nivel,
 * si usa separador y cuál carácter utiliza.
 *
 * Ejemplo:
 *   Nivel 1 → dígitos: 1, sin separador  (ej: "1")
 *   Nivel 2 → dígitos: 1, sin separador  (ej: "11")
 *   Nivel 3 → dígitos: 1, sin separador  (ej: "111")
 *   Nivel 4 → dígitos: 2, separador "."  (ej: "111.01")
 */
@Entity
@Table(name = "nivel_catalogo", uniqueConstraints = {
        @UniqueConstraint(name = "uk_nivel_catalogo_nivel", columnNames = "nivel")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NivelCatalogo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Integer nivel;

    /**
     * Nombre conceptual del nivel según el clasificador gubernamental.
     * Ejemplos: "Título", "Grupo", "Subgrupo", "Cuenta de Nivel 1", etc.
     */
    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false)
    private Integer digitos;

    @Column(name = "usa_separador", nullable = false)
    private Boolean usaSeparador;

    @Column(name = "caracter_separador", length = 5)
    private String caracterSeparador;
}
