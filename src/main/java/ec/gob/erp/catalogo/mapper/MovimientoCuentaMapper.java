package ec.gob.erp.catalogo.mapper;

import ec.gob.erp.catalogo.dto.MovimientoCuentaResponseDTO;
import ec.gob.erp.catalogo.entity.MovimientoCuenta;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * Mapper MapStruct para conversiones entre MovimientoCuenta y sus DTOs.
 */
@Mapper(componentModel = "spring")
public interface MovimientoCuentaMapper {

    @Mapping(source = "cuentaContable.id", target = "cuentaContableId")
    @Mapping(source = "cuentaContable.codigo", target = "cuentaContableCodigo")
    @Mapping(source = "cuentaContable.descripcion", target = "cuentaContableDescripcion")
    MovimientoCuentaResponseDTO toResponseDTO(MovimientoCuenta entity);

    List<MovimientoCuentaResponseDTO> toResponseDTOList(List<MovimientoCuenta> entities);
}
