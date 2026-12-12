package itch.tspw.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import itch.tspw.model.Asistencia;
import itch.tspw.model.Autenticacion;
import itch.tspw.model.Evento;
import itch.tspw.model.Inscripcion;
import itch.tspw.model.Usuario;
import itch.tspw.repository.AutenticacionRepository;
import itch.tspw.repository.UsuarioRepository;
import itch.tspw.service.IAsistenciaConstanciaService;
import itch.tspw.service.IEventoService;
import itch.tspw.service.IInscripcionService;

@Controller
@RequestMapping("/asistencia")
public class AsistenciaController {

    @Autowired
    private IAsistenciaConstanciaService asistenciaService;

    @Autowired
    private IInscripcionService inscripcionService;

    @Autowired
    private IEventoService eventoService;

    @Autowired
    private UsuarioRepository usuarioRepo;

    @Autowired
    private AutenticacionRepository authRepo;

    @GetMapping("/listaasistencia")
    public String mostrarPanelAsistencia(
            @RequestParam(value = "idEventoFiltro", required = false) Integer idEventoFiltro,
            @RequestParam(value = "idEventoConsulta", required = false) Integer idEventoConsulta,
            @RequestParam(value = "tipoUsuarioConsulta", required = false) String tipoUsuarioConsulta,
            @RequestParam(value = "estudianteConsulta", required = false) String estudianteConsulta,
            @RequestParam(value = "fechaInicio", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(value = "fechaFin", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            Authentication auth,
            Model model) {

        List<Evento> eventosDisponibles = eventoService.buscarTodosEventos().stream()
                .filter(ev -> !"CANCELADO".equalsIgnoreCase(ev.getEstado())
                           && !"FINALIZADO".equalsIgnoreCase(ev.getEstado()))
                .collect(Collectors.toList());

        // Incluye ESTUDIANTE, INVITADO y DOCENTE para que el organizador pueda inscribirlos
        List<Usuario> estudiantes = usuarioRepo.findByEstado(1).stream()
                .filter(u -> "ESTUDIANTE".equalsIgnoreCase(u.getTipoUsuario())
                          || "INVITADO".equalsIgnoreCase(u.getTipoUsuario())
                          || "DOCENTE".equalsIgnoreCase(u.getTipoUsuario()))
                .collect(Collectors.toList());

        // Asistencia manual: solo muestra inscritos del evento seleccionado
        List<Inscripcion> inscripcionesConfirmadas = (idEventoFiltro != null)
                ? inscripcionService.buscarTodasInscripciones().stream()
                        .filter(ins -> "INSCRITO".equalsIgnoreCase(ins.getEstado())
                                    && !"CANCELADO".equalsIgnoreCase(ins.getEvento().getEstado())
                                    && ins.getEvento().getId().equals(idEventoFiltro))
                        .collect(Collectors.toList())
                : List.of();

        // Filtro de asistencias según el rol autenticado
        List<Asistencia> listaAsistencias = asistenciaService.buscarTodasAsistencias();

        if (auth != null) {
            boolean puedeVerTodos = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_DOCENTE")
                                || a.getAuthority().equals("ROLE_ORGANIZADOR")
                                || a.getAuthority().equals("ROLE_ADMINISTRADOR"));

            if (puedeVerTodos) {
                String textoEst = (estudianteConsulta != null) ? estudianteConsulta.trim().toLowerCase() : "";
                String tipoFiltro = (tipoUsuarioConsulta != null) ? tipoUsuarioConsulta.trim() : "";

                listaAsistencias = listaAsistencias.stream()
                        // 1. Filtro por evento
                        .filter(as -> idEventoConsulta == null
                                || (as.getInscripcion() != null
                                    && as.getInscripcion().getEvento() != null
                                    && idEventoConsulta.equals(as.getInscripcion().getEvento().getId())))
                        // 2. Filtro por tipo de participante: ESTUDIANTE, INVITADO o DOCENTE
                        .filter(as -> {
                            if (tipoFiltro.isEmpty()) return true;
                            if (as.getInscripcion() == null || as.getInscripcion().getEstudiante() == null) return false;
                            return tipoFiltro.equalsIgnoreCase(as.getInscripcion().getEstudiante().getTipoUsuario());
                        })
                        // 3. Filtro por participante: nombre, apellidos, número de control o rol
                        .filter(as -> {
                            if (textoEst.isEmpty()) return true;
                            if (as.getInscripcion() == null || as.getInscripcion().getEstudiante() == null) return false;
                            Usuario est = as.getInscripcion().getEstudiante();
                            String nc = (est.getNumeroControl() != null) ? est.getNumeroControl() : "";
                            String nom = (est.getNombre() != null) ? est.getNombre() : "";
                            String ape = (est.getApellidos() != null) ? est.getApellidos() : "";
                            String tipo = (est.getTipoUsuario() != null) ? est.getTipoUsuario() : "";
                            return (nc + " " + nom + " " + ape + " " + tipo).toLowerCase().contains(textoEst);
                        })
                        // 4. Filtro por día o periodo
                        .filter(as -> {
                            if (fechaInicio == null && fechaFin == null) return true;
                            if (as.getFechaAsistencia() == null) return false;
                            LocalDate fechaReg = as.getFechaAsistencia();
                            if (fechaInicio != null && fechaReg.isBefore(fechaInicio)) return false;
                            if (fechaFin != null && fechaReg.isAfter(fechaFin)) return false;
                            return true;
                        })
                        .collect(Collectors.toList());
            } else {
                Autenticacion cuenta = authRepo.findByUsernameIgnoreCase(auth.getName()).orElse(null);
                if (cuenta != null && cuenta.getUsuario() != null) {
                    Integer idUsuarioActual = cuenta.getUsuario().getId();
                    listaAsistencias = listaAsistencias.stream()
                            .filter(as -> as.getInscripcion() != null
                                       && as.getInscripcion().getEstudiante() != null
                                       && idUsuarioActual.equals(as.getInscripcion().getEstudiante().getId()))
                            .collect(Collectors.toList());
                } else {
                    listaAsistencias = List.of();
                }
            }
        }

        model.addAttribute("eventosDisponibles", eventosDisponibles);
        model.addAttribute("estudiantes", estudiantes);
        model.addAttribute("idEventoFiltro", idEventoFiltro);
        model.addAttribute("asistencias", listaAsistencias);
        model.addAttribute("inscripciones", inscripcionesConfirmadas);

        // Conservar valores de los filtros de consulta
        model.addAttribute("idEventoConsulta", idEventoConsulta);
        model.addAttribute("tipoUsuarioConsulta", tipoUsuarioConsulta);
        model.addAttribute("estudianteConsulta", estudianteConsulta);
        model.addAttribute("fechaInicio", fechaInicio);
        model.addAttribute("fechaFin", fechaFin);

        return "asistencia/tablaAsistencias";
    }

    // Asignar evento al participante y redirigir a su Pase QR generado
    @PostMapping("/asignar-evento")
    public String asignarEventoDesdeAsistencia(
            @RequestParam("idUsuario") Integer idUsuario,
            @RequestParam("idEvento") Integer idEvento,
            RedirectAttributes attributes) {

        Usuario est = usuarioRepo.findById(idUsuario).orElse(null);
        if (est == null) {
            attributes.addFlashAttribute("error", "Debe seleccionar un participante válido.");
            return "redirect:/asistencia/listaasistencia";
        }

        try {
            Inscripcion ins = inscripcionService.registrarInscripcionAlumno(
                    idEvento, est.getNumeroControl(), est.getNombre(), est.getApellidos(), est.getEmail());

            attributes.addFlashAttribute("msg", "Evento '" + ins.getEvento().getTitulo()
                    + "' asignado a " + est.getNumeroControl() + " — " + ins.getEstado() + " con su Código QR.");
            return "redirect:/inscripcion/qr/" + ins.getId();
        } catch (IllegalStateException ex) {
            attributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/asistencia/listaasistencia?idEventoFiltro=" + idEvento;
        }
    }

    // Validación por token QR desde el escáner de cámara
    @PostMapping("/validar-qr")
    public String validarQr(@RequestParam("tokenCodigo") String tokenCodigo, RedirectAttributes attributes) {
        try {
            String tokenLimpio = extraerTokenSiEsUrl(tokenCodigo);
            Asistencia asis = asistenciaService.registrarAsistenciaPorTokenQr(tokenLimpio);
            if (asis == null) {
                attributes.addFlashAttribute("error", "Código QR no encontrado o inactivo: " + tokenLimpio);
            } else {
                attributes.addFlashAttribute("msg", "Acceso validado por QR para: "
                        + asis.getInscripcion().getEstudiante().getNombre() + " "
                        + asis.getInscripcion().getEstudiante().getApellidos()
                        + " en el evento '" + asis.getInscripcion().getEvento().getTitulo() + "'.");
            }
        } catch (IllegalStateException ex) {
            attributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/asistencia/listaasistencia";
    }

    // Endpoint de validación QR
    @GetMapping("/escanear/{token}")
    public String escanearQrDesdeCelular(@PathVariable("token") String token, Model model) {
        try {
            String tokenLimpio = extraerTokenSiEsUrl(token);
            Asistencia asis = asistenciaService.registrarAsistenciaPorTokenQr(tokenLimpio);
            if (asis == null) {
                model.addAttribute("exito", false);
                model.addAttribute("mensaje", "Código QR no encontrado o dado de baja: " + tokenLimpio);
            } else {
                model.addAttribute("exito", true);
                model.addAttribute("asistencia", asis);
                model.addAttribute("mensaje", "¡Ingreso validado correctamente! Asistencia registrada.");
            }
        } catch (IllegalStateException ex) {
            model.addAttribute("exito", false);
            model.addAttribute("mensaje", ex.getMessage());
        }
        return "asistencia/resultadoEscaneoMovil";
    }

    private String extraerTokenSiEsUrl(String entrada) {
        if (entrada == null) return "";
        String limpia = entrada.trim();
        if (limpia.contains("/asistencia/escanear/")) {
            return limpia.substring(limpia.lastIndexOf("/asistencia/escanear/") + "/asistencia/escanear/".length());
        }
        return limpia;
    }

    @PostMapping("/manual")
    public String registrarManual(@RequestParam("idInscripcion") Integer idInscripcion, RedirectAttributes attributes) {
        try {
            Asistencia asis = asistenciaService.registrarAsistenciaManual(idInscripcion);
            if (asis != null) {
                attributes.addFlashAttribute("msg", "Asistencia manual registrada correctamente para: "
                        + asis.getInscripcion().getEstudiante().getNombre() + " "
                        + asis.getInscripcion().getEstudiante().getApellidos());
            }
        } catch (IllegalStateException ex) {
            attributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/asistencia/listaasistencia";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarAsistencia(@PathVariable("id") Integer id, RedirectAttributes attributes) {
        asistenciaService.eliminarAsistencia(id);
        attributes.addFlashAttribute("msg", "Registro de asistencia dado de baja y código QR reactivado.");
        return "redirect:/asistencia/listaasistencia";
    }
}