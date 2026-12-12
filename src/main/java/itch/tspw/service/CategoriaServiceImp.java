package itch.tspw.service;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import itch.tspw.model.Categoria;
import itch.tspw.repository.CategoriaRepository;

@Service
public class CategoriaServiceImp implements ICategoriaService {

    @Autowired
    private CategoriaRepository categoriaRepo;

    @Override
    public List<Categoria> buscarTodasCategorias() {
        // Solo retorna las activas (estado = 1)
        return categoriaRepo.findByEstado(1);
    }

    @Override
    public Categoria buscarCategoriaPorId(Integer idCategoria) {
        Optional<Categoria> optional = categoriaRepo.findById(idCategoria);
        return optional.orElse(null);
    }

    @Override
    public void guardarCategoria(Categoria categoria) {
        // Si es registro nuevo, revisamos si ya existe en la BD con estado 0 para reactivarlo a 1
        if (categoria.getId() == null && categoria.getNombre() != null) {
            Optional<Categoria> existente = categoriaRepo.findByNombreIgnoreCase(categoria.getNombre().trim());
            if (existente.isPresent()) {
                Categoria catRecuperada = existente.get();
                catRecuperada.setNombre(categoria.getNombre().trim());
                catRecuperada.setDescripcion(categoria.getDescripcion());
                catRecuperada.setColorIdentificador(categoria.getColorIdentificador());
                catRecuperada.setEstado(1); // Reactivacion automatica a 1 (Activo)
                categoriaRepo.save(catRecuperada);
                return;
            }
        }
        categoria.setEstado(1);
        categoriaRepo.save(categoria);
    }

    @Override
    public void eliminarCategoria(Integer idCategoria) {
        // Borrado logico: cambia estado a 0 en lugar de borrar fisicamente de la BD
        Categoria categoria = buscarCategoriaPorId(idCategoria);
        if (categoria != null) {
            categoria.setEstado(0);
            categoriaRepo.save(categoria);
        }
    }
}