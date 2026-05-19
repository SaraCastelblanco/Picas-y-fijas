package unilibre.edu.co.Picas_Fijas.servicios;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import unilibre.edu.co.Picas_Fijas.dto.UsuarioDto;
import unilibre.edu.co.Picas_Fijas.entidades.Usuario;
import unilibre.edu.co.Picas_Fijas.exception.ResourceNotFoundException;
import unilibre.edu.co.Picas_Fijas.repositorios.RepositorioUsuario;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ServicioUsuario implements Serializable {

    private final RepositorioUsuario repositorioUsuario;


    public UsuarioDto registrar(String nombre, String avatar) {
        String nombreTrim = nombre.trim();
        if (nombreTrim.isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío.");
        }
        if (nombreTrim.length() < 3) {
            throw new IllegalArgumentException("El nombre debe tener al menos 3 caracteres.");
        }
        if (repositorioUsuario.existsByNombreIgnoreCase(nombreTrim)) {
            throw new IllegalArgumentException("El nombre de usuario '" + nombreTrim + "' ya está en uso. Elige otro.");
        }
        Usuario nuevo = Usuario.builder()
                .nombre(nombreTrim)
                .avatar(avatar)
                .build();
        repositorioUsuario.save(nuevo);
        return toDto(nuevo);
    }

    public UsuarioDto obtenerPorId(Long id) {
        Usuario u = repositorioUsuario.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        return toDto(u);
    }

    public UsuarioDto obtenerPorNombre(String nombre) {
        Usuario u = repositorioUsuario.findByNombreIgnoreCase(nombre.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario '" + nombre + "' no encontrado"));
        return toDto(u);
    }

    public boolean existeNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return false; // No existe un nombre vacío como válido
        }
        return repositorioUsuario.existsByNombreIgnoreCase(nombre.trim());
    }

    public List<UsuarioDto> listarTodos() {
        return repositorioUsuario.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private UsuarioDto toDto(Usuario u) {
        int partidas = (u.getPartidas() != null) ? u.getPartidas().size() : 0;
        return UsuarioDto.builder()
                .id(u.getId())
                .nombre(u.getNombre())
                .avatar(u.getAvatar())
                .totalPartidas(partidas)
                .build();
    }

    public Usuario obtenerEntidad(Long id) {
        return repositorioUsuario.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
    }
}
