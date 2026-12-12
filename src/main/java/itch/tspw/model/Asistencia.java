package itch.tspw.model;

import java.time.LocalDate;
import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "asistencia")
public class Asistencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "id_inscripcion")
    private Inscripcion inscripcion;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaAsistencia = LocalDate.now();

    private Date fechaHoraIngreso = new Date();

    // QR, MANUAL
    private String metodoRegistro = "QR";

    private Boolean presente = true;

    // 1 = ACTIVO, 0 = INACTIVO
    private Integer estatus = 1;

    public Asistencia() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Inscripcion getInscripcion() { return inscripcion; }
    public void setInscripcion(Inscripcion inscripcion) { this.inscripcion = inscripcion; }
    public LocalDate getFechaAsistencia() { return fechaAsistencia; }
    public void setFechaAsistencia(LocalDate fechaAsistencia) { this.fechaAsistencia = fechaAsistencia; }
    public Date getFechaHoraIngreso() { return fechaHoraIngreso; }
    public void setFechaHoraIngreso(Date fechaHoraIngreso) { this.fechaHoraIngreso = fechaHoraIngreso; }
    public String getMetodoRegistro() { return metodoRegistro; }
    public void setMetodoRegistro(String metodoRegistro) { this.metodoRegistro = metodoRegistro; }
    public Boolean getPresente() { return presente; }
    public void setPresente(Boolean presente) { this.presente = presente; }
    public Integer getEstatus() { return estatus; }
    public void setEstatus(Integer estatus) { this.estatus = estatus; }
}