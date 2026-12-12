package itch.tspw.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import itch.tspw.model.Constancia;

public interface ConstanciaRepository extends JpaRepository<Constancia, Integer> {
    List<Constancia> findByEstatusOrderByFechaEmisionDesc(Integer estatus);
    Optional<Constancia> findByAsistenciaId(Integer idAsistencia);
    Optional<Constancia> findByFolioIgnoreCase(String folio);
}