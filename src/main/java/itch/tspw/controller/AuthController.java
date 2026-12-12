package itch.tspw.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import itch.tspw.model.Autenticacion;
import itch.tspw.model.TipoUsuario;
import itch.tspw.model.Usuario;
import itch.tspw.repository.AutenticacionRepository;
import itch.tspw.repository.TipoUsuarioRepository;
import itch.tspw.repository.UsuarioRepository;

@Controller
public class AuthController {

    @Autowired private UsuarioRepository usuarioRepo;
    @Autowired private AutenticacionRepository authRepo;
    @Autowired private TipoUsuarioRepository tipoRepo;
    @Autowired private PasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String mostrarLogin() {
        return "auth/login";
    }

    @GetMapping("/registro")
    public String mostrarRegistro() {
        return "auth/registro";
    }

    // Registro público: ESTUDIANTE si ingresa No. de Control de 8 dígitos; INVITADO en caso contrario
    @PostMapping("/guardar-registro")
    public String registrarUsuario(
            @RequestParam(value = "numeroControl", required = false) String numeroControl,
            @RequestParam("nombre") String nombre,
            @RequestParam("apellidos") String apellidos,
            @RequestParam("email") String email,
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            RedirectAttributes attributes) {

        if (authRepo.findByUsernameIgnoreCase(username.trim()).isPresent()) {
            attributes.addFlashAttribute("error", "El nombre de usuario ya existe.");
            return "redirect:/registro";
        }
        if (usuarioRepo.findByEmailIgnoreCase(email.trim()).isPresent()) {
            attributes.addFlashAttribute("error", "El correo ya está registrado.");
            return "redirect:/registro";
        }

        String ncLimpio = (numeroControl != null) ? numeroControl.trim() : "";
        boolean esEstudiante = ncLimpio.matches("\\d{8}");
        String nombreRol = esEstudiante ? "ESTUDIANTE" : "INVITADO";

        TipoUsuario rolAsignado = tipoRepo.findByNombreIgnoreCase(nombreRol).orElseThrow();

        Usuario u = new Usuario();
        if (esEstudiante) {
            u.setNumeroControl(ncLimpio);
            u.setTipoUsuario("ESTUDIANTE");
        } else {
            u.setNumeroControl("INV-" + (System.currentTimeMillis() % 100000));
            u.setTipoUsuario("INVITADO");
        }
        u.setNombre(nombre.trim());
        u.setApellidos(apellidos.trim());
        u.setEmail(email.trim().toLowerCase());
        u.setEstado(1);
        u = usuarioRepo.save(u);

        Autenticacion auth = new Autenticacion();
        auth.setUsuario(u);
        auth.setTipoUsuario(rolAsignado);
        auth.setUsername(username.trim().toLowerCase());
        auth.setPasswordHash(passwordEncoder.encode(password));
        authRepo.save(auth);

        attributes.addFlashAttribute("msg", "Cuenta de " + nombreRol + " creada correctamente. Ya puedes iniciar sesión.");
        return "redirect:/login";
    }

    @GetMapping("/acceso-denegado")
    public String accesoDenegado() {
        return "auth/accesoDenegado";
    }
}