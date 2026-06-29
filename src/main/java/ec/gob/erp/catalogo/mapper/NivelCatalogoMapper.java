package ec.gob.erp.catalogo.mapper;

import ec.gob.erp.catalogo.dto.NivelCatalogoDTO;
import ec.gob.erp.catalogo.entity.NivelCatalogo;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import java.util.List;

/**
 * Mapper MapStruct para conversiones entre NivelCatalogo y su DTO.
 */
@Mapper(componentModel = "spring")
public interface NivelCatalogoMapper {

    NivelCatalogoDTO toDTO(NivelCatalogo entity);

    NivelCatalogo toEntity(NivelCatalogoDTO dto);

    List<NivelCatalogoDTO> toDTOList(List<NivelCatalogo> entities);

    void updateEntityFromDTO(NivelCatalogoDTO dto, @MappingTarget NivelCatalogo entity);
}
