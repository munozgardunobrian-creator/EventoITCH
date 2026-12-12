package itch.tspw.service;

import java.util.List;
import itch.tspw.model.CodigoQR;
import itch.tspw.model.Inscripcion;
import itch.tspw.model.Usuario;

public interface IInscripcionService {
    List<Inscripcion> buscarTodasInscripciones();
    Inscripcion buscarPorId(Integer id);
    Usuario registrarEstudianteSinEvento(String numeroControl, String nombre, String apellidos, String email);
    Inscripcion registrarInscripcionAlumno(Integer idEvento, String numeroControl, String nombre, String apellidos, String email);
    CodigoQR buscarQrPorInscripcion(Integer idInscripcion);
    void cancelarInscripcion(Integer idInscripcion);
}