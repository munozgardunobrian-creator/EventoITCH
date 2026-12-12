package itch.tspw.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import itch.tspw.model.Autenticacion;
import itch.tspw.model.TipoUsuario;
import itch.tspw.model.Usuario;
import itch.tspw.repository.AutenticacionRepository;
import itch.tspw.repository.TipoUsuarioRepository;
import itch.tspw.repository.UsuarioRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired private TipoUsuarioRepository tipoRepo;
    @Autowired private UsuarioRepository usuarioRepo;
    @Autowired private AutenticacionRepository authRepo;
    @Autowired private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        TipoUsuario rolAdmin = crearRolSiNoExiste("ADMINISTRADOR", "Control total de roles, usuarios y excepciones");
        TipoUsuario rolOrg = crearRolSiNoExiste("ORGANIZADOR", "CRUD de eventos, agenda, inscripciones, QR y clima");
        crearRolSiNoExiste("DOCENTE", "Consulta eventos, su asistencia y asistencia de alumnos");
        crearRolSiNoExiste("ESTUDIANTE", "Consulta eventos, se inscribe, ve su asistencia y constancias");
        crearRolSiNoExiste("INVITADO", "Consulta eventos, su asistencia y constancias");

        crearUsuarioInicial("admin", "admin123", "ADMIN-001", "Administrador", "General ITCH", "admin@chilpancingo.tecnm.mx", rolAdmin);
        crearUsuarioInicial("organizador", "org123", "ORG-001", "Coordinación", "Eventos ITCH", "eventos@chilpancingo.tecnm.mx", rolOrg);
    }

    private TipoUsuario crearRolSiNoExiste(String nombre, String desc) {
        return tipoRepo.findByNombreIgnoreCase(nombre)
                .orElseGet(() -> tipoRepo.save(new TipoUsuario(nombre, desc)));
    }

    private void crearUsuarioInicial(String username, String rawPass, String numControl,
                                     String nombre, String apellidos, String email, TipoUsuario rol) {
        if (authRepo.findByUsernameIgnoreCase(username).isEmpty()) {
            Usuario u = usuarioRepo.findByNumeroControlIgnoreCase(numControl).orElseGet(() -> {
                Usuario nuevo = new Usuario();
                nuevo.setNumeroControl(numControl);
                nuevo.setNombre(nombre);
                nuevo.setApellidos(apellidos);
                nuevo.setEmail(email);
                nuevo.setTipoUsuario(rol.getNombre());
                nuevo.setEstado(1);
                return usuarioRepo.save(nuevo);
            });

            if (authRepo.findByUsuarioId(u.getId()).isEmpty()) {
                Autenticacion auth = new Autenticacion();
                auth.setUsuario(u);
                auth.setTipoUsuario(rol);
                auth.setUsername(username);
                auth.setPasswordHash(passwordEncoder.encode(rawPass));
                authRepo.save(auth);
            }
        }
    }
}