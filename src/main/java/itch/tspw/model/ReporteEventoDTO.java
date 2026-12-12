package itch.tspw.model;

public class ReporteEventoDTO {
    private Integer idEvento;
    private String tituloEvento;
    private String lugar;
    private String horario;
    private Integer cupoMaximo;
    private Long totalAsistentes;
    private String estadoEvento;
    private String resultadoMeta;

    // Constructor usado por la consulta JPQL de AsistenciaRepository
    public ReporteEventoDTO(Integer idEvento, String tituloEvento, Long totalAsistentes) {
        this.idEvento = idEvento;
        this.tituloEvento = tituloEvento;
        this.totalAsistentes = totalAsistentes;
    }

    // Constructor completo para la tabla, gráfica y PDF
    public ReporteEventoDTO(Integer idEvento, String tituloEvento, String lugar, String horario,
                            Integer cupoMaximo, Long totalAsistentes, String estadoEvento, String resultadoMeta) {
        this.idEvento = idEvento;
        this.tituloEvento = tituloEvento;
        this.lugar = lugar;
        this.horario = horario;
        this.cupoMaximo = cupoMaximo;
        this.totalAsistentes = totalAsistentes;
        this.estadoEvento = estadoEvento;
        this.resultadoMeta = resultadoMeta;
    }

    public Integer getIdEvento() { return idEvento; }
    public String getTituloEvento() { return tituloEvento; }
    public String getLugar() { return lugar; }
    public String getHorario() { return horario; }
    public Integer getCupoMaximo() { return cupoMaximo; }
    public Long getTotalAsistentes() { return totalAsistentes; }
    public String getEstadoEvento() { return estadoEvento; }
    public String getResultadoMeta() { return resultadoMeta; }
}