package itch.tspw.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import itch.tspw.model.Agenda;

public interface AgendaRepository extends JpaRepository<Agenda, Integer> {
    // Lista todas las agendas activas (estatus = 1)
    List<Agenda> findByEstatus(Integer estatus);

    // Busca las reservas activas de un espacio en una fecha especifica para validar que no haya traslape
    List<Agenda> findByEspacioIdAndFechaAndEstatus(Integer idEspacio, LocalDate fecha, Integer estatus);

    // Busca las agendas asociadas a un evento especifico
    List<Agenda> findByEventoIdAndEstatus(Integer idEvento, Integer estatus);
}