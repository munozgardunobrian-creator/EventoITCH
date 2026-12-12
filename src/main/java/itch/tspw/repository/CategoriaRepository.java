package itch.tspw.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import itch.tspw.model.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {
    
    List<Categoria> findByEstado(Integer estado);

    Optional<Categoria> findByNombreIgnoreCase(String nombre);
}