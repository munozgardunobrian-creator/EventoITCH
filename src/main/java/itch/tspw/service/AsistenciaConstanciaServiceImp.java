package itch.tspw.service;

import java.time.LocalDate;
import java.time.Year;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import itch.tspw.model.Agenda;
import itch.tspw.model.Asistencia;
import itch.tspw.model.CodigoQR;
import itch.tspw.model.Constancia;
import itch.tspw.model.Inscripcion;
import itch.tspw.repository.AgendaRepository;
import itch.tspw.repository.AsistenciaRepository;
import itch.tspw.repository.CodigoQRRepository;
import itch.tspw.repository.ConstanciaRepository;
import itch.tspw.repository.InscripcionRepository;

@Service
public class AsistenciaConstanciaServiceImp implements IAsistenciaConstanciaService {

    @Autowired
    private AsistenciaRepository asistenciaRepo;

    @Autowired
    private CodigoQRRepository qrRepo;

    @Autowired
    private InscripcionRepository inscripcionRepo;

    @Autowired
    private ConstanciaRepository constanciaRepo;

    @Autowired
    private AgendaRepository agendaRepo;

    @Override
    public List<Asistencia> buscarTodasAsistencias() {
        return asistenciaRepo.findByEstatusOrderByFechaHoraIngresoDesc(1);
    }

    @Override
    public Asistencia registrarAsistenciaPorTokenQr(String tokenCodigo) {
        Optional<CodigoQR> qrOpt = qrRepo.findByTokenCodigoIgnoreCaseAndEstatus(tokenCodigo.trim(), 1);
        if (qrOpt.isEmpty()) {
            return null;
        }

        CodigoQR qr = qrOpt.get();
        if ("CANCELADO".equalsIgnoreCase(qr.getEstado())) {
            throw new IllegalStateException("Acceso denegado: El código QR se encuentra CANCELADO.");
        }

        Inscripcion ins = qr.getInscripcion();
        LocalDate diaEvento = validarDiaDelEventoYEstado(ins);

        Asistencia asisGuardada = guardarOReactivarAsistenciaPorDia(ins, "QR", diaEvento);
        actualizarEstadoQrSegunDiasDelEvento(qr, ins);

        return asisGuardada;
    }

    @Override
    public Asistencia registrarAsistenciaManual(Integer idInscripcion) {
        Inscripcion ins = inscripcionRepo.findById(idInscripcion).orElse(null);
        if (ins == null) return null;

        LocalDate diaEvento = validarDiaDelEventoYEstado(ins);
        Asistencia asisGuardada = guardarOReactivarAsistenciaPorDia(ins, "MANUAL", diaEvento);

        qrRepo.findByInscripcionId(idInscripcion).ifPresent(qr -> {
            actualizarEstadoQrSegunDiasDelEvento(qr, ins);
        });

        return asisGuardada;
    }

    private LocalDate validarDiaDelEventoYEstado(Inscripcion ins) {
        if (ins == null || ins.getEstatus() == 0 || "CANCELADO".equalsIgnoreCase(ins.getEstado())) {
            throw new IllegalStateException("La inscripción asociada al participante no está activa.");
        }
        if ("EN_LISTA_ESPERA".equalsIgnoreCase(ins.getEstado())) {
            throw new IllegalStateException("Acceso no autorizado: El alumno " + ins.getEstudiante().getNumeroControl()
                    + " se encuentra EN LISTA DE ESPERA.");
        }
        if (ins.getEvento() != null && ("CANCELADO".equalsIgnoreCase(ins.getEvento().getEstado())
                || "FINALIZADO".equalsIgnoreCase(ins.getEvento().getEstado())
                || ins.getEvento().getEstatus() == 0)) {
            throw new IllegalStateException("No se puede registrar asistencia: el evento ya finalizó o fue cancelado.");
        }

        LocalDate hoy = LocalDate.now();
        java.time.LocalTime ahora = java.time.LocalTime.now();

        // Buscar si el evento tiene sesión programada EXACTAMENTE el día de HOY
        List<Agenda> agendasHoy = agendaRepo.findByEventoIdAndEstatus(ins.getEvento().getId(), 1).stream()
                .filter(a -> hoy.equals(a.getFecha()))
                .collect(Collectors.toList());

        if (agendasHoy.isEmpty()) {
            throw new IllegalStateException("Fuera de fecha: La asistencia solo se toma el día actual (" + hoy
                    + ") y el evento '" + ins.getEvento().getTitulo() + "' no tiene sesión hoy.");
        }

        Agenda sesionHoy = agendasHoy.get(0);

        // 1. Bloquear si faltan más de 30 minutos para que inicie el evento
        if (sesionHoy.getHoraInicio() != null && ahora.isBefore(sesionHoy.getHoraInicio().minusMinutes(30))) {
            throw new IllegalStateException("Aún no inicia el registro: La asistencia se abre 30 minutos antes del evento (a partir de las "
                    + sesionHoy.getHoraInicio().minusMinutes(30) + ").");
        }

        // 2. Cerrar asistencia al finalizar la hora del evento
        if (sesionHoy.getHoraFin() != null && ahora.isAfter(sesionHoy.getHoraFin())) {
            throw new IllegalStateException("Asistencia cerrada: El evento finalizó a las " + sesionHoy.getHoraFin() + ".");
        }

        // 3. Evitar doble asistencia el mismo día
        Optional<Asistencia> existenteHoy = asistenciaRepo.findByInscripcionIdAndFechaAsistencia(ins.getId(), hoy);
        if (existenteHoy.isPresent() && existenteHoy.get().getEstatus() == 1) {
            throw new IllegalStateException("El alumno " + ins.getEstudiante().getNumeroControl()
                    + " ya registró su asistencia el día de hoy (" + hoy + ").");
        }

        return hoy;
    }

