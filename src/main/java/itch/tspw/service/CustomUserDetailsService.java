package itch.tspw.service;

import java.util.Collections;
import java.util.Date;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import itch.tspw.model.Autenticacion;
import itch.tspw.repository.AutenticacionRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private AutenticacionRepository authRepo;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Autenticacion auth = authRepo.findByUsernameIgnoreCase(username.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        boolean activo = auth.getUsuario() != null && auth.getUsuario().getEstado() == 1;

        // Registrar último acceso
        auth.setUltimoAcceso(new Date());
        authRepo.save(auth);

        String nombreRol = "ROLE_" + auth.getTipoUsuario().getNombre().toUpperCase();

        return User.builder()
                .username(auth.getUsername())
                .password(auth.getPasswordHash())
                .authorities(Collections.singletonList(new SimpleGrantedAuthority(nombreRol)))
                .disabled(!activo)
                .build();
    }
}