package itch.tspw.service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.List;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;

import itch.tspw.model.ReporteEventoDTO;

@Service
public class ReportePdfService {

    public byte[] generarPdfReporte(List<ReporteEventoDTO> datos, LocalDate fechaInicio, LocalDate fechaFin, String nombreEvento) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
     // Reemplaza la línea de Document y la sección 3 (Tabla de resultados) en ReportePdfService.java:
        Document document = new Document(PageSize.LETTER.rotate(), 30, 30, 30, 30);

        try {
            PdfWriter.getInstance(document, baos);
            document.open();

            // 1. Encabezado con logos institucionales (si existen en src/main/resources/static/imagenes/)
            PdfPTable headerTable = new PdfPTable(3);
            headerTable.setWidthPercentage(100);
            headerTable.setWidths(new float[]{2f, 6f, 2f});

            headerTable.addCell(crearCeldaLogo("static/imagenes/logo_tecnm.png", Element.ALIGN_LEFT));

            Font fInst = new Font(Font.HELVETICA, 11, Font.BOLD, new Color(27, 57, 106));
            Font fSub = new Font(Font.HELVETICA, 9, Font.NORMAL, Color.DARK_GRAY);
            Paragraph pCentro = new Paragraph();
            pCentro.setAlignment(Element.ALIGN_CENTER);
            pCentro.add(new Chunk("TECNOLÓGICO NACIONAL DE MÉXICO\n", fInst));
            pCentro.add(new Chunk("Instituto Tecnológico de Chilpancingo\n", fInst));
            pCentro.add(new Chunk("Sistema EventoITCH — Reporte de Asistencia por Evento", fSub));

            PdfPCell cellCentro = new PdfPCell(pCentro);
            cellCentro.setBorder(Rectangle.NO_BORDER);
            cellCentro.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cellCentro.setHorizontalAlignment(Element.ALIGN_CENTER);
            headerTable.addCell(cellCentro);

            headerTable.addCell(crearCeldaLogo("static/imagenes/logo_itch.png", Element.ALIGN_RIGHT));
            document.add(headerTable);

            document.add(new Paragraph(" "));

            // 2. Resumen de filtros aplicados
            Font fFiltro = new Font(Font.HELVETICA, 10, Font.NORMAL, Color.BLACK);
            String rangoTexto = (fechaInicio != null && fechaFin != null)
                    ? (fechaInicio.equals(fechaFin) ? "Día específico: " + fechaInicio : "Del " + fechaInicio + " al " + fechaFin)
                    : (fechaInicio != null ? "Desde: " + fechaInicio : "Todas las fechas");

            Paragraph pFiltros = new Paragraph(
                    "Periodo consultado: " + rangoTexto + "   |   Evento: " + nombreEvento + "   |   Emisión: " + LocalDate.now(),
                    fFiltro);
            pFiltros.setSpacingAfter(12f);
            document.add(pFiltros);

            // 3. Tabla de resultados
            PdfPTable table = new PdfPTable(7);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{0.8f, 2.3f, 1.8f, 2.5f, 1.0f, 1.1f, 2.0f});

            Font fTh = new Font(Font.HELVETICA, 9, Font.BOLD, Color.WHITE);
            Color azulTec = new Color(27, 57, 106);

            agregarEncabezado(table, "ID", fTh, azulTec);
            agregarEncabezado(table, "Evento", fTh, azulTec);
            agregarEncabezado(table, "Lugar", fTh, azulTec);
            agregarEncabezado(table, "Fecha y Hora", fTh, azulTec);
            agregarEncabezado(table, "Cupo", fTh, azulTec);
            agregarEncabezado(table, "Asistencia", fTh, azulTec);
            agregarEncabezado(table, "Meta / Estado", fTh, azulTec);

            Font fTd = new Font(Font.HELVETICA, 8.5f, Font.NORMAL, Color.BLACK);
            long granTotal = 0;

            for (ReporteEventoDTO fila : datos) {
                agregarCelda(table, "#" + fila.getIdEvento(), fTd, Element.ALIGN_CENTER);
                agregarCelda(table, fila.getTituloEvento(), fTd, Element.ALIGN_LEFT);
                agregarCelda(table, fila.getLugar(), fTd, Element.ALIGN_LEFT);
                agregarCelda(table, fila.getHorario(), fTd, Element.ALIGN_CENTER);
                agregarCelda(table, String.valueOf(fila.getCupoMaximo()), fTd, Element.ALIGN_CENTER);
                agregarCelda(table, String.valueOf(fila.getTotalAsistentes()), fTd, Element.ALIGN_CENTER);
                agregarCelda(table, fila.getResultadoMeta(), fTd, Element.ALIGN_CENTER);
                granTotal += fila.getTotalAsistentes();
            }

            Font fTotal = new Font(Font.HELVETICA, 9, Font.BOLD, Color.BLACK);
            PdfPCell cTotalLbl = new PdfPCell(new Phrase("TOTAL DE ASISTENTES CONFIRMADOS", fTotal));
            cTotalLbl.setColspan(5);
            cTotalLbl.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cTotalLbl.setBackgroundColor(new Color(230, 236, 245));
            cTotalLbl.setPadding(6f);
            table.addCell(cTotalLbl);

            PdfPCell cTotalVal = new PdfPCell(new Phrase(String.valueOf(granTotal), fTotal));
            cTotalVal.setColspan(2);
            cTotalVal.setHorizontalAlignment(Element.ALIGN_CENTER);
            cTotalVal.setBackgroundColor(new Color(230, 236, 245));
            cTotalVal.setPadding(6f);
            table.addCell(cTotalVal);

            document.add(table);
            document.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return baos.toByteArray();
    }

    private PdfPCell crearCeldaLogo(String classpathPath, int alineacion) {
        PdfPCell cell = new PdfPCell();
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setHorizontalAlignment(alineacion);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        try {
            ClassPathResource res = new ClassPathResource(classpathPath);
            if (res.exists()) {
                Image img = Image.getInstance(res.getInputStream().readAllBytes());
                img.scaleToFit(70, 55);
                cell.addElement(img);
            }
        } catch (Exception ignored) {}
        return cell;
    }

    private void agregarEncabezado(PdfPTable table, String texto, Font font, Color bg) {
        PdfPCell cell = new PdfPCell(new Phrase(texto, font));
        cell.setBackgroundColor(bg);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(7f);
        table.addCell(cell);
    }
    
    private void agregarCelda(PdfPTable table, String texto, Font font, int alineacion) {
        PdfPCell cell = new PdfPCell(new Phrase(texto != null ? texto : "", font));
        cell.setHorizontalAlignment(alineacion);
        cell.setPadding(5f);
        table.addCell(cell);
    }
}