    private Asistencia guardarOReactivarAsistenciaPorDia(Inscripcion ins, String metodo, LocalDate diaEvento) {
        Optional<Asistencia> existente = asistenciaRepo.findByInscripcionIdAndFechaAsistencia(ins.getId(), diaEvento);
        if (existente.isPresent()) {
            Asistencia asis = existente.get();
            asis.setEstatus(1);
            asis.setPresente(true);
            asis.setMetodoRegistro(metodo);
            asis.setFechaAsistencia(diaEvento);
            asis.setFechaHoraIngreso(new Date());
            return asistenciaRepo.save(asis);
        }

        Optional<Asistencia> previaInscripcion = asistenciaRepo.findFirstByInscripcionId(ins.getId());
        if (previaInscripcion.isPresent() && previaInscripcion.get().getEstatus() == 0) {
            Asistencia asis = previaInscripcion.get();
            asis.setEstatus(1);
            asis.setPresente(true);
            asis.setMetodoRegistro(metodo);
            asis.setFechaAsistencia(diaEvento);
            asis.setFechaHoraIngreso(new Date());
            return asistenciaRepo.save(asis);
        }

        Asistencia nueva = new Asistencia();
        nueva.setInscripcion(ins);
        nueva.setFechaAsistencia(diaEvento);
        nueva.setFechaHoraIngreso(new Date());
        nueva.setMetodoRegistro(metodo);
        nueva.setPresente(true);
        nueva.setEstatus(1);
        return asistenciaRepo.save(nueva);
    }

    private void actualizarEstadoQrSegunDiasDelEvento(CodigoQR qr, Inscripcion ins) {
        List<Agenda> agendas = agendaRepo.findByEventoIdAndEstatus(ins.getEvento().getId(), 1);
        long totalDiasEvento = agendas.stream().map(Agenda::getFecha).distinct().count();
        if (totalDiasEvento == 0) totalDiasEvento = 1;

        long diasAsistidos = asistenciaRepo.countByInscripcionIdAndEstatus(ins.getId(), 1);

        if (diasAsistidos >= totalDiasEvento) {
            qr.setEstado("USADO");
        } else {
            qr.setEstado("ACTIVO");
        }
        qrRepo.save(qr);
    }

    @Override
    public void eliminarAsistencia(Integer idAsistencia) {
        Asistencia asis = asistenciaRepo.findById(idAsistencia).orElse(null);
        if (asis != null) {
            asis.setEstatus(0);
            asis.setPresente(false);
            asistenciaRepo.save(asis);

            if (asis.getInscripcion() != null) {
                qrRepo.findByInscripcionId(asis.getInscripcion().getId()).ifPresent(qr -> {
                    if (qr.getEstatus() == 1) {
                        qr.setEstado("ACTIVO");
                        qrRepo.save(qr);
                    }
                });
            }
        }
    }

    @Override
    public List<Constancia> buscarTodasConstancias() {
        return constanciaRepo.findByEstatusOrderByFechaEmisionDesc(1);
    }

    @Override
    public Constancia buscarConstanciaPorId(Integer idConstancia) {
        return constanciaRepo.findById(idConstancia).orElse(null);
    }

    @Override
    public Constancia emitirConstancia(Integer idAsistencia) {
        Asistencia asis = asistenciaRepo.findById(idAsistencia).orElse(null);
        if (asis == null || asis.getInscripcion() == null) return null;

        Inscripcion ins = asis.getInscripcion();
        Integer idEvento = ins.getEvento().getId();
        int porcentajeRequerido = (ins.getEvento().getPorcentajeAsistenciaMinimo() != null)
                ? ins.getEvento().getPorcentajeAsistenciaMinimo() : 80;

        // Calcular total de días del evento vs días asistidos por el participante
        long totalDiasEvento = agendaRepo.findByEventoIdAndEstatus(idEvento, 1).stream()
                .map(Agenda::getFecha).distinct().count();
        if (totalDiasEvento == 0) totalDiasEvento = 1;

        long diasAsistidos = asistenciaRepo.countByInscripcionIdAndEstatus(ins.getId(), 1);
        double porcentajeObtenido = (diasAsistidos * 100.0) / totalDiasEvento;

        if (porcentajeObtenido < porcentajeRequerido) {
            throw new IllegalStateException("No cumple con el porcentaje de asistencia para constancia. "
                    + "Obtenido: " + String.format("%.0f", porcentajeObtenido) + "% (" + diasAsistidos + "/" + totalDiasEvento
                    + " días) — Requerido: " + porcentajeRequerido + "%.");
        }

        Optional<Constancia> existente = constanciaRepo.findByAsistenciaId(idAsistencia);
        if (existente.isPresent()) {
            Constancia c = existente.get();
            c.setEstado("EMITIDA");
            c.setEstatus(1);
            c.setFechaEmision(new Date());
            return constanciaRepo.save(c);
        }

        Constancia nueva = new Constancia();
        nueva.setAsistencia(asis);
        nueva.setFolio("ITCH-CONST-" + Year.now().getValue() + "-00" + asis.getId());
        nueva.setFechaEmision(new Date());
        nueva.setEstado("EMITIDA");
        nueva.setEstatus(1);
        return constanciaRepo.save(nueva);
    }

    @Override
    public void eliminarConstancia(Integer idConstancia) {
        Constancia c = buscarConstanciaPorId(idConstancia);
        if (c != null) {
            c.setEstatus(0);
            c.setEstado("CANCELADA");
            constanciaRepo.save(c);
        }
    }
}