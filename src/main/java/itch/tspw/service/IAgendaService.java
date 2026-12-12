package itch.tspw.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import itch.tspw.model.Agenda;

public interface IAgendaService {
    List<Agenda> buscarTodasAgendas();
    Agenda buscarAgendaPorId(Integer idAgenda);
    boolean existeTraslapeHorario(Integer idEspacio, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, Integer idAgendaActual);
    void guardarAgenda(Agenda agenda);
    void eliminarAgenda(Integer idAgenda);
}