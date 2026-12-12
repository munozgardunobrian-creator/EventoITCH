package itch.tspw.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import itch.tspw.model.Agenda;
import itch.tspw.model.Clima;
import itch.tspw.model.Espacio;
import itch.tspw.model.Evento;
import itch.tspw.repository.AgendaRepository;
import itch.tspw.service.IAgendaService;
import itch.tspw.service.IClimaService;
import itch.tspw.service.IEspacioService;
import itch.tspw.service.IEventoService;
import itch.tspw.service.INotificacionService;

@Controller
@RequestMapping("/clima")
public class ClimaController {

    @Autowired
    private IClimaService climaService;

    @Autowired
    private IEventoService eventoService;

    @Autowired
    private IEspacioService espacioService;

    @Autowired
    private IAgendaService agendaService;

    @Autowired
    private AgendaRepository agendaRepo;

    @Autowired
    private INotificacionService notificacionService;

    @GetMapping("/panel")
    public String mostrarPanelClima(Model model) {
        model.addAttribute("eventos", eventoService.buscarTodosEventos());
        model.addAttribute("historialClima", climaService.buscarHistorialClima());
        model.addAttribute("espacios", espacioService.buscarEspaciosDisponibles());
        return "clima/panelClima";
    }

    // ESCENARIO 3: Consulta en tiempo real a la API externa Open-Meteo
    @GetMapping("/consultar/{idEvento}")
    public String consultarClimaApi(@PathVariable("idEvento") Integer idEvento, RedirectAttributes attributes) {
        Evento evento = eventoService.buscarEventoPorId(idEvento);
        if (evento != null) {
            Clima resultado = climaService.consultarClimaApiParaEvento(evento);
            if (Boolean.TRUE.equals(resultado.getAlertaRiesgo())) {
                attributes.addFlashAttribute("alertaRiesgo",
                        "“Evento en riesgo por condiciones meteorológicas” — Evento: " + evento.getTitulo()
                        + " (Probabilidad de lluvia: " + resultado.getProbabilidadLluvia() + "%)");
                attributes.addFlashAttribute("eventoEnRiesgoId", evento.getId());
            } else {
                attributes.addFlashAttribute("msg", "Pronóstico consultado en API externa para '"
                        + evento.getTitulo() + "': Condiciones favorables (" + resultado.getTemperatura() + " °C).");
            }
        }
        return "redirect:/clima/panel";
    }

    // Boton auxiliar para simular lluvia intensa (>80%) y demostrar los Escenarios 3 y 4 en clase
    @GetMapping("/simular-riesgo/{idEvento}")
    public String simularRiesgo(@PathVariable("idEvento") Integer idEvento, RedirectAttributes attributes) {
        Evento evento = eventoService.buscarEventoPorId(idEvento);
        if (evento != null) {
            Clima resultado = climaService.simularRiesgoClimaticoParaPrueba(evento);
            attributes.addFlashAttribute("alertaRiesgo",
                    "“Evento en riesgo por condiciones meteorológicas” — Evento: " + evento.getTitulo()
                    + " (Prob. lluvia: " + resultado.getProbabilidadLluvia() + "%, Viento: " + resultado.getVelocidadViento() + " km/h).");
            attributes.addFlashAttribute("eventoEnRiesgoId", evento.getId());
        }
        return "redirect:/clima/panel";
    }

