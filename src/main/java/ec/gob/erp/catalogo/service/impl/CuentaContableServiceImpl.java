package ec.gob.erp.catalogo.service.impl;

import ec.gob.erp.catalogo.dto.CuentaContableRequestDTO;
import ec.gob.erp.catalogo.dto.CuentaContableResponseDTO;
import ec.gob.erp.catalogo.dto.CuentaContableTreeResponseDTO;
import ec.gob.erp.catalogo.entity.CuentaContable;
import ec.gob.erp.catalogo.entity.NivelCatalogo;
import ec.gob.erp.catalogo.exception.BusinessRuleException;
import ec.gob.erp.catalogo.exception.ResourceNotFoundException;
import ec.gob.erp.catalogo.mapper.CuentaContableMapper;
import ec.gob.erp.catalogo.repository.CuentaContableRepository;
import ec.gob.erp.catalogo.repository.NivelCatalogoRepository;
import ec.gob.erp.catalogo.service.CuentaContableService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementación del servicio de cuentas contables.
 *
 * Responsabilidades clave:
 * - Autogeneración del código contable basado en el padre y la configuración de niveles.
 * - Gestión de secuencias (automática o manual).
 * - Validación de reglas de negocio (ej: no convertir Agrupadora a Movimiento si tiene hijas).
 * - Construcción recursiva del árbol de cuentas para el frontend.
 * - Paginación con filtros dinámicos.
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
@SuppressWarnings("null")
public class CuentaContableServiceImpl implements CuentaContableService {

    private final CuentaContableRepository cuentaContableRepository;
    private final NivelCatalogoRepository nivelCatalogoRepository;
    private final CuentaContableMapper cuentaContableMapper;

    // ═══════════════════════════════════════════════════════════════════════
    // CREAR CUENTA CONTABLE (con autogeneración de código y secuencia)
    // ═══════════════════════════════════════════════════════════════════════

    @Override
    public CuentaContableResponseDTO crear(CuentaContableRequestDTO dto) {
        CuentaContable cuentaPadre = null;
        NivelCatalogo nivelNuevaCuenta;
        int secuencia;
        String codigoGenerado;

        // 1. Determinar el padre (si aplica)
        if (dto.getCuentaPadreId() != null) {
            cuentaPadre = cuentaContableRepository.findById(dto.getCuentaPadreId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "CuentaContable (padre)", "id", dto.getCuentaPadreId()));

            // Validar que el padre sea tipo Agrupadora
            if (cuentaPadre.esMovimiento()) {
                throw new BusinessRuleException(
                        "No se puede crear una subcuenta bajo una cuenta tipo 'M' (Movimiento). " +
                        "La cuenta padre con código '" + cuentaPadre.getCodigo() + "' debe ser tipo 'A' (Agrupadora).");
            }
        }

        // 2. Determinar el nivel
        if (dto.getNivelNumero() != null) {
            nivelNuevaCuenta = nivelCatalogoRepository.findByNivel(dto.getNivelNumero())
                    .orElseThrow(() -> new BusinessRuleException(
                            "No existe configuración de nivel " + dto.getNivelNumero() + " en el catálogo."));
        } else {
            if (cuentaPadre != null) {
                int nivelHija = cuentaPadre.getNivel().getNivel() + 1;
                nivelNuevaCuenta = nivelCatalogoRepository.findByNivel(nivelHija)
                        .orElseThrow(() -> new BusinessRuleException(
                                String.format("No existe configuración de nivel %d en el catálogo.", nivelHija)));
            } else {
                nivelNuevaCuenta = nivelCatalogoRepository.findByNivel(1)
                        .orElseThrow(() -> new BusinessRuleException(
                                "No existe configuración de nivel 1 para la cuenta raíz."));
            }
        }

        // 3. Determinar secuencia
        secuencia = resolverSecuencia(dto.getSecuencia(), 
                                      cuentaPadre != null ? cuentaPadre.getId() : null, 
                                      nivelNuevaCuenta, 
                                      cuentaPadre == null);

