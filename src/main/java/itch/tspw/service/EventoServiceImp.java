package itch.tspw.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import itch.tspw.model.Agenda;
import itch.tspw.model.Espacio;
import itch.tspw.model.Evento;
import itch.tspw.model.Usuario;
import itch.tspw.repository.AgendaRepository;
import itch.tspw.repository.EspacioRepository;
import itch.tspw.repository.EventoRepository;
import itch.tspw.repository.UsuarioRepository;

@Service
public class EventoServiceImp implements IEventoService {

    @Autowired
    private EventoRepository eventoRepo;

    @Autowired
    private EspacioRepository espacioRepo;

    @Autowired
    private UsuarioRepository usuarioRepo;

    @Autowired
    private AgendaRepository agendaRepo;

    @Override
    public List<Evento> buscarTodosEventos() {
        darDeBajaEventosVencidos();
        return eventoRepo.findByEstatus(1);
    }

    @Override
    public List<Evento> buscarPorTituloYCategoria(String titulo, Integer idCategoria) {
        darDeBajaEventosVencidos();
        boolean tieneTitulo = (titulo != null && !titulo.trim().isEmpty());
        boolean tieneCategoria = (idCategoria != null && idCategoria > 0);

        if (tieneTitulo && tieneCategoria) {
            return eventoRepo.findByEstatusAndTituloContainingIgnoreCaseAndCategoriaId(1, titulo.trim(), idCategoria);
        } else if (tieneTitulo) {
            return eventoRepo.findByEstatusAndTituloContainingIgnoreCase(1, titulo.trim());
        } else if (tieneCategoria) {
            return eventoRepo.findByEstatusAndCategoriaId(1, idCategoria);
        } else {
            return eventoRepo.findByEstatus(1);
        }
    }

    // Da de baja automaticamente (estatus = 0) los eventos cuya fecha/hora en Agenda ya vencio
    private void darDeBajaEventosVencidos() {
        List<Evento> activos = eventoRepo.findByEstatus(1);
        LocalDate hoy = LocalDate.now();
        LocalTime ahora = LocalTime.now();

        for (Evento ev : activos) {
            List<Agenda> agendas = agendaRepo.findByEventoIdAndEstatus(ev.getId(), 1);
            if (!agendas.isEmpty()) {
                boolean todasVencidas = true;
                for (Agenda ag : agendas) {
                    if (ag.getFecha() != null) {
                        boolean diaFuturo = ag.getFecha().isAfter(hoy);
                        boolean mismoDiaVigente = ag.getFecha().isEqual(hoy)
                                && (ag.getHoraFin() == null || !ag.getHoraFin().isBefore(ahora));

                        if (diaFuturo || mismoDiaVigente) {
                            todasVencidas = false;
                        } else {
                            // Dar de baja la reserva de agenda vencida
                            ag.setEstatus(0);
                            ag.setEstadoDisponibilidad("LIBRE");
                            agendaRepo.save(ag);
                        }
                    }
                }

                // Si todas las fechas del evento ya pasaron, dar de baja el evento automaticamente
                if (todasVencidas) {
                    ev.setEstado("FINALIZADO");
                    ev.setEstatus(0);
                    eventoRepo.save(ev);
                }
            }
        }
    }

    @Override
    public Evento buscarEventoPorId(Integer idEvento) {
        return eventoRepo.findById(idEvento).orElse(null);
    }

    @Override
    public Evento guardarEvento(Evento evento) {
        if (evento.getEspacio() != null && evento.getEspacio().getId() != null) {
            Espacio esp = espacioRepo.findById(evento.getEspacio().getId()).orElse(null);
            if (esp != null) {
                evento.setEsAlAireLibre(esp.getEsAlAireLibre());
                evento.setEspacio(esp);
            }
        }

        if (evento.getOrganizador() == null || evento.getOrganizador().getId() == null) {
            List<Usuario> usuarios = usuarioRepo.findAll();
            Usuario orgPorDefecto;
            if (usuarios.isEmpty()) {
                orgPorDefecto = new Usuario();
                orgPorDefecto.setNombre("Coordinación");
                orgPorDefecto.setApellidos("Institucional ITCH");
                orgPorDefecto.setNumeroControl("ORG-001");
                orgPorDefecto.setEmail("eventos@chilpancingo.tecnm.mx");
                orgPorDefecto.setTipoUsuario("ORGANIZADOR");
                orgPorDefecto.setEstado(1);
                orgPorDefecto = usuarioRepo.save(orgPorDefecto);
            } else {
                orgPorDefecto = usuarios.get(0);
            }
            evento.setOrganizador(orgPorDefecto);
        }

        if (evento.getId() == null && evento.getTitulo() != null) {
            Optional<Evento> existente = eventoRepo.findByTituloIgnoreCase(evento.getTitulo().trim());
            if (existente.isPresent()) {
                Evento evRecuperado = existente.get();
                evRecuperado.setTitulo(evento.getTitulo().trim());
                evRecuperado.setDescripcion(evento.getDescripcion());
                evRecuperado.setCategoria(evento.getCategoria());
                evRecuperado.setEspacio(evento.getEspacio());
                evRecuperado.setOrganizador(evento.getOrganizador());
                evRecuperado.setCupoMaximo(evento.getCupoMaximo());
                evRecuperado.setEsAlAireLibre(evento.getEsAlAireLibre());
                evRecuperado.setEstado(evento.getEstado() != null ? evento.getEstado() : "PROGRAMADO");
                evRecuperado.setEstatus(1);
                return eventoRepo.save(evRecuperado);
            }
        }

        evento.setEstatus(1);
        return eventoRepo.save(evento);
    }

    @Override
    public void eliminarEvento(Integer idEvento) {
        Evento evento = buscarEventoPorId(idEvento);
        if (evento != null) {
            evento.setEstatus(0);
            evento.setEstado("CANCELADO");
            eventoRepo.save(evento);

            List<Agenda> agendas = agendaRepo.findByEventoIdAndEstatus(idEvento, 1);
            for (Agenda ag : agendas) {
                ag.setEstatus(0);
                ag.setEstadoDisponibilidad("LIBRE");
                agendaRepo.save(ag);
            }
        }
    }
}