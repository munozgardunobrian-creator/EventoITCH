package itch.tspw.service;

import java.util.List;
import itch.tspw.model.Categoria;

public interface ICategoriaService {
    List<Categoria> buscarTodasCategorias();
    Categoria buscarCategoriaPorId(Integer idCategoria);
    void guardarCategoria(Categoria categoria);
    void eliminarCategoria(Integer idCategoria);
}