        // 4. Determinar código y validar unicidad
        if (dto.getCodigo() != null && !dto.getCodigo().isBlank()) {
            String codigoLimpio = dto.getCodigo().trim();
            if (cuentaContableRepository.existsByCodigo(codigoLimpio)) {
                throw new BusinessRuleException("El código contable '" + codigoLimpio + "' ya está registrado.");
            }
            codigoGenerado = codigoLimpio;
        } else {
            if (cuentaPadre != null) {
                codigoGenerado = generarCodigo(cuentaPadre.getCodigo(), secuencia, nivelNuevaCuenta);
            } else {
                codigoGenerado = generarCodigoRaiz(secuencia, nivelNuevaCuenta);
            }
            
            // Validar unicidad para el autogenerado también
            if (cuentaContableRepository.existsByCodigo(codigoGenerado)) {
                throw new BusinessRuleException("El código autogenerado '" + codigoGenerado + "' ya existe. Por favor especifique una secuencia o código diferente.");
            }
        }

        // Construir la entidad
        CuentaContable nuevaCuenta = CuentaContable.builder()
                .cuentaPadre(cuentaPadre)
                .nivel(nivelNuevaCuenta)
                .codigo(codigoGenerado)
                .secuencia(secuencia)
                .descripcion(dto.getDescripcion())
                .tipo(dto.getTipo() != null ? dto.getTipo() : 'A')
                .transaccionReciproca(dto.getTransaccionReciproca() != null ? dto.getTransaccionReciproca() : false)
                .aperturaInicial(dto.getAperturaInicial() != null ? dto.getAperturaInicial() : false)
                .itemDebito(dto.getItemDebito())
                .itemCredito(dto.getItemCredito())
                .estado(dto.getEstado() != null ? dto.getEstado() : true)
                .build();

        CuentaContable saved = cuentaContableRepository.save(nuevaCuenta);
        log.info("Cuenta contable creada: código={}, descripción='{}', tipo={}, nivel={}, secuencia={}",
                saved.getCodigo(), saved.getDescripcion(), saved.getTipo(),
                nivelNuevaCuenta.getNivel(), secuencia);

        return cuentaContableMapper.toResponseDTO(saved);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // CONSULTAS
    // ═══════════════════════════════════════════════════════════════════════

