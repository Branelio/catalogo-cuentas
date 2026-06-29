package ec.gob.erp.catalogo.dto;

import lombok.*;

/**
 * DTO para operaciones CRUD sobre NivelCatalogo.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NivelCatalogoDTO {

    private Long id;
    private Integer nivel;
    private String nombre;
    private Integer digitos;
    private Boolean usaSeparador;
    private String caracterSeparador;
}