    // ESCENARIO 4: El organizador toma una de las 4 decisiones y se valida disponibilidad en Agenda
    @PostMapping("/decision")
    public String aplicarDecisionOrganizador(
            @RequestParam("idEvento") Integer idEvento,
            @RequestParam("accion") String accion,
            @RequestParam(value = "idNuevoEspacio", required = false) Integer idNuevoEspacio,
            @RequestParam(value = "nuevaFecha", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate nuevaFecha,
            @RequestParam(value = "nuevaHoraInicio", required = false) @DateTimeFormat(pattern = "HH:mm") LocalTime nuevaHoraInicio,
            @RequestParam(value = "nuevaHoraFin", required = false) @DateTimeFormat(pattern = "HH:mm") LocalTime nuevaHoraFin,
            RedirectAttributes attributes) {

        Evento evento = eventoService.buscarEventoPorId(idEvento);
        if (evento == null) {
            return "redirect:/clima/panel";
        }

        List<Agenda> agendasActuales = agendaRepo.findByEventoIdAndEstatus(evento.getId(), 1);
        Agenda agendaEvento = agendasActuales.isEmpty() ? null : agendasActuales.get(0);

        switch (accion) {
            case "MANTENER":
                evento.setEstado("MANTENIDO");
                eventoService.guardarEvento(evento);
                notificacionService.notificarCambioEvento(evento,
                        "Evento Mantenido: " + evento.getTitulo(),
                        "A pesar del pronóstico meteorológico, el organizador confirmó que el evento '"
                        + evento.getTitulo() + "' se mantiene en pie con precauciones.");
                attributes.addFlashAttribute("msg", "Decisión aplicada: Mantener el evento. Se generó la notificación.");
                break;

            case "CAMBIAR_UBICACION":
                if (idNuevoEspacio == null) {
                    mantenerAlertaConError(evento, "Debe seleccionar el nuevo espacio para cambiar la ubicación.", attributes);
                    return "redirect:/clima/panel";
                }
                Espacio nuevoEspacio = espacioService.buscarEspacioPorId(idNuevoEspacio);
                if (nuevoEspacio == null) {
                    mantenerAlertaConError(evento, "El espacio seleccionado no es válido.", attributes);
                    return "redirect:/clima/panel";
                }

                // 1. Validar que el nuevo espacio soporte el cupo maximo del evento
                if (evento.getCupoMaximo() != null && evento.getCupoMaximo() > nuevoEspacio.getCapacidad()) {
                    mantenerAlertaConError(evento, "Conflicto de capacidad: El recinto '" + nuevoEspacio.getNombre()
                            + "' tiene capacidad para " + nuevoEspacio.getCapacidad()
                            + " personas, pero el evento requiere cupo para " + evento.getCupoMaximo() + ".", attributes);
                    return "redirect:/clima/panel";
                }

                // 2. Si el evento tiene agenda activa, validar que el nuevo espacio no este ocupado en esa fecha y hora
                if (agendaEvento != null) {
                    boolean ocupado = agendaService.existeTraslapeHorario(
                            nuevoEspacio.getId(),
                            agendaEvento.getFecha(),
                            agendaEvento.getHoraInicio(),
                            agendaEvento.getHoraFin(),
                            agendaEvento.getId());

                    if (ocupado) {
                        mantenerAlertaConError(evento, "Conflicto en Agenda: El espacio '" + nuevoEspacio.getNombre()
                                + "' ya está reservado el " + agendaEvento.getFecha() + " de "
                                + agendaEvento.getHoraInicio() + " a " + agendaEvento.getHoraFin() + ".", attributes);
                        return "redirect:/clima/panel";
                    }

                    agendaEvento.setEspacio(nuevoEspacio);
                    agendaService.guardarAgenda(agendaEvento);
                }

                evento.setEspacio(nuevoEspacio);
                evento.setEsAlAireLibre(nuevoEspacio.getEsAlAireLibre());
                evento.setEstado("CAMBIO_UBICACION");
                eventoService.guardarEvento(evento);

                notificacionService.notificarCambioEvento(evento,
                        "Cambio de Ubicación por Clima: " + evento.getTitulo(),
                        "Por condiciones meteorológicas, el evento '" + evento.getTitulo()
                        + "' cambió su sede al recinto: " + nuevoEspacio.getNombre() + ".");
                attributes.addFlashAttribute("msg", "Ubicación actualizada a '" + nuevoEspacio.getNombre()
                        + "' sin traslapes en agenda y notificación enviada a los participantes.");
                break;

            case "REPROGRAMAR":
                if (nuevaFecha == null || nuevaHoraInicio == null || nuevaHoraFin == null) {
                    mantenerAlertaConError(evento, "Para reprogramar el evento debe indicar la nueva fecha, hora de inicio y hora de fin.", attributes);
                    return "redirect:/clima/panel";
                }

                if (!nuevaHoraFin.isAfter(nuevaHoraInicio)) {
                    mantenerAlertaConError(evento, "Error de horario: La nueva hora de finalización debe ser posterior a la hora de inicio.", attributes);
                    return "redirect:/clima/panel";
                }

                Integer idAgendaActual = (agendaEvento != null) ? agendaEvento.getId() : null;
                boolean hayTraslape = agendaService.existeTraslapeHorario(
                        evento.getEspacio().getId(),
                        nuevaFecha,
                        nuevaHoraInicio,
                        nuevaHoraFin,
                        idAgendaActual);

                if (hayTraslape) {
                    mantenerAlertaConError(evento, "Conflicto de horario: El espacio '" + evento.getEspacio().getNombre()
                            + "' ya está ocupado el día " + nuevaFecha + " en el horario seleccionado.", attributes);
                    return "redirect:/clima/panel";
                }

                evento.setEstado("REPROGRAMADO");
                eventoService.guardarEvento(evento);

                Agenda agendaActualizar = (agendaEvento != null) ? agendaEvento : new Agenda();
                agendaActualizar.setEvento(evento);
                agendaActualizar.setEspacio(evento.getEspacio());
                agendaActualizar.setFecha(nuevaFecha);
                agendaActualizar.setHoraInicio(nuevaHoraInicio);
                agendaActualizar.setHoraFin(nuevaHoraFin);
                agendaActualizar.setEstadoDisponibilidad("RESERVADO");
                agendaService.guardarAgenda(agendaActualizar);

                notificacionService.notificarCambioEvento(evento,
                        "Evento Reprogramado por Clima: " + evento.getTitulo(),
                        "Debido a condiciones meteorológicas adversas, el evento '" + evento.getTitulo()
                        + "' ha sido reprogramado para la fecha " + nuevaFecha
                        + " de " + nuevaHoraInicio + " a " + nuevaHoraFin + ".");
                attributes.addFlashAttribute("msg", "Evento reprogramado sin conflictos en Agenda y notificaciones enviadas a los inscritos.");
                break;

            case "CANCELAR":
                evento.setEstado("CANCELADO");
                eventoService.guardarEvento(evento);

                // Liberar sus reservas en la agenda
                for (Agenda ag : agendasActuales) {
                    ag.setEstadoDisponibilidad("CANCELADO");
                    ag.setEstatus(0);
                    agendaRepo.save(ag);
                }

                notificacionService.notificarCambioEvento(evento,
                        "Cancelación Oficial de Evento: " + evento.getTitulo(),
                        "Se informa que el evento '" + evento.getTitulo()
                        + "' ha sido CANCELADO por riesgo meteorológico en las instalaciones del ITCH.");
                attributes.addFlashAttribute("msg", "Evento cancelado y notificaciones generadas para los estudiantes inscritos.");
                break;
        }

        return "redirect:/clima/panel";
    }

    private void mantenerAlertaConError(Evento evento, String mensajeError, RedirectAttributes attributes) {
        attributes.addFlashAttribute("errorDecision", mensajeError);
        attributes.addFlashAttribute("alertaRiesgo",
                "“Evento en riesgo por condiciones meteorológicas” — Evento: " + evento.getTitulo());
        attributes.addFlashAttribute("eventoEnRiesgoId", evento.getId());
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarRegistroClima(@PathVariable("id") Integer id, RedirectAttributes attributes) {
        climaService.eliminarClima(id);
        attributes.addFlashAttribute("msg", "Registro meteorológico dado de baja (Estatus: 0).");
        return "redirect:/clima/panel";
    }
}