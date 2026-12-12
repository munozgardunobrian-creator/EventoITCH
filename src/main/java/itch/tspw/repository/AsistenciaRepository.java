package itch.tspw.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import itch.tspw.model.Asistencia;
import itch.tspw.model.ReporteEventoDTO;

public interface AsistenciaRepository extends JpaRepository<Asistencia, Integer> {

    List<Asistencia> findByEstatusOrderByFechaHoraIngresoDesc(Integer estatus);

    Optional<Asistencia> findFirstByInscripcionId(Integer idInscripcion);

    Optional<Asistencia> findByInscripcionIdAndFechaAsistencia(Integer idInscripcion, LocalDate fechaAsistencia);

    long countByInscripcionIdAndEstatus(Integer idInscripcion, Integer estatus);

    long countByInscripcionEventoIdAndEstatus(Integer idEvento, Integer estatus);

    @Query("SELECT new itch.tspw.model.ReporteEventoDTO(" +
           "a.inscripcion.evento.id, a.inscripcion.evento.titulo, COUNT(a)) " +
           "FROM Asistencia a " +
           "WHERE a.estatus = 1 AND a.presente = true " +
           "AND (:fechaInicio IS NULL OR a.fechaAsistencia >= :fechaInicio) " +
           "AND (:fechaFin IS NULL OR a.fechaAsistencia <= :fechaFin) " +
           "AND (:idEvento IS NULL OR a.inscripcion.evento.id = :idEvento) " +
           "GROUP BY a.inscripcion.evento.id, a.inscripcion.evento.titulo " +
           "ORDER BY COUNT(a) DESC")
    List<ReporteEventoDTO> obtenerReporteAsistenciaPorEvento(
            @Param("fechaInicio") LocalDate fechaInicio,
            @Param("fechaFin") LocalDate fechaFin,
            @Param("idEvento") Integer idEvento);
}