package ec.gob.erp.catalogo.repository;

import ec.gob.erp.catalogo.entity.CuentaContable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA para la entidad CuentaContable.
 * Incluye consultas personalizadas para la gestión del árbol jerárquico.
 */
@Repository
public interface CuentaContableRepository extends JpaRepository<CuentaContable, Long> {

    /**
     * Busca una cuenta por su código contable único (ruta materializada).
     */
    Optional<CuentaContable> findByCodigo(String codigo);

    /**
     * Verifica si existe una cuenta con el código dado.
     */
    boolean existsByCodigo(String codigo);

    /**
     * Obtiene todas las cuentas raíz (nivel 1, sin padre) ordenadas por código.
     */
    @Query("SELECT c FROM CuentaContable c WHERE c.cuentaPadre IS NULL ORDER BY c.codigo ASC")
    List<CuentaContable> findAllRaices();

    /**
     * Obtiene las subcuentas directas de una cuenta padre, ordenadas por código.
     */
    @Query("SELECT c FROM CuentaContable c WHERE c.cuentaPadre.id = :padreId ORDER BY c.codigo ASC")
    List<CuentaContable> findByCuentaPadreId(@Param("padreId") Long padreId);

    /**
     * Cuenta el número de hijas directas de una cuenta padre.
     * Utilizado para calcular el siguiente secuencial al crear una nueva cuenta.
     */
    @Query("SELECT COUNT(c) FROM CuentaContable c WHERE c.cuentaPadre.id = :padreId")
    long countByCuentaPadreId(@Param("padreId") Long padreId);

    /**
     * Obtiene el código máximo entre las subcuentas directas de un padre.
     * Útil para determinar el siguiente secuencial de forma precisa,
     * evitando huecos provocados por eliminaciones.
     */
    @Query("SELECT MAX(c.codigo) FROM CuentaContable c WHERE c.cuentaPadre.id = :padreId")
    Optional<String> findMaxCodigoByCuentaPadreId(@Param("padreId") Long padreId);

    /**
     * Obtiene la secuencia máxima entre las subcuentas directas de un padre.
     */
    @Query("SELECT MAX(c.secuencia) FROM CuentaContable c WHERE c.cuentaPadre.id = :padreId")
    Optional<Integer> findMaxSecuenciaByCuentaPadreId(@Param("padreId") Long padreId);

    /**
     * Obtiene el código máximo entre las cuentas raíz (sin padre).
     */
    @Query("SELECT MAX(c.codigo) FROM CuentaContable c WHERE c.cuentaPadre IS NULL")
    Optional<String> findMaxCodigoRaiz();

    /**
     * Obtiene la secuencia máxima entre las cuentas raíz (sin padre).
     */
    @Query("SELECT MAX(c.secuencia) FROM CuentaContable c WHERE c.cuentaPadre IS NULL")
    Optional<Integer> findMaxSecuenciaRaiz();

    /**
     * Verifica si una cuenta tiene subcuentas (hijas).
     */
    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM CuentaContable c WHERE c.cuentaPadre.id = :padreId")
    boolean tieneSubCuentas(@Param("padreId") Long padreId);

    /**
     * Verifica si existe una subcuenta del padre con la secuencia dada.
     */
    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM CuentaContable c " +
           "WHERE c.cuentaPadre.id = :padreId AND c.secuencia = :secuencia")
    boolean existsByCuentaPadreIdAndSecuencia(@Param("padreId") Long padreId, @Param("secuencia") Integer secuencia);

    /**
     * Verifica si existe una cuenta raíz con la secuencia dada.
     */
    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM CuentaContable c " +
           "WHERE c.cuentaPadre IS NULL AND c.secuencia = :secuencia")
    boolean existsByRaizAndSecuencia(@Param("secuencia") Integer secuencia);

    /**
     * Obtiene todas las cuentas raíz con sus relaciones cargadas (para árbol completo).
     * Utiliza JOIN FETCH para evitar N+1 en el primer nivel.
     */
    @Query("SELECT DISTINCT c FROM CuentaContable c " +
           "LEFT JOIN FETCH c.subCuentas s " +
           "LEFT JOIN FETCH c.nivel " +
           "WHERE c.cuentaPadre IS NULL " +
           "ORDER BY c.codigo ASC")
    List<CuentaContable> findAllRaicesConSubCuentas();

    /**
     * Obtiene todas las cuentas activas ordenadas por código.
     */
    List<CuentaContable> findByEstadoTrueOrderByCodigoAsc();

    /**
     * Búsqueda paginada con filtros dinámicos opcionales.
     * Los parámetros null se ignoran (filtro desactivado).
     */
    @Query("SELECT c FROM CuentaContable c " +
           "WHERE (:codigo IS NULL OR LOWER(c.codigo) LIKE :codigo) " +
           "AND (:descripcion IS NULL OR LOWER(c.descripcion) LIKE :descripcion) " +
           "AND (:nivel IS NULL OR c.nivel.nivel = :nivel) " +
           "AND (:tipo IS NULL OR c.tipo = :tipo) " +
           "AND c.estado = true " +
           "ORDER BY c.codigo ASC")
    Page<CuentaContable> buscarPaginado(
            @Param("codigo") String codigo,
            @Param("descripcion") String descripcion,
            @Param("nivel") Integer nivel,
            @Param("tipo") Character tipo,
            Pageable pageable);
}