    @Override
    @Transactional(readOnly = true)
    public CuentaContableResponseDTO obtenerPorId(Long id) {
        CuentaContable entity = buscarPorIdOrThrow(id);
        return cuentaContableMapper.toResponseDTO(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public CuentaContableResponseDTO obtenerPorCodigo(String codigo) {
        CuentaContable entity = cuentaContableRepository.findByCodigo(codigo)
                .orElseThrow(() -> new ResourceNotFoundException("CuentaContable", "codigo", codigo));
        return cuentaContableMapper.toResponseDTO(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CuentaContableResponseDTO> listarTodas() {
        List<CuentaContable> cuentas = cuentaContableRepository.findByEstadoTrueOrderByCodigoAsc();
        return cuentaContableMapper.toResponseDTOList(cuentas);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CuentaContableResponseDTO> listarPaginado(String codigo, String descripcion,
                                                           Integer nivel, Character tipo, Pageable pageable) {
        // Convertir parámetros vacíos a null para que la query los ignore y formatear con %
        String codigoFiltro = (codigo != null && !codigo.isBlank()) ? "%" + codigo.trim().toLowerCase() + "%" : null;
        String descripcionFiltro = (descripcion != null && !descripcion.isBlank()) ? "%" + descripcion.trim().toLowerCase() + "%" : null;

        Page<CuentaContable> page = cuentaContableRepository.buscarPaginado(
                codigoFiltro, descripcionFiltro, nivel, tipo, pageable);

        return page.map(cuentaContableMapper::toResponseDTO);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // ACTUALIZAR
    // ═══════════════════════════════════════════════════════════════════════

    @Override
    public CuentaContableResponseDTO actualizar(Long id, CuentaContableRequestDTO dto) {
        CuentaContable cuenta = buscarPorIdOrThrow(id);

        // ── Validación crítica: Agrupadora → Movimiento ─────────────────
        if (dto.getTipo() != null && dto.getTipo() == 'M' && cuenta.esAgrupadora()) {
            if (cuentaContableRepository.tieneSubCuentas(id)) {
                throw new BusinessRuleException(
                        "No se puede cambiar el tipo de la cuenta '" + cuenta.getCodigo() +
                        "' de 'A' (Agrupadora) a 'M' (Movimiento) porque tiene subcuentas asociadas. " +
                        "Elimine o reasigne las subcuentas primero.");
            }
        }

        // Validar unicidad del código si cambia
        if (dto.getCodigo() != null && !dto.getCodigo().isBlank() && !dto.getCodigo().trim().equals(cuenta.getCodigo())) {
            String codigoLimpio = dto.getCodigo().trim();
            Optional<CuentaContable> existente = cuentaContableRepository.findByCodigo(codigoLimpio);
            if (existente.isPresent() && !existente.get().getId().equals(id)) {
                throw new BusinessRuleException("El código contable '" + codigoLimpio + "' ya está registrado en otra cuenta.");
            }
            cuenta.setCodigo(codigoLimpio);
        }

        // Validar y actualizar nivel si cambia
        if (dto.getNivelNumero() != null && (cuenta.getNivel() == null || !dto.getNivelNumero().equals(cuenta.getNivel().getNivel()))) {
            NivelCatalogo nuevoNivel = nivelCatalogoRepository.findByNivel(dto.getNivelNumero())
                    .orElseThrow(() -> new BusinessRuleException("No existe la configuración del nivel " + dto.getNivelNumero()));
            cuenta.setNivel(nuevoNivel);
        }

        // Actualizar campos permitidos
        if (dto.getDescripcion() != null) {
            cuenta.setDescripcion(dto.getDescripcion());
        }
        if (dto.getTipo() != null) {
            cuenta.setTipo(dto.getTipo());
        }
        if (dto.getTransaccionReciproca() != null) {
            cuenta.setTransaccionReciproca(dto.getTransaccionReciproca());
        }
        if (dto.getAperturaInicial() != null) {
            cuenta.setAperturaInicial(dto.getAperturaInicial());
        }
        if (dto.getItemDebito() != null) {
            cuenta.setItemDebito(dto.getItemDebito());
        }
        if (dto.getItemCredito() != null) {
            cuenta.setItemCredito(dto.getItemCredito());
        }
        if (dto.getEstado() != null) {
            cuenta.setEstado(dto.getEstado());
        }

        CuentaContable updated = cuentaContableRepository.save(cuenta);
        log.info("Cuenta contable actualizada: id={}, código={}", updated.getId(), updated.getCodigo());
        return cuentaContableMapper.toResponseDTO(updated);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // ELIMINAR
    // ═══════════════════════════════════════════════════════════════════════

    @Override
    public void eliminar(Long id) {
        CuentaContable cuenta = buscarPorIdOrThrow(id);

        if (cuentaContableRepository.tieneSubCuentas(id)) {
            throw new BusinessRuleException(
                    "No se puede eliminar la cuenta '" + cuenta.getCodigo() +
                    "' porque tiene subcuentas asociadas. Elimine las subcuentas primero.");
        }

        cuentaContableRepository.delete(cuenta);
        log.info("Cuenta contable eliminada: id={}, código={}", id, cuenta.getCodigo());
    }

    // ═══════════════════════════════════════════════════════════════════════
    // CONSULTAS EN ÁRBOL
    // ═══════════════════════════════════════════════════════════════════════

    @Override
    @Transactional(readOnly = true)
    public List<CuentaContableTreeResponseDTO> obtenerArbolCompleto() {
        // Obtener todas las cuentas raíz y construir el árbol recursivamente
        List<CuentaContable> raices = cuentaContableRepository.findAllRaices();
        return raices.stream()
                .map(this::construirNodoArbol)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CuentaContableTreeResponseDTO obtenerArbolDesdeNodo(Long cuentaId) {
        CuentaContable cuenta = buscarPorIdOrThrow(cuentaId);
        return construirNodoArbol(cuenta);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // MÉTODOS PRIVADOS - RESOLUCIÓN DE SECUENCIA
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Resuelve la secuencia para una nueva cuenta:
     * - Si el usuario envía secuencia manual: valida que no esté ocupada y que no exceda el rango.
     * - Si no envía: calcula automáticamente la siguiente disponible.
     */
    private int resolverSecuencia(Integer secuenciaManual, Long padreId,
                                   NivelCatalogo nivel, boolean esRaiz) {
        int maxSecuencial = (int) Math.pow(10, nivel.getDigitos()) - 1;

        if (secuenciaManual != null) {
            // Validar rango
            if (secuenciaManual < 1 || secuenciaManual > maxSecuencial) {
                throw new BusinessRuleException(
                        String.format("La secuencia %d está fuera del rango permitido [1-%d] " +
                                "para el nivel %d (%d dígitos).",
                                secuenciaManual, maxSecuencial, nivel.getNivel(), nivel.getDigitos()));
            }
            // Validar que no esté ocupada
            boolean ocupada = esRaiz
                    ? cuentaContableRepository.existsByRaizAndSecuencia(secuenciaManual)
                    : cuentaContableRepository.existsByCuentaPadreIdAndSecuencia(padreId, secuenciaManual);
            if (ocupada) {
                throw new BusinessRuleException(
                        String.format("La secuencia %d ya está ocupada en este nivel.", secuenciaManual));
            }
            return secuenciaManual;
        }

        // Autogeneración: MAX(secuencia) + 1
        Optional<Integer> maxSecuencia = esRaiz
                ? cuentaContableRepository.findMaxSecuenciaRaiz()
                : cuentaContableRepository.findMaxSecuenciaByCuentaPadreId(padreId);

        int siguiente = maxSecuencia.map(s -> s + 1).orElse(1);

        if (siguiente > maxSecuencial) {
            throw new BusinessRuleException(
                    String.format("Se ha alcanzado el número máximo de cuentas (%d) " +
                            "para el nivel %d (máximo %d dígitos).",
                            maxSecuencial, nivel.getNivel(), nivel.getDigitos()));
        }

        return siguiente;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // MÉTODOS PRIVADOS - GENERACIÓN DE CÓDIGO
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Genera el código contable para una cuenta hija.
     * código = códigoPadre + separador (si aplica) + secuenciaFormateada
     */
    private String generarCodigo(String codigoPadre, int secuencia, NivelCatalogo nivelHija) {
        String secuencialFormateado = String.format("%0" + nivelHija.getDigitos() + "d", secuencia);

        StringBuilder codigo = new StringBuilder(codigoPadre);
        if (Boolean.TRUE.equals(nivelHija.getUsaSeparador()) && nivelHija.getCaracterSeparador() != null) {
            codigo.append(nivelHija.getCaracterSeparador());
        }
        codigo.append(secuencialFormateado);

        return codigo.toString();
    }

    /**
     * Genera el código contable para una cuenta raíz (nivel 1).
     */
    private String generarCodigoRaiz(int secuencia, NivelCatalogo nivelRaiz) {
        return String.format("%0" + nivelRaiz.getDigitos() + "d", secuencia);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // MÉTODOS PRIVADOS - CONSTRUCCIÓN DEL ÁRBOL
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Construye recursivamente un nodo del árbol de cuentas.
     * Carga las subcuentas de forma lazy y las convierte a DTOs recursivamente.
     */
    private CuentaContableTreeResponseDTO construirNodoArbol(CuentaContable cuenta) {
        CuentaContableTreeResponseDTO nodo = CuentaContableTreeResponseDTO.builder()
                .id(cuenta.getId())
                .codigo(cuenta.getCodigo())
                .secuencia(cuenta.getSecuencia())
                .descripcion(cuenta.getDescripcion())
                .tipo(cuenta.getTipo())
                .nivelNumero(cuenta.getNivel().getNivel())
                .nivelNombre(cuenta.getNivel().getNombre())
                .transaccionReciproca(cuenta.getTransaccionReciproca())
                .aperturaInicial(cuenta.getAperturaInicial())
                .itemDebito(cuenta.getItemDebito())
                .itemCredito(cuenta.getItemCredito())
                .estado(cuenta.getEstado())
                .build();

        // Cargar subcuentas directas y construir recursivamente
        List<CuentaContable> hijas = cuentaContableRepository.findByCuentaPadreId(cuenta.getId());
        if (!hijas.isEmpty()) {
            List<CuentaContableTreeResponseDTO> subNodos = hijas.stream()
                    .map(this::construirNodoArbol)
                    .collect(Collectors.toList());
            nodo.setSubCuentas(subNodos);
        }

        return nodo;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // UTILIDADES
    // ═══════════════════════════════════════════════════════════════════════

    private CuentaContable buscarPorIdOrThrow(Long id) {
        return cuentaContableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CuentaContable", "id", id));
    }
}
