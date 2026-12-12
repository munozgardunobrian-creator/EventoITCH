package itch.tspw.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import itch.tspw.model.Categoria;
import itch.tspw.service.ICategoriaService;

@Controller
@RequestMapping("/categoria")
public class CategoriaController {

    @Autowired
    private ICategoriaService categoriaService;

    @GetMapping("/listacategoria")
    public String mostrarListaCategoria(Model model) {
        List<Categoria> lista = categoriaService.buscarTodasCategorias();
        model.addAttribute("categorias", lista);
        return "categoria/tablaCategorias";
    }

    @GetMapping("/nuevacategoria")
    public String mostrarFormularioNueva(Model model) {
        model.addAttribute("categoria", new Categoria());
        return "categoria/formCategoria";
    }

    @GetMapping("/editar/{id}")
    public String editarCategoria(@PathVariable("id") int idCategoria, Model model) {
        Categoria categoria = categoriaService.buscarCategoriaPorId(idCategoria);
        model.addAttribute("categoria", categoria);
        return "categoria/formCategoria";
    }

    @PostMapping("/guardar")
    public String guardarCategoria(Categoria categoria, RedirectAttributes attributes) {
        categoriaService.guardarCategoria(categoria);
        attributes.addFlashAttribute("msg", "Categoría guardada o reactivada correctamente.");
        return "redirect:/categoria/listacategoria";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarCategoria(@PathVariable("id") int idCategoria, RedirectAttributes attributes) {
        categoriaService.eliminarCategoria(idCategoria);
        attributes.addFlashAttribute("msg", "Categoría dada de baja (Estado: 0 - Inactivo).");
        return "redirect:/categoria/listacategoria";
    }
}