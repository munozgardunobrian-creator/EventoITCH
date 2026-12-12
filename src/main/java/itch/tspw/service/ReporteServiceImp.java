package itch.tspw.service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import itch.tspw.model.Reporte;
import itch.tspw.repository.ReporteRepository;

@Service
public class ReporteServiceImp implements IReporteService {

    @Autowired
    private ReporteRepository reporteRepo;

    @Override
    public List<Reporte> buscarTodosReportes() {
        return reporteRepo.findByEstatusOrderByFechaGeneracionDesc(1);
    }

    @Override
    public Reporte generarYGuardarReporte(String tipoReporte, String parametrosFiltro, String datosResumen) {
        String filtroLimpio = (parametrosFiltro != null && !parametrosFiltro.trim().isEmpty())
                ? parametrosFiltro.trim() : "Todos los eventos activos";

        // Reactivacion automatica de 0 a 1 si ya existia un reporte con el mismo tipo y filtro
        Optional<Reporte> existente = reporteRepo.findByTipoReporteIgnoreCaseAndParametrosFiltroIgnoreCase(
                tipoReporte.trim(), filtroLimpio);

        if (existente.isPresent()) {
            Reporte repRecuperado = existente.get();
            repRecuperado.setFechaGeneracion(new Date());
            repRecuperado.setDatosResumen(datosResumen);
            repRecuperado.setEstatus(1);
            return reporteRepo.save(repRecuperado);
        }

        Reporte nuevo = new Reporte();
        nuevo.setTipoReporte(tipoReporte.trim());
        nuevo.setParametrosFiltro(filtroLimpio);
        nuevo.setFechaGeneracion(new Date());
        nuevo.setDatosResumen(datosResumen);
        nuevo.setEstatus(1);
        return reporteRepo.save(nuevo);
    }

    @Override
    public void eliminarReporte(Integer idReporte) {
        Reporte rep = reporteRepo.findById(idReporte).orElse(null);
        if (rep != null) {
            rep.setEstatus(0); // Borrado logico
            reporteRepo.save(rep);
        }
    }
}