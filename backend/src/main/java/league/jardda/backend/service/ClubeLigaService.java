package league.jardda.backend.service;

import league.jardda.backend.DTO.ClubeLigaDTO;
import league.jardda.backend.entity.ClubeLiga;
import league.jardda.backend.exception.NotFoundException;
import league.jardda.backend.repository.ClubeLigaRepository;
import league.jardda.backend.utils.ParameterValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ClubeLigaService {
    private final ClubeLigaRepository clubeLigaRepository;
    private final ParameterValidator parameterValidator;

    private final StringRedisTemplate redis;
    private final JsonMapper jsonMapper;
    private static final Duration TTL_CACHE = Duration.ofMinutes(10);

    private void salvarNoCache(String chave, List<ClubeLigaDTO> resultado) {
        try {
            redis.opsForValue().set(chave, jsonMapper.writeValueAsString(resultado), TTL_CACHE);
        } catch (DataAccessException | JacksonException e) {
            log.warn("Falha ao salvar no cache {}: {}", chave, e.getMessage());
        }
    }

    private List<ClubeLigaDTO> lerDoCache(String chave) {
        try {
            String emCache = redis.opsForValue().get(chave);
            if (emCache == null) {
                return null;
            }
            return jsonMapper.readValue(emCache, new TypeReference<List<ClubeLigaDTO>>() {});
        } catch (DataAccessException | JacksonException e) {
            log.warn("Falha ao ler o cache {}: {}", chave, e.getMessage());
            return null;
        }
    }

    public List<ClubeLigaDTO> listarPorClube(Long clubeId, boolean apenasAtivos) {
        parameterValidator.validarClube(clubeId);
        List<ClubeLiga> vinculos = clubeLigaRepository.buscarPorClube(clubeId, apenasAtivos);
        if (vinculos.isEmpty()) {
            throw new NotFoundException("Clube com id " + clubeId + " não possui ligas.");
        }
        return vinculos.stream().map(this::toDTO).toList();
    }

    public List<ClubeLigaDTO> listarPorLiga(Long ligaId, boolean apenasAtivos) {
        String chave = "liga:" + ligaId + ":clubes:ativos:" + apenasAtivos;

        List<ClubeLigaDTO> emCache = lerDoCache(chave);
        if (emCache != null) {
            log.info("Cache HIT: {}", chave);
            return emCache;
        }
        log.info("Cache MISS: {}", chave);

        parameterValidator.validarLiga(ligaId);
        List<ClubeLiga> vinculos = clubeLigaRepository.buscarPorLiga(ligaId, apenasAtivos);
        if (vinculos.isEmpty()) {
            throw new NotFoundException("Liga com id " + ligaId + " não possui clubes.");
        }

        List<ClubeLigaDTO> resultado = vinculos.stream().map(this::toDTO).toList();
        salvarNoCache(chave, resultado);
        return resultado;
    }

    private ClubeLigaDTO toDTO(ClubeLiga cl) {
        return new ClubeLigaDTO(
                cl.getClubeLigaId(),
                cl.getClube().getClubeId(),
                cl.getClube().getNomeClube(),
                cl.getLiga().getLigaId(),
                cl.getLiga().getNomeLiga(),
                cl.getPeriodoEntrada(),
                cl.getPeriodoSaida()
        );
    }
}
