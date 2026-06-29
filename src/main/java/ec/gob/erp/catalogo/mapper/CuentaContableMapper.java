package ec.gob.erp.catalogo.mapper;

import ec.gob.erp.catalogo.dto.CuentaContableResponseDTO;
import ec.gob.erp.catalogo.dto.CuentaContableTreeResponseDTO;
import ec.gob.erp.catalogo.entity.CuentaContable;
import org.mapstruct.*;

import java.util.List;

/**
 * Mapper MapStruct para conversiones entre CuentaContable y sus DTOs.
 * Incluye mapeo recursivo para la estructura de árbol.
 */
@Mapper(componentModel = "spring")
public interface CuentaContableMapper {

    // ─── Mapeo plano (sin subCuentas) ───────────────────────────────────

    @Mapping(source = "cuentaPadre.id", target = "cuentaPadreId")
    @Mapping(source = "cuentaPadre.codigo", target = "grupo")
    @Mapping(source = "nivel.nivel", target = "nivelNumero")
    @Mapping(source = "nivel.nombre", target = "nivelNombre")
    CuentaContableResponseDTO toResponseDTO(CuentaContable entity);

    List<CuentaContableResponseDTO> toResponseDTOList(List<CuentaContable> entities);

    // ─── Mapeo recursivo para el árbol ──────────────────────────────────

    @Mapping(source = "nivel.nivel", target = "nivelNumero")
    @Mapping(source = "nivel.nombre", target = "nivelNombre")
    @Mapping(source = "subCuentas", target = "subCuentas")
    CuentaContableTreeResponseDTO toTreeDTO(CuentaContable entity);

    List<CuentaContableTreeResponseDTO> toTreeDTOList(List<CuentaContable> entities);
}
