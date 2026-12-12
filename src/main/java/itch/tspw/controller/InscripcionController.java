package itch.tspw.controller;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.Enumeration;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import itch.tspw.model.Agenda;
import itch.tspw.model.Autenticacion;
import itch.tspw.model.CodigoQR;
import itch.tspw.model.Evento;
import itch.tspw.model.Inscripcion;
import itch.tspw.model.Notificacion;
import itch.tspw.model.Usuario;
import itch.tspw.repository.AgendaRepository;
import itch.tspw.repository.AutenticacionRepository;
import itch.tspw.repository.InscripcionRepository;
import itch.tspw.repository.NotificacionRepository;
import itch.tspw.repository.UsuarioRepository;
import itch.tspw.service.IEventoService;
import itch.tspw.service.IInscripcionService;

@Controller
@RequestMapping("/inscripcion")
public class InscripcionController {

    @Autowired
    private IInscripcionService inscripcionService;

    @Autowired
    private IEventoService eventoService;

    @Autowired
    private InscripcionRepository inscripcionRepo;

    @Autowired
    private AgendaRepository agendaRepo;

    @Autowired
    private UsuarioRepository usuarioRepo;

    @Autowired
    private AutenticacionRepository authRepo;

    @Autowired
    private NotificacionRepository notificacionRepo;

    @Value("${server.port:8080}")
    private String puertoServidor;

