package itch.tspw.model;

import java.util.Date;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "codigo_qr")
public class CodigoQR {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne
    @JoinColumn(name = "id_inscripcion")
    private Inscripcion inscripcion;

    @Column(unique = true, nullable = false)
    private String tokenCodigo;

    private String codigoHash;

    @Column(columnDefinition = "TEXT")
    private String qrImagenBase64_URL;

    private Date fechaGeneracion = new Date();

    private Date fechaExpiracion;

    private Boolean fueUsado = false;

    // ACTIVO, USADO, CANCELADO
    private String estado = "ACTIVO";

    // 1 = ACTIVO, 0 = INACTIVO
    private Integer estatus = 1;

    public CodigoQR() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Inscripcion getInscripcion() { return inscripcion; }
    public void setInscripcion(Inscripcion inscripcion) { this.inscripcion = inscripcion; }

    public String getTokenCodigo() { return tokenCodigo; }
    public void setTokenCodigo(String tokenCodigo) {
        this.tokenCodigo = tokenCodigo;
        this.codigoHash = tokenCodigo;
        this.qrImagenBase64_URL = "https://api.qrserver.com/v1/create-qr-code/?size=220x220&data=" + tokenCodigo;
    }

    public String getCodigoHash() { return codigoHash; }
    public void setCodigoHash(String codigoHash) { this.codigoHash = codigoHash; }

    public String getQrImagenBase64_URL() { return qrImagenBase64_URL; }
    public void setQrImagenBase64_URL(String qrImagenBase64_URL) { this.qrImagenBase64_URL = qrImagenBase64_URL; }

    public Date getFechaGeneracion() { return fechaGeneracion; }
    public void setFechaGeneracion(Date fechaGeneracion) { this.fechaGeneracion = fechaGeneracion; }

    public Date getFechaExpiracion() { return fechaExpiracion; }
    public void setFechaExpiracion(Date fechaExpiracion) { this.fechaExpiracion = fechaExpiracion; }

    public Boolean getFueUsado() { return fueUsado; }
    public void setFueUsado(Boolean fueUsado) { this.fueUsado = fueUsado; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) {
        this.estado = estado;
        this.fueUsado = "USADO".equalsIgnoreCase(estado);
    }

    public Integer getEstatus() { return estatus; }
    public void setEstatus(Integer estatus) { this.estatus = estatus; }
}