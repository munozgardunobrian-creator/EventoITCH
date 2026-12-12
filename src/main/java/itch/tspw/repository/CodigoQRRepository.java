package itch.tspw.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import itch.tspw.model.CodigoQR;

public interface CodigoQRRepository extends JpaRepository<CodigoQR, Integer> {
    List<CodigoQR> findByEstatus(Integer estatus);
    Optional<CodigoQR> findByInscripcionId(Integer idInscripcion);
    Optional<CodigoQR> findByTokenCodigoIgnoreCaseAndEstatus(String tokenCodigo, Integer estatus);
}