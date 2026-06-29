package ec.gob.erp.catalogo.service;

import ec.gob.erp.catalogo.dto.CuentaContableRequestDTO;
import ec.gob.erp.catalogo.dto.CuentaContableResponseDTO;
import ec.gob.erp.catalogo.dto.CuentaContableTreeResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Contrato de servicio para la gestión de cuentas contables.
 * Incluye lógica de autogeneración de códigos, validaciones de negocio
 * y consultas en formato de árbol.
 */
public interface CuentaContableService {

    /**
     * Crea una nueva cuenta contable.
     * El código se genera automáticamente a partir del padre y la configuración de niveles.
     */
    CuentaContableResponseDTO crear(CuentaContableRequestDTO dto);

    /**
     * Obtiene una cuenta contable por su ID.
     */
    CuentaContableResponseDTO obtenerPorId(Long id);

    /**
     * Obtiene una cuenta contable por su código (ruta materializada).
     */
    CuentaContableResponseDTO obtenerPorCodigo(String codigo);

    /**
     * Lista todas las cuentas contables en formato plano, ordenadas por código.
     */
    List<CuentaContableResponseDTO> listarTodas();

    /**
     * Lista cuentas contables con paginación y filtros opcionales.
     */
    Page<CuentaContableResponseDTO> listarPaginado(String codigo, String descripcion,
                                                    Integer nivel, Character tipo, Pageable pageable);

    /**
     * Actualiza una cuenta contable existente.
     * Aplica la validación: no permite cambiar tipo 'A' → 'M' si tiene hijas.
     */
    CuentaContableResponseDTO actualizar(Long id, CuentaContableRequestDTO dto);

    /**
     * Elimina (lógicamente o física) una cuenta contable.
     */
    void eliminar(Long id);

    /**
     * Retorna el catálogo completo en formato de árbol jerárquico (nodos anidados).
     */
    List<CuentaContableTreeResponseDTO> obtenerArbolCompleto();

    /**
     * Retorna el subárbol desde un nodo específico.
     */
    CuentaContableTreeResponseDTO obtenerArbolDesdeNodo(Long cuentaId);
}
