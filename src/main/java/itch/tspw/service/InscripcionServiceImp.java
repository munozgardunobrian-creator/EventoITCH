package itch.tspw.service;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import itch.tspw.model.Agenda;
import itch.tspw.model.CodigoQR;
import itch.tspw.model.Evento;
import itch.tspw.model.Inscripcion;
import itch.tspw.model.Usuario;
import itch.tspw.repository.AgendaRepository;
import itch.tspw.repository.CodigoQRRepository;
import itch.tspw.repository.EventoRepository;
import itch.tspw.repository.InscripcionRepository;
import itch.tspw.repository.UsuarioRepository;

@Service
public class InscripcionServiceImp implements IInscripcionService {

    @Autowired
    private InscripcionRepository inscripcionRepo;

    @Autowired
    private EventoRepository eventoRepo;

    @Autowired
    private UsuarioRepository usuarioRepo;

    @Autowired
    private CodigoQRRepository qrRepo;

    @Autowired
    private AgendaRepository agendaRepo;

    @Override
    public List<Inscripcion> buscarTodasInscripciones() {
        return inscripcionRepo.findByEstatus(1);
    }

    @Override
    public Inscripcion buscarPorId(Integer id) {
        return inscripcionRepo.findById(id).orElse(null);
    }

    @Override
    public Usuario registrarEstudianteSinEvento(String numeroControl, String nombre, String apellidos, String email) {
        String numControlLimpio = numeroControl.trim().toUpperCase();
        String emailLimpio = email.trim().toLowerCase();

        Usuario porControl = usuarioRepo.findByNumeroControlIgnoreCase(numControlLimpio).orElse(null);
        Usuario porEmail = usuarioRepo.findByEmailIgnoreCase(emailLimpio).orElse(null);

        if (porEmail != null && (porControl == null || !porEmail.getId().equals(porControl.getId()))) {
            throw new IllegalStateException("El correo '" + emailLimpio
                    + "' ya está registrado con otro Número de Control (" + porEmail.getNumeroControl() + ").");
        }

        Usuario estudiante = (porControl != null) ? porControl : new Usuario();
        estudiante.setNumeroControl(numControlLimpio);
        estudiante.setNombre(nombre.trim());
        estudiante.setApellidos(apellidos.trim());
        estudiante.setEmail(emailLimpio);
        estudiante.setTipoUsuario("ESTUDIANTE");
        estudiante.setEstado(1);
        return usuarioRepo.save(estudiante);
    }

