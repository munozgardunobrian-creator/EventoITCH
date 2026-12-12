package itch.tspw.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import itch.tspw.model.Clima;

public interface ClimaRepository extends JpaRepository<Clima, Integer> {
    List<Clima> findByEstatusOrderByFechaConsultaDesc(Integer estatus);
    Optional<Clima> findFirstByEventoIdAndEstatusOrderByFechaConsultaDesc(Integer idEvento, Integer estatus);
}