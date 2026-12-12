package itch.tspw.service;

import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import itch.tspw.model.Evento;
import itch.tspw.model.Inscripcion;
import itch.tspw.model.Notificacion;
import itch.tspw.repository.InscripcionRepository;
import itch.tspw.repository.NotificacionRepository;

@Service
public class NotificacionServiceImp implements INotificacionService {

    @Autowired
    private NotificacionRepository notificacionRepo;

    @Autowired
    private InscripcionRepository inscripcionRepo;

    @Override
    public List<Notificacion> buscarTodasNotificaciones() {
        return notificacionRepo.findByEstatusOrderByFechaEnvioDesc(1);
    }

    @Override
    public void guardarNotificacion(Notificacion notificacion) {
        notificacion.setEstatus(1);
        notificacion.setFechaEnvio(new Date());
        notificacionRepo.save(notificacion);
    }

    @Override
    public void notificarCambioEvento(Evento evento, String tituloAlerta, String detalleMensaje) {
        List<Inscripcion> inscritos = inscripcionRepo.findByEventoIdAndEstatus(evento.getId(), 1);

        if (!inscritos.isEmpty()) {
            for (Inscripcion ins : inscritos) {
                Notificacion notif = new Notificacion();
                notif.setUsuario(ins.getEstudiante());
                notif.setTitulo(tituloAlerta);
                notif.setMensaje("Participante " + ins.getEstudiante().getNombre() + ": " + detalleMensaje);
                notif.setTipo("SISTEMA / EMAIL");
                notif.setFechaEnvio(new Date());
                notif.setLeido(false);
                notif.setEstatus(1);
                notificacionRepo.save(notif);
            }
        } else {
            // Si aun no hay alumnos inscritos, registramos la alerta general asociada al organizador
            Notificacion notifGeneral = new Notificacion();
            notifGeneral.setUsuario(evento.getOrganizador());
            notifGeneral.setTitulo(tituloAlerta);
            notifGeneral.setMensaje("Aviso General a Inscritos del evento '" + evento.getTitulo() + "': " + detalleMensaje);
            notifGeneral.setTipo("SISTEMA");
            notifGeneral.setFechaEnvio(new Date());
            notifGeneral.setLeido(false);
            notifGeneral.setEstatus(1);
            notificacionRepo.save(notifGeneral);
        }
    }

    @Override
    public void marcarComoLeida(Integer idNotificacion) {
        Notificacion notif = notificacionRepo.findById(idNotificacion).orElse(null);
        if (notif != null) {
            notif.setLeido(true);
            notificacionRepo.save(notif);
        }
    }

    @Override
    public void eliminarNotificacion(Integer idNotificacion) {
        Notificacion notif = notificacionRepo.findById(idNotificacion).orElse(null);
        if (notif != null) {
            notif.setEstatus(0); // Borrado logico
            notificacionRepo.save(notif);
        }
    }
}