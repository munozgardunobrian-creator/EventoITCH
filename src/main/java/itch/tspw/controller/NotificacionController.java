package itch.tspw.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import itch.tspw.model.Autenticacion;
import itch.tspw.model.Notificacion;
import itch.tspw.repository.AutenticacionRepository;
import itch.tspw.service.INotificacionService;

@Controller
@RequestMapping("/notificacion")
public class NotificacionController {

    @Autowired
    private INotificacionService notificacionService;

    @Autowired
    private AutenticacionRepository authRepo;

    @GetMapping("/listanotificacion")
    public String listarNotificaciones(Authentication auth, Model model) {
        List<Notificacion> lista = notificacionService.buscarTodasNotificaciones();

        if (auth != null) {
            boolean esStaff = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ORGANIZADOR")
                                || a.getAuthority().equals("ROLE_ADMINISTRADOR"));

            if (!esStaff) {
                Autenticacion cuenta = authRepo.findByUsernameIgnoreCase(auth.getName()).orElse(null);
                if (cuenta != null && cuenta.getUsuario() != null) {
                    Integer idUsuarioActual = cuenta.getUsuario().getId();
                    lista = lista.stream()
                            .filter(n -> n.getUsuario() != null && idUsuarioActual.equals(n.getUsuario().getId()))
                            .collect(Collectors.toList());
                } else {
                    lista = List.of();
                }
            }
        }

        model.addAttribute("notificaciones", lista);
        return "notificacion/tablaNotificaciones";
    }

    @GetMapping("/leer/{id}")
    public String marcarLeida(@PathVariable("id") Integer id, RedirectAttributes attributes) {
        notificacionService.marcarComoLeida(id);
        attributes.addFlashAttribute("msg", "Notificación marcada como leída.");
        return "redirect:/notificacion/listanotificacion";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarNotificacion(@PathVariable("id") Integer id, RedirectAttributes attributes) {
        notificacionService.eliminarNotificacion(id);
        attributes.addFlashAttribute("msg", "Notificación dada de baja.");
        return "redirect:/notificacion/listanotificacion";
    }
}