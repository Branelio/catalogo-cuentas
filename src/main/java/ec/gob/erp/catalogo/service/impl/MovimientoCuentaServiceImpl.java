package ec.gob.erp.catalogo.service.impl;

import ec.gob.erp.catalogo.dto.MovimientoCuentaRequestDTO;
import ec.gob.erp.catalogo.dto.MovimientoCuentaResponseDTO;
import ec.gob.erp.catalogo.entity.CuentaContable;
import ec.gob.erp.catalogo.entity.MovimientoCuenta;
import ec.gob.erp.catalogo.exception.BusinessRuleException;
import ec.gob.erp.catalogo.exception.ResourceNotFoundException;
import ec.gob.erp.catalogo.mapper.MovimientoCuentaMapper;
import ec.gob.erp.catalogo.repository.CuentaContableRepository;
import ec.gob.erp.catalogo.repository.MovimientoCuentaRepository;
import ec.gob.erp.catalogo.service.MovimientoCuentaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Implementación del servicio de movimientos contables.
 * Aplica validaciones de negocio:
 * - Solo se permiten movimientos en cuentas tipo 'M' (Movimiento).
 * - El debe y haber no pueden ser ambos mayores a 0 en el mismo registro.
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
@SuppressWarnings("null")
public class MovimientoCuentaServiceImpl implements MovimientoCuentaService {

    private final MovimientoCuentaRepository movimientoCuentaRepository;
    private final CuentaContableRepository cuentaContableRepository;
    private final MovimientoCuentaMapper movimientoCuentaMapper;

    @Override
    public MovimientoCuentaResponseDTO crear(MovimientoCuentaRequestDTO dto) {
        CuentaContable cuenta = cuentaContableRepository.findById(dto.getCuentaContableId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "CuentaContable", "id", dto.getCuentaContableId()));

        // Validar que la cuenta sea tipo Movimiento
        if (!cuenta.esMovimiento()) {
            throw new BusinessRuleException(
                    "Solo se pueden registrar movimientos en cuentas tipo 'M' (Movimiento). " +
                    "La cuenta '" + cuenta.getCodigo() + "' es tipo '" + cuenta.getTipo() + "' (Agrupadora).");
        }

        // Validar que no sean ambos > 0
        if (dto.getDebe().compareTo(BigDecimal.ZERO) > 0 && dto.getHaber().compareTo(BigDecimal.ZERO) > 0) {
            throw new BusinessRuleException(
                    "Un movimiento contable no puede tener valores mayores a cero " +
                    "tanto en el Debe como en el Haber simultáneamente.");
        }

        MovimientoCuenta movimiento = MovimientoCuenta.builder()
                .cuentaContable(cuenta)
                .debe(dto.getDebe())
                .haber(dto.getHaber())
                .build();

        MovimientoCuenta saved = movimientoCuentaRepository.save(movimiento);
        log.info("Movimiento creado: id={}, cuenta={}, debe={}, haber={}",
                saved.getId(), cuenta.getCodigo(), saved.getDebe(), saved.getHaber());

        return movimientoCuentaMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public MovimientoCuentaResponseDTO obtenerPorId(Long id) {
        MovimientoCuenta entity = movimientoCuentaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MovimientoCuenta", "id", id));
        return movimientoCuentaMapper.toResponseDTO(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoCuentaResponseDTO> listarPorCuenta(Long cuentaContableId) {
        // Verificar que la cuenta existe
        if (!cuentaContableRepository.existsById(cuentaContableId)) {
            throw new ResourceNotFoundException("CuentaContable", "id", cuentaContableId);
        }
        List<MovimientoCuenta> movimientos = movimientoCuentaRepository.findByCuentaContableId(cuentaContableId);
        return movimientoCuentaMapper.toResponseDTOList(movimientos);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoCuentaResponseDTO> listarTodos() {
        return movimientoCuentaMapper.toResponseDTOList(movimientoCuentaRepository.findAll());
    }

    @Override
    public void eliminar(Long id) {
        if (!movimientoCuentaRepository.existsById(id)) {
            throw new ResourceNotFoundException("MovimientoCuenta", "id", id);
        }
        movimientoCuentaRepository.deleteById(id);
        log.info("Movimiento eliminado: id={}", id);
    }
}
