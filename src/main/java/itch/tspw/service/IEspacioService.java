package itch.tspw.service;

import java.util.List;
import itch.tspw.model.Espacio;

public interface IEspacioService {
    List<Espacio> buscarTodosEspacios();
    List<Espacio> buscarEspaciosDisponibles();
    Espacio buscarEspacioPorId(Integer idEspacio);
    void guardarEspacio(Espacio espacio);
    void eliminarEspacio(Integer idEspacio);
}