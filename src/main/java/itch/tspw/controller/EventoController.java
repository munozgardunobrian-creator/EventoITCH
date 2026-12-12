package itch.tspw.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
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
import itch.tspw.model.Espacio;
import itch.tspw.model.Evento;
import itch.tspw.repository.AgendaRepository;
import itch.tspw.service.IAgendaService;
import itch.tspw.service.ICategoriaService;
import itch.tspw.service.IEspacioService;
import itch.tspw.service.IEventoService;

@Controller
@RequestMapping("/evento")
public class EventoController {

    @Autowired
    private IEventoService eventoService;

    @Autowired
    private ICategoriaService categoriaService;

    @Autowired
    private IEspacioService espacioService;

    @Autowired
    private IAgendaService agendaService;

    @Autowired
    private AgendaRepository agendaRepo;

    @GetMapping("/listaevento")
    public String mostrarListaEventos(Model model) {
        List<Evento> lista = eventoService.buscarTodosEventos();
        model.addAttribute("eventos", lista);
        model.addAttribute("categorias", categoriaService.buscarTodasCategorias());
        return "evento/tablaEventos";
    }

    @GetMapping("/buscar")
    public String buscarEventos(
            @RequestParam(value = "titulo", required = false) String titulo,
            @RequestParam(value = "idCategoria", required = false) Integer idCategoria,
            Model model) {
        List<Evento> lista = eventoService.buscarPorTituloYCategoria(titulo, idCategoria);
        model.addAttribute("eventos", lista);
        model.addAttribute("categorias", categoriaService.buscarTodasCategorias());
        model.addAttribute("tituloBusqueda", titulo);
        model.addAttribute("idCategoriaBusqueda", idCategoria);
        return "evento/tablaEventos";
    }

