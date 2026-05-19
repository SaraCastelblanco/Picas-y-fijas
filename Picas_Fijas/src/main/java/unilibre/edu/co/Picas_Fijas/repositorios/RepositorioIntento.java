package unilibre.edu.co.Picas_Fijas.repositorios;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import unilibre.edu.co.Picas_Fijas.entidades.Intento;
import unilibre.edu.co.Picas_Fijas.entidades.Partida;

import java.util.List;

@Repository
public interface RepositorioIntento extends JpaRepository<Intento, Long> {
    List<Intento> findByPartidaOrderByOrdenAsc(Partida partida);
}

