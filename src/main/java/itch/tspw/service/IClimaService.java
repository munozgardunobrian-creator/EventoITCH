package itch.tspw.service;

import java.util.List;
import itch.tspw.model.Clima;
import itch.tspw.model.Evento;

public interface IClimaService {
    List<Clima> buscarHistorialClima();
    Clima consultarClimaApiParaEvento(Evento evento);
    Clima simularRiesgoClimaticoParaPrueba(Evento evento);
    void eliminarClima(Integer idClima);
}