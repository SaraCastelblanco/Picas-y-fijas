package unilibre.edu.co.Picas_Fijas.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RankingDto {
    private String nombre;
    private String avatar;
    private int intentos;
}