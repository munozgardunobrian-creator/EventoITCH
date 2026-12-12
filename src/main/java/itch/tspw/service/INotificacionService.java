package itch.tspw.service;

import java.util.List;
import itch.tspw.model.Evento;
import itch.tspw.model.Notificacion;

public interface INotificacionService {
    List<Notificacion> buscarTodasNotificaciones();
    void guardarNotificacion(Notificacion notificacion);
    void notificarCambioEvento(Evento evento, String tituloAlerta, String detalleMensaje);
    void marcarComoLeida(Integer idNotificacion);
    void eliminarNotificacion(Integer idNotificacion);
}