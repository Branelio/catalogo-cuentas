package ec.gob.erp.catalogo.service;

import ec.gob.erp.catalogo.dto.NivelCatalogoDTO;

import java.util.List;

/**
 * Contrato de servicio para la gestión de niveles del catálogo contable.
 */
public interface NivelCatalogoService {

    NivelCatalogoDTO crear(NivelCatalogoDTO dto);

    NivelCatalogoDTO obtenerPorId(Long id);

    List<NivelCatalogoDTO> listarTodos();

    NivelCatalogoDTO actualizar(Long id, NivelCatalogoDTO dto);

    void eliminar(Long id);
}