    private boolean esStaff(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ORGANIZADOR")
                            || a.getAuthority().equals("ROLE_ADMINISTRADOR"));
    }

    private boolean esInvitado(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_INVITADO"));
    }

    private Usuario obtenerUsuarioActual(Authentication auth) {
        if (auth == null) return null;
        Autenticacion cuenta = authRepo.findByUsernameIgnoreCase(auth.getName()).orElse(null);
        return (cuenta != null) ? cuenta.getUsuario() : null;
    }

    @GetMapping("/listainscripcion")
    public String listarInscripciones(Authentication auth, Model model) {
        List<Inscripcion> todas = inscripcionService.buscarTodasInscripciones();
        boolean staff = esStaff(auth);

        // 1. Filtrar inscripciones: solo Organizador y Administrador ven las de otros usuarios
        List<Inscripcion> inscripcionesVisibles;
        if (staff) {
            inscripcionesVisibles = todas;
        } else {
            Usuario actual = obtenerUsuarioActual(auth);
            if (actual != null) {
                Integer idActual = actual.getId();
                inscripcionesVisibles = todas.stream()
                        .filter(i -> i.getEstudiante() != null && idActual.equals(i.getEstudiante().getId()))
                        .collect(Collectors.toList());
            } else {
                inscripcionesVisibles = List.of();
            }
        }
        model.addAttribute("inscripciones", inscripcionesVisibles);

        // 2. Estudiantes sin evento y desglose completo con nombres: solo para Organizador y Administrador
        if (staff) {
            Set<Integer> idsConEvento = todas.stream()
                    .filter(i -> i.getEstudiante() != null)
                    .map(i -> i.getEstudiante().getId())
                    .collect(Collectors.toSet());

            List<Usuario> estudiantesSinEvento = usuarioRepo.findByEstado(1).stream()
                    .filter(u -> "ESTUDIANTE".equalsIgnoreCase(u.getTipoUsuario()))
                    .filter(u -> !idsConEvento.contains(u.getId()))
                    .collect(Collectors.toList());

            model.addAttribute("estudiantesSinEvento", estudiantesSinEvento);

            List<Evento> eventosActivos = eventoService.buscarTodosEventos();
            List<ResumenEventoInscritos> desgloseEventos = new ArrayList<>();

            for (Evento ev : eventosActivos) {
                long confirmados = inscripcionRepo.countByEventoIdAndEstadoAndEstatus(ev.getId(), "INSCRITO", 1);
                long enEspera = inscripcionRepo.countByEventoIdAndEstadoAndEstatus(ev.getId(), "EN_LISTA_ESPERA", 1);
                int disponibles = (ev.getCupoMaximo() != null) ? Math.max(0, ev.getCupoMaximo() - (int) confirmados) : 0;

                List<Agenda> agendas = agendaRepo.findByEventoIdAndEstatus(ev.getId(), 1);
                agendas.sort(Comparator.comparing(Agenda::getFecha));
                String rangoFechas = "Sin fecha";
                if (!agendas.isEmpty()) {
                    LocalDate ini = agendas.get(0).getFecha();
                    LocalDate fin = agendas.get(agendas.size() - 1).getFecha();
                    rangoFechas = ini.equals(fin) ? ini.toString() : (ini + " al " + fin);
                }

                List<String> nombresInscritos = todas.stream()
                        .filter(i -> i.getEvento() != null && i.getEvento().getId().equals(ev.getId()))
                        .map(i -> i.getEstudiante().getNumeroControl() + " - " + i.getEstudiante().getNombre()
                                + " " + i.getEstudiante().getApellidos() + " - " + i.getEstado())
                        .collect(Collectors.toList());

                desgloseEventos.add(new ResumenEventoInscritos(ev, rangoFechas, confirmados, enEspera, disponibles, nombresInscritos));
            }

            model.addAttribute("desgloseEventos", desgloseEventos);
        } else {
            model.addAttribute("estudiantesSinEvento", List.of());
            model.addAttribute("desgloseEventos", List.of());
        }

        return "inscripcion/tablaInscripciones";
    }

    @GetMapping("/nuevainscripcion")
    public String mostrarFormulario(
            @RequestParam(value = "idEvento", required = false) Integer idEvento,
            Authentication auth,
            RedirectAttributes attributes,
            Model model) {

        if (esInvitado(auth)) {
            attributes.addFlashAttribute("error", "Los invitados deben solicitar inscripción desde el catálogo de eventos.");
            return "redirect:/evento/listaevento";
        }

        Evento eventoSeleccionado = null;
        if (idEvento != null) {
            eventoSeleccionado = eventoService.buscarEventoPorId(idEvento);
            model.addAttribute("eventoFijo", eventoSeleccionado);
        }

        List<Evento> eventosDisponibles = eventoService.buscarTodosEventos().stream()
                .filter(ev -> !"CANCELADO".equalsIgnoreCase(ev.getEstado())
                           && !"FINALIZADO".equalsIgnoreCase(ev.getEstado()))
                .collect(Collectors.toList());
        model.addAttribute("eventosDisponibles", eventosDisponibles);

        // Filtrar únicamente a quienes enviaron solicitud de inscripción para el evento seleccionado
        if (esStaff(auth)) {
            List<Usuario> solicitantes = List.of();
            if (eventoSeleccionado != null) {
                String tituloEvento = eventoSeleccionado.getTitulo();

                // Excluir a quienes ya fueron inscritos a este evento
                Set<Integer> yaInscritos = inscripcionService.buscarTodasInscripciones().stream()
                        .filter(i -> i.getEvento() != null && idEvento.equals(i.getEvento().getId())
                                  && i.getEstudiante() != null)
                        .map(i -> i.getEstudiante().getId())
                        .collect(Collectors.toSet());

                solicitantes = notificacionRepo.findAll().stream()
                        .filter(n -> "SOLICITUD_INVITADO".equalsIgnoreCase(n.getTipo()))
                        .filter(n -> n.getUsuario() != null && !yaInscritos.contains(n.getUsuario().getId()))
                        .filter(n -> n.getMensaje() != null && n.getMensaje().contains(tituloEvento))
                        .map(Notificacion::getUsuario)
                        .collect(Collectors.collectingAndThen(
                                Collectors.toMap(Usuario::getId, u -> u, (u1, u2) -> u1),
                                mapa -> new ArrayList<>(mapa.values())));
            }
            model.addAttribute("usuariosRegistrados", solicitantes);
            model.addAttribute("idEventoSeleccionado", idEvento);
        }

        return "inscripcion/formInscripcion";
    }

    @PostMapping("/inscripcion-rapida")
    public String inscripcionRapida(
            @RequestParam("idUsuario") Integer idUsuario,
            @RequestParam("idEvento") Integer idEvento,
            RedirectAttributes attributes) {

        Usuario u = usuarioRepo.findById(idUsuario).orElse(null);
        Evento ev = eventoService.buscarEventoPorId(idEvento);
        if (u == null || ev == null) {
            attributes.addFlashAttribute("error", "Debe seleccionar un evento y un solicitante válidos.");
            return "redirect:/inscripcion/nuevainscripcion";
        }

        try {
            Inscripcion ins = inscripcionService.registrarInscripcionAlumno(
                    idEvento, u.getNumeroControl(), u.getNombre(), u.getApellidos(), u.getEmail());

            // Marcar como leída la solicitud de ese usuario para este evento
            notificacionRepo.findAll().stream()
                    .filter(n -> "SOLICITUD_INVITADO".equalsIgnoreCase(n.getTipo()))
                    .filter(n -> n.getUsuario() != null && idUsuario.equals(n.getUsuario().getId()))
                    .filter(n -> n.getMensaje() != null && n.getMensaje().contains(ev.getTitulo()))
                    .forEach(n -> {
                        n.setLeido(true);
                        notificacionRepo.save(n);
                    });

            if ("EN_LISTA_ESPERA".equals(ins.getEstado())) {
                attributes.addFlashAttribute("msg", "Cupo lleno: " + u.getNombre() + " " + u.getApellidos()
                        + " quedó en LISTA DE ESPERA con su código QR.");
            } else {
                attributes.addFlashAttribute("msg", "Inscripción rápida confirmada para "
                        + u.getNombre() + " " + u.getApellidos() + " y Código QR generado.");
            }
            return "redirect:/inscripcion/qr/" + ins.getId();
        } catch (IllegalStateException ex) {
            attributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/inscripcion/nuevainscripcion?idEvento=" + idEvento;
        }
    }

    @PostMapping("/solicitar/{idEvento}")
    public String solicitarInscripcionInvitado(
            @PathVariable("idEvento") Integer idEvento,
            Authentication auth,
            RedirectAttributes attributes) {

        Evento evento = eventoService.buscarEventoPorId(idEvento);
        if (evento == null) {
            attributes.addFlashAttribute("error", "El evento seleccionado no existe.");
            return "redirect:/evento/listaevento";
        }

        Usuario invitado = obtenerUsuarioActual(auth);
        if (invitado == null) {
            attributes.addFlashAttribute("error", "No se pudo identificar tu cuenta de invitado.");
            return "redirect:/evento/listaevento";
        }

        Notificacion notif = new Notificacion();
        notif.setUsuario(invitado);
        notif.setTitulo("Solicitud de inscripción de Invitado");
        notif.setMensaje("El invitado " + invitado.getNombre() + " " + invitado.getApellidos()
                + " con correo " + invitado.getEmail()
                + " solicita inscripción al evento: " + evento.getTitulo() + ".");
        notif.setTipo("SOLICITUD_INVITADO");
        notif.setFechaEnvio(new Date());
        notif.setLeido(false);
        notificacionRepo.save(notif);

        attributes.addFlashAttribute("msg", "Tu solicitud de inscripción para " + evento.getTitulo()
                + " fue enviada al organizador. Recibirás confirmación en tus notificaciones.");
        return "redirect:/evento/listaevento";
    }

    @PostMapping("/guardar")
    public String guardarInscripcion(
            @RequestParam(value = "idEvento", required = false) Integer idEvento,
            @RequestParam(value = "numeroControl", required = false) String numeroControl,
            @RequestParam(value = "nombre", required = false) String nombre,
            @RequestParam(value = "apellidos", required = false) String apellidos,
            @RequestParam(value = "email", required = false) String email,
            Authentication auth,
            RedirectAttributes attributes) {

        if (esInvitado(auth)) {
            attributes.addFlashAttribute("error", "Los invitados no pueden autoinscribirse; solicita apoyo a un Organizador.");
            return "redirect:/inscripcion/listainscripcion";
        }

        try {
            boolean staff = esStaff(auth);

            if (staff) {
                if (idEvento == null) {
                    Usuario est = inscripcionService.registrarEstudianteSinEvento(numeroControl, nombre, apellidos, email);
                    attributes.addFlashAttribute("msg", "Estudiante " + est.getNumeroControl() + " - " + est.getNombre()
                            + " " + est.getApellidos() + " registrado correctamente. Puedes asignarle eventos en Asistencia.");
                    return "redirect:/inscripcion/listainscripcion";
                }

                Inscripcion ins = inscripcionService.registrarInscripcionAlumno(idEvento, numeroControl, nombre, apellidos, email);
                if ("EN_LISTA_ESPERA".equals(ins.getEstado())) {
                    attributes.addFlashAttribute("msg", "Cupo lleno: El alumno fue registrado en LISTA DE ESPERA con su código QR.");
                } else {
                    attributes.addFlashAttribute("msg", "Inscripción confirmada y Código QR generado exitosamente.");
                }
                return "redirect:/inscripcion/qr/" + ins.getId();
            } else {
                if (idEvento == null) {
                    attributes.addFlashAttribute("error", "Debes seleccionar un evento para inscribirte.");
                    return "redirect:/inscripcion/nuevainscripcion";
                }

                Usuario actual = obtenerUsuarioActual(auth);
                if (actual == null) {
                    attributes.addFlashAttribute("error", "No se pudo identificar tu cuenta de usuario.");
                    return "redirect:/inscripcion/listainscripcion";
                }

                Inscripcion ins = inscripcionService.registrarInscripcionAlumno(
                        idEvento,
                        actual.getNumeroControl(),
                        actual.getNombre(),
                        actual.getApellidos(),
                        actual.getEmail());

                if ("EN_LISTA_ESPERA".equals(ins.getEstado())) {
                    attributes.addFlashAttribute("msg", "Cupo lleno: Quedaste registrado en LISTA DE ESPERA con tu código QR.");
                } else {
                    attributes.addFlashAttribute("msg", "Inscripción confirmada y Código QR generado exitosamente.");
                }
                return "redirect:/inscripcion/qr/" + ins.getId();
            }

        } catch (IllegalStateException ex) {
            attributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/inscripcion/nuevainscripcion" + (idEvento != null ? "?idEvento=" + idEvento : "");
        }
    }

    @GetMapping("/qr/{id}")
    public String verPaseQr(@PathVariable("id") Integer idInscripcion, Authentication auth, Model model) {
        Inscripcion ins = inscripcionService.buscarPorId(idInscripcion);
        if (ins == null) {
            return "redirect:/inscripcion/listainscripcion";
        }

        if (!esStaff(auth)) {
            Usuario actual = obtenerUsuarioActual(auth);
            if (actual == null || ins.getEstudiante() == null
                    || !actual.getId().equals(ins.getEstudiante().getId())) {
                return "redirect:/acceso-denegado";
            }
        }

        CodigoQR qr = inscripcionService.buscarQrPorInscripcion(idInscripcion);
        String ipLocal = obtenerIpRedLocal();
        String urlBaseServidor = "http://" + ipLocal + ":" + puertoServidor;

        model.addAttribute("inscripcion", ins);
        model.addAttribute("codigoQr", qr);
        model.addAttribute("urlBaseServidor", urlBaseServidor);
        return "inscripcion/verCodigoQR";
    }

    private String obtenerIpRedLocal() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            String ipRespaldo = null;

            while (interfaces.hasMoreElements()) {
                NetworkInterface iface = interfaces.nextElement();
                if (!iface.isUp() || iface.isLoopback() || iface.isVirtual()) {
                    continue;
                }
                String nombreIface = iface.getName().toLowerCase();
                if (nombreIface.startsWith("docker") || nombreIface.startsWith("vbox") || nombreIface.startsWith("br-")) {
                    continue;
                }

                Enumeration<InetAddress> direcciones = iface.getInetAddresses();
                while (direcciones.hasMoreElements()) {
                    InetAddress addr = direcciones.nextElement();
                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
                        if (addr.isSiteLocalAddress()) {
                            return addr.getHostAddress();
                        }
                        if (ipRespaldo == null) {
                            ipRespaldo = addr.getHostAddress();
                        }
                    }
                }
            }
            if (ipRespaldo != null) {
                return ipRespaldo;
            }
            return InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            return "localhost";
        }
    }

    @GetMapping("/eliminar/{id}")
    public String cancelarInscripcion(@PathVariable("id") Integer id, Authentication auth, RedirectAttributes attributes) {
        Inscripcion ins = inscripcionService.buscarPorId(id);
        if (ins == null) {
            return "redirect:/inscripcion/listainscripcion";
        }

        if (!esStaff(auth)) {
            Usuario actual = obtenerUsuarioActual(auth);
            if (actual == null || ins.getEstudiante() == null
                    || !actual.getId().equals(ins.getEstudiante().getId())) {
                return "redirect:/acceso-denegado";
            }
        }

        inscripcionService.cancelarInscripcion(id);
        attributes.addFlashAttribute("msg", "Inscripción y Código QR dados de baja correctamente.");
        return "redirect:/inscripcion/listainscripcion";
    }

    public static class ResumenEventoInscritos {
        private Evento evento;
        private String rangoFechas;
        private long confirmados;
        private long enEspera;
        private int disponibles;
        private List<String> alumnos;

        public ResumenEventoInscritos(Evento evento, String rangoFechas, long confirmados, long enEspera, int disponibles, List<String> alumnos) {
            this.evento = evento;
            this.rangoFechas = rangoFechas;
            this.confirmados = confirmados;
            this.enEspera = enEspera;
            this.disponibles = disponibles;
            this.alumnos = alumnos;
        }

        public Evento getEvento() { return evento; }
        public String getRangoFechas() { return rangoFechas; }
        public long getConfirmados() { return confirmados; }
        public long getEnEspera() { return enEspera; }
        public int getDisponibles() { return disponibles; }
        public List<String> getAlumnos() { return alumnos; }
    }
}