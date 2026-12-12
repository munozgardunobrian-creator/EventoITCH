package itch.tspw.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import itch.tspw.model.DiaExcepcion;

public interface DiaExcepcionRepository extends JpaRepository<DiaExcepcion, Integer> {
    Optional<DiaExcepcion> findByFechaAndEstatus(LocalDate fecha, Integer estatus);
    List<DiaExcepcion> findByEstatusOrderByFechaAsc(Integer estatus);
}