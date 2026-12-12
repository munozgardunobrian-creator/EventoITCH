package itch.tspw.service;

import java.util.List;
import itch.tspw.model.Asistencia;
import itch.tspw.model.Constancia;

public interface IAsistenciaConstanciaService {
    List<Asistencia> buscarTodasAsistencias();
    Asistencia registrarAsistenciaPorTokenQr(String tokenCodigo);
    Asistencia registrarAsistenciaManual(Integer idInscripcion);
    void eliminarAsistencia(Integer idAsistencia);

    List<Constancia> buscarTodasConstancias();
    Constancia buscarConstanciaPorId(Integer idConstancia);
    Constancia emitirConstancia(Integer idAsistencia);
    void eliminarConstancia(Integer idConstancia);
}