package ec.gob.erp.catalogo.service;

import ec.gob.erp.catalogo.dto.MovimientoCuentaRequestDTO;
import ec.gob.erp.catalogo.dto.MovimientoCuentaResponseDTO;

import java.util.List;

/**
 * Contrato de servicio para la gestión de movimientos contables.
 */
public interface MovimientoCuentaService {

    /**
     * Registra un nuevo movimiento contable.
     * Solo se permite en cuentas tipo 'M' (Movimiento).
     */
    MovimientoCuentaResponseDTO crear(MovimientoCuentaRequestDTO dto);

    /**
     * Obtiene un movimiento por su ID.
     */
    MovimientoCuentaResponseDTO obtenerPorId(Long id);

    /**
     * Lista todos los movimientos de una cuenta contable específica.
     */
    List<MovimientoCuentaResponseDTO> listarPorCuenta(Long cuentaContableId);

    /**
     * Lista todos los movimientos contables.
     */
    List<MovimientoCuentaResponseDTO> listarTodos();

    /**
     * Elimina un movimiento contable.
     */
    void eliminar(Long id);
}
