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
import itch.tspw.model.Constancia;
import itch.tspw.repository.AutenticacionRepository;
import itch.tspw.service.IAsistenciaConstanciaService;

@Controller
@RequestMapping("/constancia")
public class ConstanciaController {

    @Autowired
    private IAsistenciaConstanciaService asistenciaConstanciaService;

    @Autowired
    private AutenticacionRepository authRepo;

    @GetMapping("/listaconstancia")
    public String listarConstancias(Authentication auth, Model model) {
        List<Constancia> lista = asistenciaConstanciaService.buscarTodasConstancias();

        if (auth != null) {
            boolean esStaff = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ORGANIZADOR")
                                || a.getAuthority().equals("ROLE_ADMINISTRADOR"));

            if (!esStaff) {
                Autenticacion cuenta = authRepo.findByUsernameIgnoreCase(auth.getName()).orElse(null);
                if (cuenta != null && cuenta.getUsuario() != null) {
                    Integer idUsuarioActual = cuenta.getUsuario().getId();
                    lista = lista.stream()
                            .filter(c -> c.getAsistencia() != null
                                      && c.getAsistencia().getInscripcion() != null
                                      && c.getAsistencia().getInscripcion().getEstudiante() != null
                                      && idUsuarioActual.equals(c.getAsistencia().getInscripcion().getEstudiante().getId()))
                            .collect(Collectors.toList());
                } else {
                    lista = List.of();
                }
            }
        }

        model.addAttribute("constancias", lista);
        return "constancia/tablaConstancias";
    }

    @GetMapping("/emitir/{idAsistencia}")
    public String emitirConstancia(@PathVariable("idAsistencia") Integer idAsistencia, RedirectAttributes attributes) {
        try {
            Constancia c = asistenciaConstanciaService.emitirConstancia(idAsistencia);
            if (c != null) {
                attributes.addFlashAttribute("msg", "Constancia emitida con folio: " + c.getFolio());
            }
            return "redirect:/constancia/listaconstancia";
        } catch (IllegalStateException ex) {
            attributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/asistencia/listaasistencia";
        }
    }

    @GetMapping("/ver/{id}")
    public String verConstancia(@PathVariable("id") Integer id, Authentication auth, Model model) {
        Constancia constancia = asistenciaConstanciaService.buscarConstanciaPorId(id);
        if (constancia == null) {
            return "redirect:/constancia/listaconstancia";
        }

        boolean esStaff = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ORGANIZADOR")
                            || a.getAuthority().equals("ROLE_ADMINISTRADOR"));

        if (!esStaff) {
            Autenticacion cuenta = (auth != null)
                    ? authRepo.findByUsernameIgnoreCase(auth.getName()).orElse(null)
                    : null;

            Integer idActual = (cuenta != null && cuenta.getUsuario() != null) ? cuenta.getUsuario().getId() : null;
            Integer idDueno = (constancia.getAsistencia() != null
                    && constancia.getAsistencia().getInscripcion() != null
                    && constancia.getAsistencia().getInscripcion().getEstudiante() != null)
                    ? constancia.getAsistencia().getInscripcion().getEstudiante().getId()
                    : null;

            if (idActual == null || !idActual.equals(idDueno)) {
                return "redirect:/acceso-denegado";
            }
        }

        model.addAttribute("constancia", constancia);
        return "constancia/verConstancia";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarConstancia(@PathVariable("id") Integer id, RedirectAttributes attributes) {
        asistenciaConstanciaService.eliminarConstancia(id);
        attributes.addFlashAttribute("msg", "Constancia cancelada (Estatus: 0).");
        return "redirect:/constancia/listaconstancia";
    }
}