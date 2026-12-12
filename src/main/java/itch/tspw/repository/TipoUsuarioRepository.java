package itch.tspw.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import itch.tspw.model.TipoUsuario;

public interface TipoUsuarioRepository extends JpaRepository<TipoUsuario, Integer> {
    Optional<TipoUsuario> findByNombreIgnoreCase(String nombre);
}
