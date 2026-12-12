package itch.tspw.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import itch.tspw.model.Evento;

public interface EventoRepository extends JpaRepository<Evento, Integer> {
    // Muestra todos los eventos activos (estatus = 1)
    List<Evento> findByEstatus(Integer estatus);

    // Filtros para el buscador de eventos
    List<Evento> findByEstatusAndTituloContainingIgnoreCase(Integer estatus, String titulo);
    List<Evento> findByEstatusAndCategoriaId(Integer estatus, Integer idCategoria);
    List<Evento> findByEstatusAndTituloContainingIgnoreCaseAndCategoriaId(Integer estatus, String titulo, Integer idCategoria);

    // Busca por titulo para reactivar si estaba en estatus 0
    Optional<Evento> findByTituloIgnoreCase(String titulo);
}