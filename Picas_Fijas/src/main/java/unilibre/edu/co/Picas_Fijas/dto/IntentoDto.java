package unilibre.edu.co.Picas_Fijas.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IntentoDto {
    private Long id;
    private String numero;
    private int fijas;
    private int picas;
    private int orden;
}