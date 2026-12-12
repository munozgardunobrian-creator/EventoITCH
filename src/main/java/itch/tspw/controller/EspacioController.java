package itch.tspw.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import itch.tspw.Utileria;
import itch.tspw.model.Espacio;
import itch.tspw.service.IEspacioService;

@Controller
@RequestMapping("/espacio")
public class EspacioController {

    @Value("${eventoitch.ruta.imagenes}")
    private String ruta;

    @Autowired
    private IEspacioService espacioService;

    @GetMapping("/listaespacio")
    public String mostrarListaEspacios(Model model) {
        List<Espacio> lista = espacioService.buscarTodosEspacios();
        model.addAttribute("espacios", lista);
        return "espacio/tablaEspacios";
    }

    @GetMapping("/nuevoespacio")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("espacio", new Espacio());
        return "espacio/formEspacio";
    }

    @GetMapping("/editar/{id}")
    public String editarEspacio(@PathVariable("id") int idEspacio, Model model) {
        Espacio espacio = espacioService.buscarEspacioPorId(idEspacio);
        model.addAttribute("espacio", espacio);
        return "espacio/formEspacio";
    }

    @PostMapping("/guardar")
    public String guardarEspacio(Espacio espacio,
            @RequestParam("archivoImagen") MultipartFile multiPart,
            RedirectAttributes attributes) {

        if (!multiPart.isEmpty()) {
            String fotoAnterior = espacio.getFotoLugar();
            String nombreFotoNueva = Utileria.guardarArchivo(multiPart, ruta);

            if (nombreFotoNueva != null) {
                if (fotoAnterior != null && !fotoAnterior.isEmpty() && !fotoAnterior.equals("no-image.png")) {
                    try {
                        Path rutaAnterior = Paths.get(ruta, fotoAnterior);
                        Files.deleteIfExists(rutaAnterior);
                    } catch (IOException e) {
                        System.out.println("No se pudo borrar la foto anterior: " + e.getMessage());
                    }
                }
                espacio.setFotoLugar(nombreFotoNueva);
            }
        } else if (espacio.getFotoLugar() == null || espacio.getFotoLugar().isEmpty()) {
            espacio.setFotoLugar("no-image.png");
        }

        espacioService.guardarEspacio(espacio);
        attributes.addFlashAttribute("msg", "Espacio guardado correctamente.");
        return "redirect:/espacio/listaespacio";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarEspacio(@PathVariable("id") int idEspacio, RedirectAttributes attributes) {
        espacioService.eliminarEspacio(idEspacio);
        attributes.addFlashAttribute("msg", "Espacio dado de baja (Estado: 0 - Inactivo).");
        return "redirect:/espacio/listaespacio";
    }
}