package league.jardda.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "midia", schema = "jardda_league")
public class Midia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long midiaId;

    private String chave;

    private Long tamanhoBytes;

    private LocalDate dataRegistro;
}