package itch.tspw.controller;

import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import itch.tspw.model.Autenticacion;
import itch.tspw.model.DiaExcepcion;
import itch.tspw.model.TipoUsuario;
import itch.tspw.model.Usuario;
import itch.tspw.repository.AutenticacionRepository;
import itch.tspw.repository.DiaExcepcionRepository;
import itch.tspw.repository.TipoUsuarioRepository;
import itch.tspw.repository.UsuarioRepository;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired private AutenticacionRepository authRepo;
    @Autowired private UsuarioRepository usuarioRepo;
    @Autowired private TipoUsuarioRepository tipoRepo;
    @Autowired private DiaExcepcionRepository excepcionRepo;

    @GetMapping("/usuarios")
    public String panelAdmin(Model model) {
        model.addAttribute("cuentas", authRepo.findAll());
        model.addAttribute("roles", tipoRepo.findAll());
        model.addAttribute("excepciones", excepcionRepo.findByEstatusOrderByFechaAsc(1));
        return "admin/panelAdmin";
    }

    @PostMapping("/cambiar-rol")
    public String cambiarRol(@RequestParam("idAuth") Integer idAuth,
                             @RequestParam("idTipoUsuario") Integer idTipoUsuario,
                             RedirectAttributes attributes) {
        Autenticacion auth = authRepo.findById(idAuth).orElse(null);
        TipoUsuario nuevoRol = tipoRepo.findById(idTipoUsuario).orElse(null);
        if (auth != null && nuevoRol != null) {
            auth.setTipoUsuario(nuevoRol);
            auth.getUsuario().setTipoUsuario(nuevoRol.getNombre());
            usuarioRepo.save(auth.getUsuario());
            authRepo.save(auth);
            attributes.addFlashAttribute("msg", "Rol actualizado a " + nuevoRol.getNombre() + " para " + auth.getUsername());
        }
        return "redirect:/admin/usuarios";
    }

    @GetMapping("/toggle-estado/{idUsuario}")
    public String toggleEstado(@PathVariable("idUsuario") Integer idUsuario, RedirectAttributes attributes) {
        Usuario u = usuarioRepo.findById(idUsuario).orElse(null);
        if (u != null) {
            u.setEstado(u.getEstado() == 1 ? 0 : 1);
            usuarioRepo.save(u);
            attributes.addFlashAttribute("msg", "Usuario " + u.getNombre() + (u.getEstado() == 1 ? " HABILITADO." : " DESHABILITADO."));
        }
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/editar-usuario")
    public String editarUsuario(@RequestParam("idUsuario") Integer idUsuario,
                                @RequestParam("nombre") String nombre,
                                @RequestParam("apellidos") String apellidos,
                                @RequestParam("email") String email,
                                RedirectAttributes attributes) {
        Usuario u = usuarioRepo.findById(idUsuario).orElse(null);
        if (u != null) {
            u.setNombre(nombre.trim());
            u.setApellidos(apellidos.trim());
            u.setEmail(email.trim().toLowerCase());
            usuarioRepo.save(u);
            attributes.addFlashAttribute("msg", "Datos de usuario actualizados.");
        }
        return "redirect:/admin/usuarios";
    }

    // Activar un sábado o domingo para permitir agendar eventos
    @PostMapping("/excepciones/guardar")
    public String guardarDiaExcepcion(
            @RequestParam("fecha") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fecha,
            @RequestParam("motivo") String motivo,
            RedirectAttributes attributes) {
        DiaExcepcion ex = excepcionRepo.findByFechaAndEstatus(fecha, 1).orElse(new DiaExcepcion());
        ex.setFecha(fecha);
        ex.setMotivo(motivo);
        ex.setEstatus(1);
        excepcionRepo.save(ex);
        attributes.addFlashAttribute("msg", "Día de excepción habilitado: " + fecha);
        return "redirect:/admin/usuarios";
    }

    @GetMapping("/excepciones/eliminar/{id}")
    public String eliminarDiaExcepcion(@PathVariable("id") Integer id, RedirectAttributes attributes) {
        excepcionRepo.findById(id).ifPresent(ex -> {
            ex.setEstatus(0);
            excepcionRepo.save(ex);
        });
        attributes.addFlashAttribute("msg", "Excepción de fin de semana desactivada.");
        return "redirect:/admin/usuarios";
    }
}