package itch.tspw.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
            		// 1. Recursos estáticos y acceso público (SIN /asistencia/escanear/**)
            		.requestMatchers(
            		    "/", "/inicio", "/login", "/registro", "/guardar-registro",
            		    "/imagenes/**", "/css/**", "/js/**",
            		    "/evento/listaevento", "/evento/detalle/**"
            		).permitAll()

                // 2. Panel exclusivo del ADMINISTRADOR (cambiar roles, habilitar/deshabilitar, editar, activar sábados/domingos)
                .requestMatchers("/admin/**").hasRole("ADMINISTRADOR")

                // 3. Gestión de Eventos, Categorías, Espacios, Agenda y Reportes (ORGANIZADOR y ADMIN)
                .requestMatchers("/evento/nuevoevento", "/evento/editar/**", "/evento/guardar", "/evento/eliminar/**")
                    .hasAnyRole("ORGANIZADOR", "ADMINISTRADOR")
                .requestMatchers("/categoria/**", "/espacio/**", "/agenda/**", "/reporte/**")
                    .hasAnyRole("ORGANIZADOR", "ADMINISTRADOR")

                // 4. Clima: Todos los logueados pueden ver, pero solo ORGANIZADOR/ADMIN ejecutan decisiones y simulaciones
                .requestMatchers("/clima/panel").authenticated()
                .requestMatchers("/clima/consultar/**", "/clima/simular-riesgo/**", "/clima/decision", "/clima/eliminar/**")
                    .hasAnyRole("ORGANIZADOR", "ADMINISTRADOR")

                 // 5. Inscripciones: ESTUDIANTE y DOCENTE pueden inscribirse; INVITADO solicita al organizador
                    .requestMatchers("/inscripcion/nuevainscripcion", "/inscripcion/guardar")
                        .hasAnyRole("ESTUDIANTE", "DOCENTE", "ORGANIZADOR", "ADMINISTRADOR")
                    .requestMatchers("/inscripcion/solicitar/**")
                        .hasRole("INVITADO")
                    .requestMatchers("/inscripcion/inscripcion-rapida")
                        .hasAnyRole("ORGANIZADOR", "ADMINISTRADOR")
                    .requestMatchers("/inscripcion/qr/**", "/inscripcion/listainscripcion", "/inscripcion/eliminar/**")
                        .hasAnyRole("ORGANIZADOR", "ADMINISTRADOR", "ESTUDIANTE", "INVITADO", "DOCENTE")

                     // 6. Asistencia: Solo ORGANIZADOR y ADMINISTRADOR pueden validar o escanear QR
                        .requestMatchers("/asistencia/manual", "/asistencia/asignar-evento", "/asistencia/validar-qr", "/asistencia/escanear/**")
                            .hasAnyRole("ORGANIZADOR", "ADMINISTRADOR")
                        .requestMatchers("/asistencia/eliminar/**", "/asistencia/editar/**")
                            .hasRole("ADMINISTRADOR")
                        .requestMatchers("/asistencia/**")
                            .hasAnyRole("ESTUDIANTE", "INVITADO", "DOCENTE", "ORGANIZADOR", "ADMINISTRADOR")

                // 7. Constancias y Notificaciones (filtradas por usuario en el controlador)
                .requestMatchers("/constancia/emitir/**", "/constancia/eliminar/**")
                    .hasAnyRole("ORGANIZADOR", "ADMINISTRADOR")
                .requestMatchers("/constancia/**", "/notificacion/**").authenticated()

                // Cualquier otra ruta requiere autenticación
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/evento/listaevento", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/evento/listaevento?logout")
                .permitAll()
            )
            .exceptionHandling(ex -> ex
                .accessDeniedPage("/acceso-denegado")
            )
            // Permite mostrar el PDF incrustado en el iframe dentro del mismo dominio (localhost)
            .headers(headers -> headers
                .frameOptions(frame -> frame.sameOrigin())
            );

        return http.build();
    }
}