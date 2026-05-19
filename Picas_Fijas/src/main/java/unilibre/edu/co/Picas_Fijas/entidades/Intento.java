package unilibre.edu.co.Picas_Fijas.entidades;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity(name = "Intento")
@Table(name = "INTENTOS")
public class Intento implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_INTENTOS")
    @SequenceGenerator(name = "SEQ_INTENTOS", sequenceName = "SEQ_INTENTOS", allocationSize = 1)
    @Column(name = "INT_ID", nullable = false)
    private Long id;

    @Column(name = "INT_NUMERO", nullable = false, length = 4)
    private String numero;  // 4 dígitos ingresados

    @Column(name = "INT_FIJAS", nullable = false)
    private Integer fijas;

    @Column(name = "INT_PICAS", nullable = false)
    private Integer picas;

    @Column(name = "INT_ORDEN", nullable = false)
    private Integer orden;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PAR_ID", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Partida partida;
}
