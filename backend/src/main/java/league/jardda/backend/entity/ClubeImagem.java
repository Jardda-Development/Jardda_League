package league.jardda.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "clube_imagem", schema = "jardda_league")
public class ClubeImagem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long clubeImagemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clube_id")
    private Clube clube;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "midia_id")
    private Midia midia;

    private boolean midiaSendoUtilizada;
}