    @Override
    public Inscripcion registrarInscripcionAlumno(Integer idEvento, String numeroControl, String nombre, String apellidos, String email) {
        Evento evento = eventoRepo.findById(idEvento).orElse(null);
        if (evento == null || evento.getEstatus() == 0) {
            throw new IllegalStateException("El evento solicitado no existe o fue dado de baja.");
        }

        if ("CANCELADO".equalsIgnoreCase(evento.getEstado()) || "FINALIZADO".equalsIgnoreCase(evento.getEstado())) {
            throw new IllegalStateException("No es posible inscribirse: el evento '" + evento.getTitulo()
                    + "' se encuentra " + evento.getEstado() + ".");
        }

        Usuario estudiante = registrarEstudianteSinEvento(numeroControl, nombre, apellidos, email);
        String numControlLimpio = estudiante.getNumeroControl();

        // 1. Verificar si ya esta inscrito en ESTE mismo evento
        Optional<Inscripcion> existente = inscripcionRepo.findByEventoIdAndEstudianteNumeroControlIgnoreCase(idEvento, numControlLimpio);
        if (existente.isPresent() && existente.get().getEstatus() == 1) {
            throw new IllegalStateException("El alumno con No. Control " + numControlLimpio
                    + " ya se encuentra registrado en el evento '" + evento.getTitulo() + "'.");
        }

        // 2. VALIDACION NUEVA: El alumno puede seleccionar varios eventos SIEMPRE Y CUANDO NO COINCIDAN EN FECHA
        Set<LocalDate> fechasEventoNuevo = agendaRepo.findByEventoIdAndEstatus(idEvento, 1).stream()
                .map(Agenda::getFecha)
                .filter(f -> f != null)
                .collect(Collectors.toSet());

        if (!fechasEventoNuevo.isEmpty()) {
            List<Inscripcion> inscripcionesActivasAlumno = inscripcionRepo.findByEstatus(1).stream()
                    .filter(ins -> ins.getEstudiante() != null
                            && numControlLimpio.equalsIgnoreCase(ins.getEstudiante().getNumeroControl())
                            && !"CANCELADO".equalsIgnoreCase(ins.getEstado())
                            && !ins.getEvento().getId().equals(idEvento))
                    .collect(Collectors.toList());

            for (Inscripcion otraIns : inscripcionesActivasAlumno) {
                List<Agenda> agendasOtroEvento = agendaRepo.findByEventoIdAndEstatus(otraIns.getEvento().getId(), 1);
                for (Agenda agOtra : agendasOtroEvento) {
                    if (agOtra.getFecha() != null && fechasEventoNuevo.contains(agOtra.getFecha())) {
                        throw new IllegalStateException("Conflicto de fechas para el alumno " + numControlLimpio
                                + ": El evento '" + evento.getTitulo() + "' coincide en la fecha " + agOtra.getFecha()
                                + " con el evento '" + otraIns.getEvento().getTitulo() + "' en el que ya está inscrito.");
                    }
                }
            }
        }

        // 3. Control de cupo maximo y lista de espera
        long inscritosActuales = inscripcionRepo.countByEventoIdAndEstadoAndEstatus(idEvento, "INSCRITO", 1);
        String estadoAsignado = (evento.getCupoMaximo() != null && inscritosActuales >= evento.getCupoMaximo())
                ? "EN_LISTA_ESPERA" : "INSCRITO";

        Inscripcion inscripcionGuardada;
        if (existente.isPresent()) {
            Inscripcion ins = existente.get();
            ins.setEstado(estadoAsignado);
            ins.setEstatus(1);
            ins.setFechaInscripcion(new Date());
            inscripcionGuardada = inscripcionRepo.save(ins);
        } else {
            Inscripcion nueva = new Inscripcion();
            nueva.setEvento(evento);
            nueva.setEstudiante(estudiante);
            nueva.setFechaInscripcion(new Date());
            nueva.setEstado(estadoAsignado);
            nueva.setEstatus(1);
            inscripcionGuardada = inscripcionRepo.save(nueva);
        }

        // 4. Generar o reactivar el Codigo QR
        Optional<CodigoQR> qrExistente = qrRepo.findByInscripcionId(inscripcionGuardada.getId());
        if (qrExistente.isPresent()) {
            CodigoQR qr = qrExistente.get();
            qr.setEstado("ACTIVO");
            qr.setEstatus(1);
            qrRepo.save(qr);
        } else {
            CodigoQR nuevoQr = new CodigoQR();
            nuevoQr.setInscripcion(inscripcionGuardada);
            String tokenCorto = "ITCH-EV" + evento.getId() + "-" + estudiante.getNumeroControl() + "-"
                    + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
            nuevoQr.setTokenCodigo(tokenCorto);
            nuevoQr.setFechaGeneracion(new Date());
            nuevoQr.setEstado("ACTIVO");
            nuevoQr.setEstatus(1);
            qrRepo.save(nuevoQr);
        }

        return inscripcionGuardada;
    }

    @Override
    public CodigoQR buscarQrPorInscripcion(Integer idInscripcion) {
        return qrRepo.findByInscripcionId(idInscripcion).orElse(null);
    }

    @Override
    public void cancelarInscripcion(Integer idInscripcion) {
        Inscripcion ins = buscarPorId(idInscripcion);
        if (ins != null) {
            boolean liberabaCupo = "INSCRITO".equals(ins.getEstado());
            Integer idEvento = ins.getEvento().getId();

            ins.setEstatus(0);
            ins.setEstado("CANCELADO");
            inscripcionRepo.save(ins);

            qrRepo.findByInscripcionId(idInscripcion).ifPresent(qr -> {
                qr.setEstado("CANCELADO");
                qr.setEstatus(0);
                qrRepo.save(qr);
            });

            if (liberabaCupo) {
                List<Inscripcion> activosEvento = inscripcionRepo.findByEventoIdAndEstatus(idEvento, 1);
                for (Inscripcion enEspera : activosEvento) {
                    if ("EN_LISTA_ESPERA".equals(enEspera.getEstado())) {
                        enEspera.setEstado("INSCRITO");
                        inscripcionRepo.save(enEspera);
                        break;
                    }
                }
            }
        }
    }
}