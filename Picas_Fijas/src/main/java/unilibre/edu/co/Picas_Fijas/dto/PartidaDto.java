package unilibre.edu.co.Picas_Fijas.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PartidaDto {
    private Long id;
    private String numeroSecreto;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private int intentos;
    private boolean terminada;
    private UsuarioDto usuario;
    private List<IntentoDto> listaIntentos;
}