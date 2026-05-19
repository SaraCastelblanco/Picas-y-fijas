package unilibre.edu.co.Picas_Fijas.servicios;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import unilibre.edu.co.Picas_Fijas.dto.IntentoDto;
import unilibre.edu.co.Picas_Fijas.dto.PartidaDto;
import unilibre.edu.co.Picas_Fijas.dto.RankingDto;
import unilibre.edu.co.Picas_Fijas.dto.UsuarioDto;
import unilibre.edu.co.Picas_Fijas.entidades.Intento;
import unilibre.edu.co.Picas_Fijas.entidades.Partida;
import unilibre.edu.co.Picas_Fijas.entidades.Usuario;
import unilibre.edu.co.Picas_Fijas.exception.ResourceNotFoundException;
import unilibre.edu.co.Picas_Fijas.repositorios.RepositorioIntento;
import unilibre.edu.co.Picas_Fijas.repositorios.RepositorioPartida;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ServicioJuego implements Serializable {

    private final RepositorioPartida repositorioPartida;
    private final RepositorioIntento repositorioIntento;
    private final ServicioUsuario servicioUsuario;

    public String generarNumeroSecreto() {
        List<Integer> digitos = new ArrayList<>(Arrays.asList(0, 1, 2, 3, 4, 5, 6, 7, 8, 9));
        Collections.shuffle(digitos);
        while (digitos.get(0) == 0) {
            Collections.shuffle(digitos);
        }
        return "" + digitos.get(0) + digitos.get(1) + digitos.get(2) + digitos.get(3);
    }


    public PartidaDto iniciarPartida(Long usuarioId) {
        Usuario usuario = servicioUsuario.obtenerEntidad(usuarioId);
        String secreto = generarNumeroSecreto();

        Partida partida = Partida.builder()
                .numeroSecreto(secreto)
                .fechaInicio(LocalDateTime.now())
                .intentos(0)
                .terminada(false)
                .usuario(usuario)
                .build();

        repositorioPartida.save(partida);
        return toDto(partida, new ArrayList<>());
    }


    @PersistenceContext
    private EntityManager entityManager;
    public List<RankingDto> obtenerRanking() {
        // Consulta nativa: mejor partida de cada usuario (menor número de intentos)
        String jpql = "SELECT new edu.ulibre.picasyfijas.dto.RankingDto(u.nombre, u.avatar, MIN(p.intentos)) " +
                "FROM Partida p JOIN p.usuario u " +
                "WHERE p.terminada = true AND p.intentos > 0 " +
                "GROUP BY u.id, u.nombre, u.avatar " +
                "ORDER BY MIN(p.intentos) ASC";
        return entityManager.createQuery(jpql, RankingDto.class)
                .setMaxResults(10)
                .getResultList();
    }
    public ResultadoIntento procesarIntento(Long partidaId, String numero) {
        // Validaciones
        if (numero == null || !numero.matches("\\d{4}")) {
            throw new IllegalArgumentException("Debes ingresar exactamente 4 dígitos numéricos.");
        }
        if (tieneDigitosRepetidos(numero)) {
            throw new IllegalArgumentException("Los 4 dígitos deben ser DIFERENTES entre sí.");
        }

        Partida partida = repositorioPartida.findByIdAndTerminadaFalse(partidaId)
                .orElseThrow(() -> new ResourceNotFoundException("Partida no encontrada o ya terminada."));

        String secreto = partida.getNumeroSecreto();
        int fijas = calcularFijas(secreto, numero);
        int picas = calcularPicas(secreto, numero);

        int orden = partida.getIntentos() + 1;

        Intento intento = Intento.builder()
                .numero(numero)
                .fijas(fijas)
                .picas(picas)
                .orden(orden)
                .partida(partida)
                .build();
        repositorioIntento.save(intento);

        partida.setIntentos(orden);

        boolean gano = fijas == 4;
        if (gano) {
            partida.setTerminada(true);
            partida.setFechaFin(LocalDateTime.now());
        }
        repositorioPartida.save(partida);

        List<Intento> todos = repositorioIntento.findByPartidaOrderByOrdenAsc(partida);
        return new ResultadoIntento(toDto(partida, todos), fijas, picas, gano, numero);
    }


    public PartidaDto obtenerPartida(Long partidaId) {
        Partida partida = repositorioPartida.findById(partidaId)
                .orElseThrow(() -> new ResourceNotFoundException("Partida no encontrada."));
        List<Intento> intentos = repositorioIntento.findByPartidaOrderByOrdenAsc(partida);
        return toDto(partida, intentos);
    }


    public List<PartidaDto> historialUsuario(Long usuarioId) {
        Usuario usuario = servicioUsuario.obtenerEntidad(usuarioId);
        return repositorioPartida.findByUsuarioOrderByFechaInicioDesc(usuario).stream()
                .map(p -> {
                    List<Intento> intentos = repositorioIntento.findByPartidaOrderByOrdenAsc(p);
                    return toDto(p, intentos);
                })
                .collect(Collectors.toList());
    }


    private int calcularFijas(String secreto, String intento) {
        int fijas = 0;
        for (int i = 0; i < 4; i++) {
            if (secreto.charAt(i) == intento.charAt(i)) fijas++;
        }
        return fijas;
    }

    private int calcularPicas(String secreto, String intento) {
        int picas = 0;
        for (int i = 0; i < 4; i++) {
            if (secreto.charAt(i) != intento.charAt(i)) {
                // El dígito está en otra posición
                if (secreto.contains(String.valueOf(intento.charAt(i)))) {
                    picas++;
                }
            }
        }
        return picas;
    }

    private boolean tieneDigitosRepetidos(String numero) {
        return numero.chars().distinct().count() < 4;
    }

    private PartidaDto toDto(Partida p, List<Intento> intentos) {
        UsuarioDto usuarioDto = null;
        if (p.getUsuario() != null) {
            usuarioDto = UsuarioDto.builder()
                    .id(p.getUsuario().getId())
                    .nombre(p.getUsuario().getNombre())
                    .avatar(p.getUsuario().getAvatar())
                    .build();
        }
        List<IntentoDto> intentoDtos = intentos.stream()
                .map(i -> IntentoDto.builder()
                        .id(i.getId())
                        .numero(i.getNumero())
                        .fijas(i.getFijas())
                        .picas(i.getPicas())
                        .orden(i.getOrden())
                        .build())
                .collect(Collectors.toList());

        return PartidaDto.builder()
                .id(p.getId())
                .numeroSecreto(p.getNumeroSecreto())
                .fechaInicio(p.getFechaInicio())
                .fechaFin(p.getFechaFin())
                .intentos(p.getIntentos())
                .terminada(p.getTerminada())
                .usuario(usuarioDto)
                .listaIntentos(intentoDtos)
                .build();
    }


    public static class ResultadoIntento {
        public final PartidaDto partida;
        public final int fijas;
        public final int picas;
        public final boolean gano;
        public final String numeroIngresado;

        public ResultadoIntento(PartidaDto partida, int fijas, int picas, boolean gano, String numeroIngresado) {
            this.partida = partida;
            this.fijas = fijas;
            this.picas = picas;
            this.gano = gano;
            this.numeroIngresado = numeroIngresado;
        }
    }
}