    @GetMapping("/nuevoevento")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("evento", new Evento());
        model.addAttribute("categorias", categoriaService.buscarTodasCategorias());
        model.addAttribute("espacios", espacioService.buscarEspaciosDisponibles());
        return "evento/formEvento";
    }

    @GetMapping("/editar/{id}")
    public String editarEvento(@PathVariable("id") int idEvento, Model model) {
        Evento evento = eventoService.buscarEventoPorId(idEvento);
        model.addAttribute("evento", evento);
        model.addAttribute("categorias", categoriaService.buscarTodasCategorias());
        model.addAttribute("espacios", espacioService.buscarEspaciosDisponibles());

        List<Agenda> agendas = agendaRepo.findByEventoIdAndEstatus(idEvento, 1);
        if (!agendas.isEmpty()) {
            agendas.sort(Comparator.comparing(Agenda::getFecha));
            Agenda primera = agendas.get(0);
            Agenda ultima = agendas.get(agendas.size() - 1);
            model.addAttribute("fechaEvento", primera.getFecha());
            model.addAttribute("fechaInicioEvento", primera.getFecha());
            model.addAttribute("fechaFinEvento", ultima.getFecha());
            model.addAttribute("horaInicioEvento", primera.getHoraInicio());
            model.addAttribute("horaFinEvento", primera.getHoraFin());
        }

        return "evento/formEvento";
    }

    @GetMapping("/detalle/{id}")
    public String verDetalleEvento(@PathVariable("id") int idEvento, Model model) {
        Evento evento = eventoService.buscarEventoPorId(idEvento);
        model.addAttribute("evento", evento);
        return "evento/detalleEvento";
    }

    @PostMapping("/guardar")
    public String guardarEvento(Evento evento,
            @RequestParam(value = "fechaEvento", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fechaEvento,
            @RequestParam(value = "fechaInicioEvento", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fechaInicioEvento,
            @RequestParam(value = "fechaFinEvento", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fechaFinEvento,
            @RequestParam(value = "horaInicioEvento", required = false) @DateTimeFormat(pattern = "HH:mm") LocalTime horaInicioEvento,
            @RequestParam(value = "horaFinEvento", required = false) @DateTimeFormat(pattern = "HH:mm") LocalTime horaFinEvento,
            RedirectAttributes attributes,
            Model model) {

        // Compatibilidad si el formulario envia fechaEvento o fechaInicioEvento/fechaFinEvento
        LocalDate inicio = (fechaInicioEvento != null) ? fechaInicioEvento : fechaEvento;
        LocalDate fin = (fechaFinEvento != null) ? fechaFinEvento : inicio;

        Espacio espacioSeleccionado = espacioService.buscarEspacioPorId(evento.getEspacio().getId());

        if (espacioSeleccionado != null && evento.getCupoMaximo() != null
                && evento.getCupoMaximo() > espacioSeleccionado.getCapacidad()) {
            return devolverErrorFormulario(model,
                    "El cupo máximo del evento (" + evento.getCupoMaximo()
                    + ") supera la capacidad del espacio " + espacioSeleccionado.getNombre()
                    + " (" + espacioSeleccionado.getCapacidad() + " personas).",
                    inicio, fin, horaInicioEvento, horaFinEvento);
        }

        if (inicio != null && fin != null && horaInicioEvento != null && horaFinEvento != null) {
            if (inicio.isBefore(LocalDate.now())) {
                return devolverErrorFormulario(model,
                        "La fecha de inicio no puede ser una fecha atrasada (" + inicio + ").",
                        inicio, fin, horaInicioEvento, horaFinEvento);
            }
            if (fin.isBefore(inicio)) {
                return devolverErrorFormulario(model,
                        "La fecha de finalización (" + fin + ") no puede ser anterior a la fecha de inicio (" + inicio + ").",
                        inicio, fin, horaInicioEvento, horaFinEvento);
            }
            if (!horaFinEvento.isAfter(horaInicioEvento)) {
                return devolverErrorFormulario(model,
                        "La hora de finalización debe ser posterior a la hora de inicio.",
                        inicio, fin, horaInicioEvento, horaFinEvento);
            }

            List<Agenda> agendasPrevias = (evento.getId() != null)
                    ? agendaRepo.findByEventoIdAndEstatus(evento.getId(), 1) : List.of();
            List<Integer> idsPropios = agendasPrevias.stream().map(Agenda::getId).toList();

            for (LocalDate dia = inicio; !dia.isAfter(fin); dia = dia.plusDays(1)) {
                List<Agenda> reservasEseDia = agendaRepo.findByEspacioIdAndFechaAndEstatus(
                        evento.getEspacio().getId(), dia, 1);

                for (Agenda existente : reservasEseDia) {
                    if (idsPropios.contains(existente.getId())) {
                        continue; // Ignorar reservas anteriores del mismo evento que se esta editando
                    }
                    boolean traslapa = horaInicioEvento.isBefore(existente.getHoraFin())
                            && horaFinEvento.isAfter(existente.getHoraInicio());
                    if (traslapa) {
                        return devolverErrorFormulario(model,
                                "El espacio '" + espacioSeleccionado.getNombre()
                                + "' ya está reservado el día " + dia + " por el evento '"
                                + existente.getEvento().getTitulo() + "'.",
                                inicio, fin, horaInicioEvento, horaFinEvento);
                    }
                }
            }
        }

        Evento eventoGuardado = eventoService.guardarEvento(evento);

        // Reemplazar agendas anteriores del evento por el nuevo rango de fechas
        if (inicio != null && fin != null && horaInicioEvento != null && horaFinEvento != null) {
            List<Agenda> agendasAnteriores = agendaRepo.findByEventoIdAndEstatus(eventoGuardado.getId(), 1);
            for (Agenda ant : agendasAnteriores) {
                ant.setEstatus(0);
                ant.setEstadoDisponibilidad("LIBRE");
                agendaRepo.save(ant);
            }

            for (LocalDate dia = inicio; !dia.isAfter(fin); dia = dia.plusDays(1)) {
                Agenda nuevaSesion = new Agenda();
                nuevaSesion.setEvento(eventoGuardado);
                nuevaSesion.setEspacio(eventoGuardado.getEspacio());
                nuevaSesion.setFecha(dia);
                nuevaSesion.setHoraInicio(horaInicioEvento);
                nuevaSesion.setHoraFin(horaFinEvento);
                nuevaSesion.setEstadoDisponibilidad("RESERVADO");
                agendaService.guardarAgenda(nuevaSesion);
            }
        }

        attributes.addFlashAttribute("msg", "Evento actualizado y programado del " + inicio + " al " + fin + ".");
        return "redirect:/evento/listaevento";
    }

    private String devolverErrorFormulario(Model model, String mensajeError,
            LocalDate inicio, LocalDate fin, LocalTime horaInicioEvento, LocalTime horaFinEvento) {
        model.addAttribute("error", mensajeError);
        model.addAttribute("categorias", categoriaService.buscarTodasCategorias());
        model.addAttribute("espacios", espacioService.buscarEspaciosDisponibles());
        model.addAttribute("fechaEvento", inicio);
        model.addAttribute("fechaInicioEvento", inicio);
        model.addAttribute("fechaFinEvento", fin);
        model.addAttribute("horaInicioEvento", horaInicioEvento);
        model.addAttribute("horaFinEvento", horaFinEvento);
        return "evento/formEvento";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarEvento(@PathVariable("id") int idEvento, RedirectAttributes attributes) {
        eventoService.eliminarEvento(idEvento);
        attributes.addFlashAttribute("msg", "Evento dado de baja (Estatus: 0 - Cancelado).");
        return "redirect:/evento/listaevento";
    }
}