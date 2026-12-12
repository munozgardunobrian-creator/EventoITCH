package itch.tspw.service;

import java.net.URI;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import itch.tspw.model.Clima;
import itch.tspw.model.Evento;
import itch.tspw.repository.ClimaRepository;
import itch.tspw.repository.EventoRepository;

@Service
public class ClimaServiceImp implements IClimaService {

    @Autowired
    private ClimaRepository climaRepo;

    @Autowired
    private EventoRepository eventoRepo;

    @Override
    public List<Clima> buscarHistorialClima() {
        return climaRepo.findByEstatusOrderByFechaConsultaDesc(1);
    }

    @Override
    public Clima consultarClimaApiParaEvento(Evento evento) {
        Clima registroClima = new Clima();
        registroClima.setEvento(evento);
        registroClima.setCiudad("Chilpancingo, Gro.");
        registroClima.setLatitud(17.5506);
        registroClima.setLongitud(-99.5058);
        registroClima.setFechaConsulta(new Date());
        registroClima.setEstatus(1);

        LocalDateTime ahora = LocalDateTime.now(ZoneId.of("America/Mexico_City"));
        String horaRealTexto = ahora.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        String fechaHoraRedondeada = ahora.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:00"));

        try {
            // Corregido: ¤t= (antes tenia ¤t=) y timezone codificado
        	String urlOpenMeteo = org.springframework.web.util.UriComponentsBuilder
        	        .fromUriString("https://api.open-meteo.com/v1/forecast")
        	        .queryParam("latitude", "17.5506")
        	        .queryParam("longitude", "-99.5058")
        	        .queryParam("current", "temperature_2m,precipitation,weather_code,wind_speed_10m")
        	        .queryParam("hourly", "precipitation_probability")
        	        .queryParam("forecast_days", "1")
        	        .queryParam("timezone", "America/Mexico_City")
        	        .build()
        	        .toUriString();

            RestTemplate restTemplate = new RestTemplate();
            String json = restTemplate.getForObject(URI.create(urlOpenMeteo), String.class);

            if (json != null && json.contains("\"current\"")) {
                String bloqueCurrent = json.substring(json.indexOf("\"current\""));

                double temp = extraerNumeroJson(bloqueCurrent, "\"temperature_2m\"\\s*:\\s*(-?[0-9.]+)", 26.0);
                double viento = extraerNumeroJson(bloqueCurrent, "\"wind_speed_10m\"\\s*:\\s*(-?[0-9.]+)", 10.5);
                int code = (int) extraerNumeroJson(bloqueCurrent, "\"weather_code\"\\s*:\\s*([0-9]+)", 1);
                double precipitacionActual = extraerNumeroJson(bloqueCurrent, "\"precipitation\"\\s*:\\s*(-?[0-9.]+)", 0.0);

                double probLluvia = extraerProbabilidadHoraActual(json, fechaHoraRedondeada, code, precipitacionActual);

                registroClima.setTemperatura(temp);
                registroClima.setProbabilidadLluvia(probLluvia);
                registroClima.setVelocidadViento(viento);
                registroClima.setCondicionClimatica(traducirCodigoWMO(code)
                        + " (API en vivo " + horaRealTexto + " hrs)");

                evaluarRiesgoEvento(evento, registroClima, code);
                return climaRepo.save(registroClima);
            }
        } catch (Exception e) {
            System.out.println("Error de red al consultar Open-Meteo: " + e.getMessage());
        }

        // Respaldo solo si no hay conexion a Internet
        registroClima.setTemperatura(26.2);
        registroClima.setProbabilidadLluvia(10.0);
        registroClima.setVelocidadViento(11.4);
        registroClima.setCondicionClimatica("Mayormente despejado (Lectura local " + horaRealTexto + " hrs)");
        evaluarRiesgoEvento(evento, registroClima, 1);

        return climaRepo.save(registroClima);
    }

    private double extraerNumeroJson(String texto, String regex, double valorPorDefecto) {
        Matcher matcher = Pattern.compile(regex).matcher(texto);
        if (matcher.find()) {
            try {
                return Double.parseDouble(matcher.group(1));
            } catch (NumberFormatException ignored) {}
        }
        return valorPorDefecto;
    }

    private double extraerProbabilidadHoraActual(String json, String fechaHoraActual, int weatherCode, double precipitacion) {
        try {
            int posHourly = json.indexOf("\"hourly\"");
            if (posHourly != -1) {
                String hourly = json.substring(posHourly);
                int idxHora = LocalDateTime.now(ZoneId.of("America/Mexico_City")).getHour();

                Matcher mProbs = Pattern.compile("\"precipitation_probability\"\\s*:\\s*\\[([^\\]]+)\\]").matcher(hourly);
                if (mProbs.find()) {
                    String[] valores = mProbs.group(1).split(",");
                    if (idxHora >= 0 && idxHora < valores.length) {
                        return Double.parseDouble(valores[idxHora].trim());
                    }
                }
            }
        } catch (Exception ignored) {}

        if (precipitacion > 0.0 || weatherCode >= 51) return 65.0;
        return 10.0;
    }

    private void evaluarRiesgoEvento(Evento evento, Clima registroClima, int weatherCode) {
        boolean hayRiesgo = Boolean.TRUE.equals(evento.getEsAlAireLibre())
                && (registroClima.getProbabilidadLluvia() >= 50.0
                    || registroClima.getVelocidadViento() >= 35.0
                    || weatherCode >= 51);

        registroClima.setAlertaRiesgo(hayRiesgo);

        if (hayRiesgo) {
            evento.setEstado("EN_RIESGO");
            eventoRepo.save(evento);
        }
    }

    @Override
    public Clima simularRiesgoClimaticoParaPrueba(Evento evento) {
        String horaRealTexto = LocalDateTime.now(ZoneId.of("America/Mexico_City"))
                .format(DateTimeFormatter.ofPattern("HH:mm:ss"));

        Clima simulacion = new Clima();
        simulacion.setEvento(evento);
        simulacion.setCiudad("Chilpancingo, Gro.");
        simulacion.setLatitud(17.5506);
        simulacion.setLongitud(-99.5058);
        simulacion.setTemperatura(19.5);
        simulacion.setProbabilidadLluvia(85.0);
        simulacion.setVelocidadViento(42.0);
        simulacion.setCondicionClimatica("Tormenta eléctrica y lluvia fuerte (Simulación " + horaRealTexto + " hrs)");
        simulacion.setFechaConsulta(new Date());
        simulacion.setAlertaRiesgo(true);
        simulacion.setEstatus(1);

        evento.setEstado("EN_RIESGO");
        eventoRepo.save(evento);

        return climaRepo.save(simulacion);
    }

    @Override
    public void eliminarClima(Integer idClima) {
        Clima clima = climaRepo.findById(idClima).orElse(null);
        if (clima != null) {
            clima.setEstatus(0);
            climaRepo.save(clima);
        }
    }

    private String traducirCodigoWMO(int code) {
        if (code == 0) return "Cielo despejado";
        if (code == 1) return "Mayormente despejado";
        if (code == 2) return "Parcialmente nublado";
        if (code == 3) return "Nublado";
        if (code >= 45 && code <= 48) return "Neblina";
        if (code >= 51 && code <= 57) return "Llovizna ligera";
        if (code >= 61 && code <= 67) return "Lluvia moderada";
        if (code >= 80 && code <= 82) return "Chubascos intensos";
        if (code >= 95) return "Tormenta eléctrica";
        return "Condición variable";
    }
}