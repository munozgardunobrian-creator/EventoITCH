package itch.tspw.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import itch.tspw.model.Agenda;
import itch.tspw.repository.AgendaRepository;
import itch.tspw.repository.DiaExcepcionRepository;

@Service
public class AgendaServiceImp implements IAgendaService {

    @Autowired
    private AgendaRepository agendaRepo;
    
    @Autowired
    private DiaExcepcionRepository diaExcepcionRepo;

    @Override
    public List<Agenda> buscarTodasAgendas() {
        return agendaRepo.findByEstatus(1);
    }
    
    //pendiente
    private void validarDiaHabilOExcepcion(LocalDate fecha) {
        java.time.DayOfWeek diaSemana = fecha.getDayOfWeek();
        boolean esFinDeSemana = (diaSemana == java.time.DayOfWeek.SATURDAY || diaSemana == java.time.DayOfWeek.SUNDAY);

        if (esFinDeSemana) {
            boolean tieneExcepcion = diaExcepcionRepo.findByFechaAndEstatus(fecha, 1).isPresent();
            if (!tieneExcepcion) {
                throw new IllegalStateException("No se pueden agendar eventos en sábado o domingo (" + fecha
                        + "). El Administrador debe habilitar este día como excepción.");
            }
        }
    }

    @Override
    public Agenda buscarAgendaPorId(Integer idAgenda) {
        return agendaRepo.findById(idAgenda).orElse(null);
    }

    @Override
    public boolean existeTraslapeHorario(Integer idEspacio, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, Integer idAgendaActual) {
        List<Agenda> reservasDelDia = agendaRepo.findByEspacioIdAndFechaAndEstatus(idEspacio, fecha, 1);

        for (Agenda reserva : reservasDelDia) {
            // Ignorar la misma reserva si estamos editando
            if (idAgendaActual != null && reserva.getId().equals(idAgendaActual)) {
                continue;
            }
            if (!"CANCELADO".equalsIgnoreCase(reserva.getEstadoDisponibilidad())) {
                // Regla de traslape: (HoraInicioNueva < HoraFinExistente) Y (HoraFinNueva > HoraInicioExistente)
                if (horaInicio.isBefore(reserva.getHoraFin()) && horaFin.isAfter(reserva.getHoraInicio())) {
                    return true; // Hay traslape
                }
            }
        }
        return false; // Espacio disponible en ese horario
    }

    @Override
    public void guardarAgenda(Agenda agenda) {
        agenda.setEstatus(1);
        if (agenda.getEstadoDisponibilidad() == null || agenda.getEstadoDisponibilidad().isEmpty()) {
            agenda.setEstadoDisponibilidad("RESERVADO");
        }
        agendaRepo.save(agenda);
    }

    @Override
    public void eliminarAgenda(Integer idAgenda) {
        Agenda agenda = buscarAgendaPorId(idAgenda);
        if (agenda != null) {
            agenda.setEstatus(0); // Borrado logico
            agenda.setEstadoDisponibilidad("LIBRE");
            agendaRepo.save(agenda);
        }
    }
}