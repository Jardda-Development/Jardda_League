package league.jardda.backend.service;

import league.jardda.backend.DTO.ClubeTecnicoDTO;
import league.jardda.backend.entity.ClubeTecnico;
import league.jardda.backend.exception.NotFoundException;
import league.jardda.backend.repository.ClubeTecnicoRepository;
import league.jardda.backend.utils.ParameterValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClubeTecnicoService {

    private final ClubeTecnicoRepository clubeTecnicoRepository;
    private final ParameterValidator parameterValidator;

    public List<ClubeTecnicoDTO> listarPorClube(Long clubeId, boolean apenasAtivos) {
        parameterValidator.validarClube(clubeId);
        List<ClubeTecnico> contratos = clubeTecnicoRepository.buscarPorClube(clubeId, apenasAtivos);
        if (contratos.isEmpty()) {
            throw new NotFoundException("Clube com id " + clubeId + " não possui técnicos.");
        }
        return contratos.stream().map(this::toDTO).toList();
    }

    public List<ClubeTecnicoDTO> listarPorTecnico(Long tecnicoId, boolean apenasAtivos) {
        parameterValidator.validarTecnico(tecnicoId);
        List<ClubeTecnico> contratos = clubeTecnicoRepository.buscarPorTecnico(tecnicoId, apenasAtivos);
        if (contratos.isEmpty()) {
            throw new NotFoundException("Técnico com id " + tecnicoId + " não possui contratos.");
        }
        return contratos.stream().map(this::toDTO).toList();
    }

    private ClubeTecnicoDTO toDTO(ClubeTecnico ct) {
        return new ClubeTecnicoDTO(
                ct.getClubeTecnicoId(),
                ct.getClube().getClubeId(),
                ct.getClube().getNomeClube(),
                ct.getTecnico().getTecnicoId(),
                ct.getTecnico().getNomeTecnico(),
                ct.getTipoContratoTecnico(),
                ct.getInicioContratoTecnico(),
                ct.getPrevisaoContratoTecnico(),
                ct.getTerminoContratoTecnico(),
                ct.getValorSalarioTecnico()
        );
    }
}
