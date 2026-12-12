package itch.tspw.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import itch.tspw.model.Inscripcion;

public interface InscripcionRepository extends JpaRepository<Inscripcion, Integer> {
    List<Inscripcion> findByEstatus(Integer estatus);
    List<Inscripcion> findByEventoIdAndEstatus(Integer idEvento, Integer estatus);
    long countByEventoIdAndEstadoAndEstatus(Integer idEvento, String estado, Integer estatus);
    Optional<Inscripcion> findByEventoIdAndEstudianteNumeroControlIgnoreCase(Integer idEvento, String numeroControl);
}