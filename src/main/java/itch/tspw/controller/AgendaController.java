package itch.tspw.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import itch.tspw.model.Agenda;
import itch.tspw.service.IAgendaService;
import itch.tspw.service.IEspacioService;
import itch.tspw.service.IEventoService;

@Controller
@RequestMapping("/agenda")
public class AgendaController {

    @Autowired
    private IAgendaService agendaService;

    @Autowired
    private IEventoService eventoService;

    @Autowired
    private IEspacioService espacioService;
    


    @GetMapping("/listaagenda")
    public String mostrarListaAgenda(Model model) {
        List<Agenda> lista = agendaService.buscarTodasAgendas();
        model.addAttribute("agendas", lista);
        return "agenda/tablaAgendas";
    }

    @GetMapping("/nuevaagenda")
    public String mostrarFormularioNueva(Model model) {
        model.addAttribute("agenda", new Agenda());
        model.addAttribute("eventos", eventoService.buscarTodosEventos());
        model.addAttribute("espacios", espacioService.buscarEspaciosDisponibles());
        return "agenda/formAgenda";
    }

    @GetMapping("/editar/{id}")
    public String editarAgenda(@PathVariable("id") int idAgenda, Model model) {
        Agenda agenda = agendaService.buscarAgendaPorId(idAgenda);
        model.addAttribute("agenda", agenda);
        model.addAttribute("eventos", eventoService.buscarTodosEventos());
        model.addAttribute("espacios", espacioService.buscarEspaciosDisponibles());
        return "agenda/formAgenda";
    }

    @PostMapping("/guardar")
    public String guardarAgenda(Agenda agenda, RedirectAttributes attributes, Model model) {
        if (!agenda.getHoraFin().isAfter(agenda.getHoraInicio())) {
            model.addAttribute("error", "La hora de fin debe ser posterior a la hora de inicio.");
            model.addAttribute("eventos", eventoService.buscarTodosEventos());
            model.addAttribute("espacios", espacioService.buscarEspaciosDisponibles());
            return "agenda/formAgenda";
        }

        boolean hayTraslape = agendaService.existeTraslapeHorario(
                agenda.getEspacio().getId(),
                agenda.getFecha(),
                agenda.getHoraInicio(),
                agenda.getHoraFin(),
                agenda.getId());

        if (hayTraslape) {
            model.addAttribute("error", "Conflicto de horario: El espacio seleccionado ya está reservado en ese rango de horas.");
            model.addAttribute("eventos", eventoService.buscarTodosEventos());
            model.addAttribute("espacios", espacioService.buscarEspaciosDisponibles());
            return "agenda/formAgenda";
        }

        agendaService.guardarAgenda(agenda);
        attributes.addFlashAttribute("msg", "Horario reservado en la agenda sin conflictos.");
        return "redirect:/agenda/listaagenda";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarAgenda(@PathVariable("id") int idAgenda, RedirectAttributes attributes) {
        agendaService.eliminarAgenda(idAgenda);
        attributes.addFlashAttribute("msg", "Reserva liberada de la agenda (Estatus: 0).");
        return "redirect:/agenda/listaagenda";
    }
}