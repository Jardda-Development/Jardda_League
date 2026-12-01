package league.jardda.backend.service;

import league.jardda.backend.DTO.JogadorDTO;
import league.jardda.backend.DTO.JogadorLesaoRequest;
import league.jardda.backend.DTO.PageResponse;
import league.jardda.backend.entity.Jogador;
import league.jardda.backend.exception.NotFoundException;
import league.jardda.backend.repository.JogadorRepository;
import league.jardda.backend.utils.PaginacaoUtils;
import league.jardda.backend.utils.ParameterValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JogadorService {
    private final JogadorRepository jogadorRepository;
    private final ParameterValidator parameterValidator;

    private JogadorDTO toDTO(Jogador jogador) {
        return new JogadorDTO(
                jogador.getJogadorId(),
                jogador.getNomeJogador(),
                jogador.getPaisJogador().getNomePais(),
                jogador.getAniversarioJogador(),
                jogador.getPosicao(),
                jogador.getLesionado(),
                jogador.getVersao()
        );
    }

    public PageResponse<JogadorDTO> listarJogador(String nome, String pais, Long paisId, Pageable pageable) {
        parameterValidator.validarPais(paisId);

        Page<Jogador> jogadores = jogadorRepository.filtrar(nome, pais, paisId,
                PaginacaoUtils.semOrdenacao(pageable));

        if (jogadores.getTotalElements() == 0) {
            throw new NotFoundException("Nenhum jogador encontrado para os filtros informados");
        }
        return PageResponse.de(jogadores.map(this::toDTO));
    }

    public JogadorDTO buscarPorId(Long id) {
        return jogadorRepository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new NotFoundException("Jogador com id " + id + " não encontrado."));
    }

    @Transactional
    public JogadorDTO atualizarLesao(Long id, JogadorLesaoRequest request) {
        if (request.lesionado() == null || request.versao() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Campos 'lesionado' e 'versao' são obrigatórios"
            );
        }

        Jogador jogador = jogadorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Jogador com id " + id + " não encontrado"));

        if (!jogador.getVersao().equals(request.versao())) {
            throw new ObjectOptimisticLockingFailureException(Jogador.class, id);
        }

        jogador.setLesionado(request.lesionado());
        return toDTO(jogadorRepository.saveAndFlush(jogador));
    }
}