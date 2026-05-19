package unilibre.edu.co.Picas_Fijas.repositorios;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import unilibre.edu.co.Picas_Fijas.entidades.Partida;
import unilibre.edu.co.Picas_Fijas.entidades.Usuario;

import java.util.List;
import java.util.Optional;

@Repository
public interface RepositorioPartida extends JpaRepository<Partida, Long> {
    List<Partida> findByUsuarioOrderByFechaInicioDesc(Usuario usuario);
    Optional<Partida> findByIdAndTerminadaFalse(Long id);
}