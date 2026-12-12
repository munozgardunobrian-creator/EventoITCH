package itch.tspw.service;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import itch.tspw.model.Espacio;
import itch.tspw.repository.EspacioRepository;

@Service
public class EspacioServiceImp implements IEspacioService {

    @Autowired
    private EspacioRepository espacioRepo;

    @Override
    public List<Espacio> buscarTodosEspacios() {
        return espacioRepo.findByEstado(1);
    }

    @Override
    public List<Espacio> buscarEspaciosDisponibles() {
        return espacioRepo.findByEstadoAndEstadoDisponibilidad(1, "DISPONIBLE");
    }

    @Override
    public Espacio buscarEspacioPorId(Integer idEspacio) {
        Optional<Espacio> optional = espacioRepo.findById(idEspacio);
        return optional.orElse(null);
    }

    @Override
    public void guardarEspacio(Espacio espacio) {
        if (espacio.getEsAlAireLibre() == null) {
            espacio.setEsAlAireLibre(false);
        }

        // Si es nuevo pero ya existe en la BD con ese nombre, se actualiza y se reactiva a estado = 1
        if (espacio.getId() == null && espacio.getNombre() != null) {
            Optional<Espacio> existente = espacioRepo.findByNombreIgnoreCase(espacio.getNombre().trim());
            if (existente.isPresent()) {
                Espacio espRecuperado = existente.get();
                espRecuperado.setNombre(espacio.getNombre().trim());
                espRecuperado.setTipo(espacio.getTipo());
                espRecuperado.setCapacidad(espacio.getCapacidad());
                espRecuperado.setEsAlAireLibre(espacio.getEsAlAireLibre());
                espRecuperado.setUbicacionFisica(espacio.getUbicacionFisica());
                espRecuperado.setEstadoDisponibilidad(espacio.getEstadoDisponibilidad());
                if (espacio.getFotoLugar() != null && !espacio.getFotoLugar().equals("no-image.png")) {
                    espRecuperado.setFotoLugar(espacio.getFotoLugar());
                }
                espRecuperado.setEstado(1); // Reactivacion automatica
                espacioRepo.save(espRecuperado);
                return;
            }
        }
        espacio.setEstado(1);
        espacioRepo.save(espacio);
    }

    @Override
    public void eliminarEspacio(Integer idEspacio) {
        // Borrado logico: cambia estado a 0
        Espacio espacio = buscarEspacioPorId(idEspacio);
        if (espacio != null) {
            espacio.setEstado(0);
            espacioRepo.save(espacio);
        }
    }
}