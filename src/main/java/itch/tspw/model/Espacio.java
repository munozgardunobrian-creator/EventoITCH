package itch.tspw.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "espacio")
public class Espacio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private String nombre;

    private String fotoLugar = "no-image.png";

    // AULA, AUDITORIO, CANCHA, LABORATORIO
    private String tipo;

    private Integer capacidad;

    private Boolean esAlAireLibre = false;

    private String ubicacionFisica;

    // DISPONIBLE, MANTENIMIENTO
    private String estadoDisponibilidad = "DISPONIBLE";

    // 1 = ACTIVO, 0 = INACTIVO
    private Integer estado = 1;

    public Espacio() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getFotoLugar() { return fotoLugar; }
    public void setFotoLugar(String fotoLugar) { this.fotoLugar = fotoLugar; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public Integer getCapacidad() { return capacidad; }
    public void setCapacidad(Integer capacidad) { this.capacidad = capacidad; }

    public Boolean getEsAlAireLibre() { return esAlAireLibre; }
    public void setEsAlAireLibre(Boolean esAlAireLibre) { this.esAlAireLibre = esAlAireLibre; }

    public String getUbicacionFisica() { return ubicacionFisica; }
    public void setUbicacionFisica(String ubicacionFisica) { this.ubicacionFisica = ubicacionFisica; }

    public String getEstadoDisponibilidad() { return estadoDisponibilidad; }
    public void setEstadoDisponibilidad(String estadoDisponibilidad) { this.estadoDisponibilidad = estadoDisponibilidad; }

    public Integer getEstado() { return estado; }
    public void setEstado(Integer estado) { this.estado = estado; }
}