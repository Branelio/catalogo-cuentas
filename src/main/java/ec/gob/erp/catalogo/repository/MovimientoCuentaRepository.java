package ec.gob.erp.catalogo.repository;

import ec.gob.erp.catalogo.entity.MovimientoCuenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio JPA para la entidad MovimientoCuenta.
 */
@Repository
public interface MovimientoCuentaRepository extends JpaRepository<MovimientoCuenta, Long> {

    /**
     * Obtiene todos los movimientos de una cuenta contable específica.
     */
    @Query("SELECT m FROM MovimientoCuenta m WHERE m.cuentaContable.id = :cuentaId ORDER BY m.id ASC")
    List<MovimientoCuenta> findByCuentaContableId(@Param("cuentaId") Long cuentaId);
}
