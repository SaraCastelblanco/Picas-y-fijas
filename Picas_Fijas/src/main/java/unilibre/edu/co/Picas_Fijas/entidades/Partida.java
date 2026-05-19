package unilibre.edu.co.Picas_Fijas.entidades;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity(name = "Partida")
@Table(name = "PARTIDAS")
public class Partida implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_PARTIDAS")
    @SequenceGenerator(name = "SEQ_PARTIDAS", sequenceName = "SEQ_PARTIDAS", allocationSize = 1)
    @Column(name = "PAR_ID", nullable = false)
    private Long id;

    @Column(name = "PAR_NUMERO_SECRETO", nullable = false, length = 4)
    private String numeroSecreto;

    @Column(name = "PAR_FECHA_INICIO", nullable = false)
    private LocalDateTime fechaInicio;

    @Column(name = "PAR_FECHA_FIN")
    private LocalDateTime fechaFin;

    @Column(name = "PAR_INTENTOS", nullable = false)
    private Integer intentos;

    @Column(name = "PAR_TERMINADA", nullable = false)
    private Boolean terminada;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USU_ID", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Usuario usuario;

    @OneToMany(mappedBy = "partida", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Intento> listaIntentos;
}
