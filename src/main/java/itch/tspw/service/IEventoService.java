package itch.tspw.service;

import java.util.List;
import itch.tspw.model.Evento;

public interface IEventoService {
    List<Evento> buscarTodosEventos();
    List<Evento> buscarPorTituloYCategoria(String titulo, Integer idCategoria);
    Evento buscarEventoPorId(Integer idEvento);
    Evento guardarEvento(Evento evento);
    void eliminarEvento(Integer idEvento);
}