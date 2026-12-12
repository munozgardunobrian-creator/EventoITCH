package itch.tspw.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import itch.tspw.model.Agenda;
import itch.tspw.model.Evento;
import itch.tspw.model.ReporteEventoDTO;
import itch.tspw.repository.AgendaRepository;
import itch.tspw.repository.AsistenciaRepository;
import itch.tspw.repository.EventoRepository;
import itch.tspw.service.ReportePdfService;

@Controller
@RequestMapping("/reporte")
public class ReporteController {

    @Autowired
    private AsistenciaRepository asistenciaRepo;

    @Autowired
    private EventoRepository eventoRepo;

    @Autowired
    private AgendaRepository agendaRepo;

    @Autowired
    private ReportePdfService reportePdfService;

    @GetMapping("/panel")
    public String mostrarPanelReportes(
            @RequestParam(value = "fechaInicio", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fechaInicio,
            @RequestParam(value = "fechaFin", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fechaFin,
            @RequestParam(value = "idEvento", required = false) Integer idEvento,
            Model model) {

        LocalDate finEfectivo = (fechaInicio != null && fechaFin == null) ? fechaInicio : fechaFin;
        List<ReporteEventoDTO> resultados = construirReporteDetallado(fechaInicio, finEfectivo, idEvento);
        long totalAsistentes = resultados.stream().mapToLong(ReporteEventoDTO::getTotalAsistentes).sum();

        model.addAttribute("eventos", eventoRepo.findAll());
        model.addAttribute("resultados", resultados);
        model.addAttribute("totalAsistentes", totalAsistentes);
        model.addAttribute("fechaInicio", fechaInicio);
        model.addAttribute("fechaFin", finEfectivo);
        model.addAttribute("idEvento", idEvento);

        return "reporte/panelReportes";
    }

    @GetMapping("/pdf")
    public ResponseEntity<byte[]> generarPdf(
            @RequestParam(value = "fechaInicio", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fechaInicio,
            @RequestParam(value = "fechaFin", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fechaFin,
            @RequestParam(value = "idEvento", required = false) Integer idEvento,
            @RequestParam(value = "descargar", defaultValue = "false") boolean descargar) {

        LocalDate finEfectivo = (fechaInicio != null && fechaFin == null) ? fechaInicio : fechaFin;
        List<ReporteEventoDTO> resultados = construirReporteDetallado(fechaInicio, finEfectivo, idEvento);

        String nombreEvento = "Todos los eventos";
        if (idEvento != null) {
            Evento ev = eventoRepo.findById(idEvento).orElse(null);
            if (ev != null) nombreEvento = "#" + ev.getId() + " - " + ev.getTitulo();
        }

        byte[] pdfBytes = reportePdfService.generarPdfReporte(resultados, fechaInicio, finEfectivo, nombreEvento);

        String disposicion = descargar ? "attachment; filename=reporte_asistencia_itch.pdf"
                                       : "inline; filename=reporte_asistencia_itch.pdf";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposicion)
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    private List<ReporteEventoDTO> construirReporteDetallado(LocalDate fechaInicio, LocalDate fechaFin, Integer idEvento) {
        // 1. Consulta JPQL de asistencias confirmadas agrupadas por ID de evento
        List<ReporteEventoDTO> conteos = asistenciaRepo.obtenerReporteAsistenciaPorEvento(fechaInicio, fechaFin, idEvento);
        Map<Integer, Long> mapaAsistencias = conteos.stream()
                .collect(Collectors.toMap(ReporteEventoDTO::getIdEvento, ReporteEventoDTO::getTotalAsistentes));

        // 2. Obtener eventos (incluyendo cancelados) para mostrar sus detalles completos
        List<Evento> eventosBase = (idEvento != null)
                ? eventoRepo.findById(idEvento).map(List::of).orElse(List.of())
                : eventoRepo.findAll();

        List<ReporteEventoDTO> listaFinal = new ArrayList<>();

        for (Evento ev : eventosBase) {
            List<Agenda> agendas = agendaRepo.findByEventoIdAndEstatus(ev.getId(), 1);
            agendas.sort(Comparator.comparing(Agenda::getFecha));

            // Si hay filtro de fechas, verificar que el evento tenga sesión en ese rango
            if (fechaInicio != null && fechaFin != null) {
                boolean coincideFecha = agendas.stream()
                        .anyMatch(a -> !a.getFecha().isBefore(fechaInicio) && !a.getFecha().isAfter(fechaFin));
                if (!coincideFecha && !mapaAsistencias.containsKey(ev.getId())) {
                    continue;
                }
            }

            String lugar = (ev.getEspacio() != null) ? ev.getEspacio().getNombre() : "Sin asignar";
            String horario = "Sin horario";
            if (!agendas.isEmpty()) {
                Agenda primera = agendas.get(0);
                Agenda ultima = agendas.get(agendas.size() - 1);
                String fechas = primera.getFecha().equals(ultima.getFecha())
                        ? primera.getFecha().toString()
                        : primera.getFecha() + " al " + ultima.getFecha();
                horario = fechas + " (" + primera.getHoraInicio() + " - " + primera.getHoraFin() + ")";
            }

            int cupo = (ev.getCupoMaximo() != null && ev.getCupoMaximo() > 0) ? ev.getCupoMaximo() : 1;
            long asistentes = mapaAsistencias.getOrDefault(ev.getId(), 0L);

            // Determinar si se canceló o si cumplió con la meta (% mínimo de asistencia sobre el cupo)
            String resultadoMeta;
            if ("CANCELADO".equalsIgnoreCase(ev.getEstado()) || ev.getEstatus() == 0) {
                resultadoMeta = "CANCELADO";
            } else {
                int metaPorcentaje = (ev.getPorcentajeAsistenciaMinimo() != null) ? ev.getPorcentajeAsistenciaMinimo() : 80;
                double pctAlcanzado = (asistentes * 100.0) / cupo;
                if (pctAlcanzado >= metaPorcentaje) {
                    resultadoMeta = "META CUMPLIDA (" + Math.round(pctAlcanzado) + "%)";
                } else {
                    resultadoMeta = "NO CUMPLIÓ (" + Math.round(pctAlcanzado) + "% / Meta " + metaPorcentaje + "%)";
                }
            }

            listaFinal.add(new ReporteEventoDTO(
                    ev.getId(),
                    ev.getTitulo(),
                    lugar,
                    horario,
                    cupo,
                    asistentes,
                    ev.getEstado(),
                    resultadoMeta
            ));
        }

        return listaFinal;
    }
}