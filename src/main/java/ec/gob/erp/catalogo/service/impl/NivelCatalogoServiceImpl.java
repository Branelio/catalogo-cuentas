package ec.gob.erp.catalogo.service.impl;

import ec.gob.erp.catalogo.dto.NivelCatalogoDTO;
import ec.gob.erp.catalogo.entity.NivelCatalogo;
import ec.gob.erp.catalogo.exception.BusinessRuleException;
import ec.gob.erp.catalogo.exception.ResourceNotFoundException;
import ec.gob.erp.catalogo.mapper.NivelCatalogoMapper;
import ec.gob.erp.catalogo.repository.NivelCatalogoRepository;
import ec.gob.erp.catalogo.service.NivelCatalogoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementación del servicio de gestión de niveles del catálogo contable.
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
@SuppressWarnings("null")
public class NivelCatalogoServiceImpl implements NivelCatalogoService {

    private final NivelCatalogoRepository nivelCatalogoRepository;
    private final NivelCatalogoMapper nivelCatalogoMapper;

    @Override
    public NivelCatalogoDTO crear(NivelCatalogoDTO dto) {
        if (nivelCatalogoRepository.existsByNivel(dto.getNivel())) {
            throw new BusinessRuleException(
                    String.format("Ya existe un nivel con el número: %d", dto.getNivel()));
        }

        NivelCatalogo entity = nivelCatalogoMapper.toEntity(dto);
        NivelCatalogo saved = nivelCatalogoRepository.save(entity);
        log.info("Nivel de catálogo creado: nivel={}, dígitos={}", saved.getNivel(), saved.getDigitos());
        return nivelCatalogoMapper.toDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public NivelCatalogoDTO obtenerPorId(Long id) {
        NivelCatalogo entity = nivelCatalogoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("NivelCatalogo", "id", id));
        return nivelCatalogoMapper.toDTO(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NivelCatalogoDTO> listarTodos() {
        return nivelCatalogoMapper.toDTOList(nivelCatalogoRepository.findAll());
    }

    @Override
    public NivelCatalogoDTO actualizar(Long id, NivelCatalogoDTO dto) {
        NivelCatalogo entity = nivelCatalogoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("NivelCatalogo", "id", id));

        nivelCatalogoMapper.updateEntityFromDTO(dto, entity);
        NivelCatalogo updated = nivelCatalogoRepository.save(entity);
        log.info("Nivel de catálogo actualizado: id={}", updated.getId());
        return nivelCatalogoMapper.toDTO(updated);
    }

    @Override
    public void eliminar(Long id) {
        if (!nivelCatalogoRepository.existsById(id)) {
            throw new ResourceNotFoundException("NivelCatalogo", "id", id);
        }
        nivelCatalogoRepository.deleteById(id);
        log.info("Nivel de catálogo eliminado: id={}", id);
    }
}
