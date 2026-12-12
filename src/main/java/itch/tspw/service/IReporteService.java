package itch.tspw.service;

import java.util.List;
import itch.tspw.model.Reporte;

public interface IReporteService {
    List<Reporte> buscarTodosReportes();
    Reporte generarYGuardarReporte(String tipoReporte, String parametrosFiltro, String datosResumen);
    void eliminarReporte(Integer idReporte);
}