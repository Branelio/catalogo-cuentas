package ec.gob.erp.catalogo.repository;

import ec.gob.erp.catalogo.entity.NivelCatalogo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositorio JPA para la entidad NivelCatalogo.
 */
@Repository
public interface NivelCatalogoRepository extends JpaRepository<NivelCatalogo, Long> {

    /**
     * Busca un nivel por su número ordinal.
     */
    Optional<NivelCatalogo> findByNivel(Integer nivel);

    /**
     * Verifica si existe un nivel con el número dado.
     */
    boolean existsByNivel(Integer nivel);
}
