package itch.tspw.model;

import java.util.Date;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "reporte")
public class Reporte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // ASISTENCIA_GLOBAL, OCUPACION_EVENTOS, CONSTANCIAS_EMITIDAS, RIESGO_CLIMATICO
    private String tipoReporte;

    private String parametrosFiltro;

    private Date fechaGeneracion = new Date();

    @Column(columnDefinition = "TEXT")
    private String datosResumen;

    // 1 = ACTIVO, 0 = INACTIVO (Borrado logico)
    private Integer estatus = 1;

    public Reporte() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getTipoReporte() { return tipoReporte; }
    public void setTipoReporte(String tipoReporte) { this.tipoReporte = tipoReporte; }

    public String getParametrosFiltro() { return parametrosFiltro; }
    public void setParametrosFiltro(String parametrosFiltro) { this.parametrosFiltro = parametrosFiltro; }

    public Date getFechaGeneracion() { return fechaGeneracion; }
    public void setFechaGeneracion(Date fechaGeneracion) { this.fechaGeneracion = fechaGeneracion; }

    public String getDatosResumen() { return datosResumen; }
    public void setDatosResumen(String datosResumen) { this.datosResumen = datosResumen; }

    public Integer getEstatus() { return estatus; }
    public void setEstatus(Integer estatus) { this.estatus = estatus; }
}