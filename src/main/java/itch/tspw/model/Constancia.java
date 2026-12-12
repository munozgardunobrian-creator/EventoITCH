package itch.tspw.model;

import java.util.Date;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "constancia")
public class Constancia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne
    @JoinColumn(name = "id_asistencia")
    private Asistencia asistencia;

    @ManyToOne
    @JoinColumn(name = "id_estudiante")
    private Usuario estudiante;

    @ManyToOne
    @JoinColumn(name = "id_evento")
    private Evento evento;

    @Column(unique = true, nullable = false)
    private String folio;

    private String folioUnico;

    private Date fechaEmision = new Date();

    private String urlDocumentoPDF;

    private String plantillaUsada = "PLANTILLA_OFICIAL_TECNM_ITCH_2026";

    // EMITIDA, CANCELADA
    private String estado = "EMITIDA";

    // 1 = ACTIVO, 0 = INACTIVO
    private Integer estatus = 1;

    public Constancia() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Asistencia getAsistencia() { return asistencia; }
    public void setAsistencia(Asistencia asistencia) {
        this.asistencia = asistencia;
        if (asistencia != null && asistencia.getInscripcion() != null) {
            this.estudiante = asistencia.getInscripcion().getEstudiante();
            this.evento = asistencia.getInscripcion().getEvento();
        }
    }

    public Usuario getEstudiante() { return estudiante; }
    public void setEstudiante(Usuario estudiante) { this.estudiante = estudiante; }

    public Evento getEvento() { return evento; }
    public void setEvento(Evento evento) { this.evento = evento; }

    public String getFolio() { return folio; }
    public void setFolio(String folio) {
        this.folio = folio;
        this.folioUnico = folio;
        this.urlDocumentoPDF = "/constancia/pdf/" + folio + ".pdf";
    }

    public String getFolioUnico() { return folioUnico; }
    public void setFolioUnico(String folioUnico) { this.folioUnico = folioUnico; }

    public Date getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(Date fechaEmision) { this.fechaEmision = fechaEmision; }

    public String getUrlDocumentoPDF() { return urlDocumentoPDF; }
    public void setUrlDocumentoPDF(String urlDocumentoPDF) { this.urlDocumentoPDF = urlDocumentoPDF; }

    public String getPlantillaUsada() { return plantillaUsada; }
    public void setPlantillaUsada(String plantillaUsada) { this.plantillaUsada = plantillaUsada; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Integer getEstatus() { return estatus; }
    public void setEstatus(Integer estatus) { this.estatus = estatus; }
}