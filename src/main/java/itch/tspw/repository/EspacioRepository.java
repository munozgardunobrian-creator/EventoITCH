package itch.tspw.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import itch.tspw.model.Espacio;

public interface EspacioRepository extends JpaRepository<Espacio, Integer> {
    // Muestra unicamente los espacios activos (estado = 1)
    List<Espacio> findByEstado(Integer estado);

    // Muestra los espacios activos y que ademas esten DISPONIBLES (util para el registro de Eventos)
    List<Espacio> findByEstadoAndEstadoDisponibilidad(Integer estado, String estadoDisponibilidad);

    // Busca por nombre para reactivar a 1 si ya existia en 0
    Optional<Espacio> findByNombreIgnoreCase(String nombre);
}