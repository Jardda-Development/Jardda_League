package league.jardda.backend.controller;

import league.jardda.backend.DTO.ClubeDTO;
import league.jardda.backend.service.ClubeJogadorService;
import league.jardda.backend.service.ClubeLigaService;
import league.jardda.backend.service.ClubeService;
import league.jardda.backend.service.ClubeTecnicoService;
import league.jardda.backend.service.EstadioService;
import league.jardda.backend.service.PartidaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ClubeController.class)
class ClubeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClubeService clubeService;

    @MockitoBean
    private EstadioService estadioService;

    @MockitoBean
    private PartidaService partidaService;

    @MockitoBean
    private ClubeJogadorService clubeJogadorService;

    @MockitoBean
    private ClubeTecnicoService clubeTecnicoService;

    @MockitoBean
    private ClubeLigaService clubeLigaService;

    @Test
    void buscarPorId_existente_devolve200ComJson() throws Exception {
        ClubeDTO dto = new ClubeDTO(1L, "Botafogo", "João Pessoa", "Brasil", "BRA", "http://exemplo.com/escudos/botafogo.png");
        when(clubeService.buscarPorId(1L)).thenReturn(dto);

        mockMvc.perform(get("/clubes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Botafogo"))
                .andExpect(jsonPath("$.cidade").value("João Pessoa"))
                .andExpect(jsonPath("$.pais").value("Brasil"))
                .andExpect(jsonPath("$.siglaPais").value("BRA"));
    }

    @Test
    void listar_comFiltros_repassaParametrosAoService() throws Exception {
        ClubeDTO dto = new ClubeDTO(2L, "Botafogo", "Rio de Janeiro", "Brasil", "BRA", null);
        when(clubeService.listarClube("bota", "brasil", 2L, 1L)).thenReturn(List.of(dto));

        mockMvc.perform(get("/clubes")
                        .param("nome", "bota")
                        .param("pais", "brasil")
                        .param("cidadeId", "2")
                        .param("paisId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nome").value("Botafogo"));

        verify(clubeService).listarClube("bota", "brasil", 2L, 1L);
    }

    @Test
    void listarEstadiosDoClube_comNome_chamaServiceComIdComoClube() throws Exception {
        mockMvc.perform(get("/clubes/5/estadios").param("nome", "arena"))
                .andExpect(status().isOk());

        verify(estadioService).listarEstadio("arena", null, null, 5L);
    }

    @Test
    void listarElenco_semParametro_usaApenasAtivosFalse() throws Exception {
        mockMvc.perform(get("/clubes/5/elenco"))
                .andExpect(status().isOk());

        verify(clubeJogadorService).listarElenco(5L, false);
    }

    @Test
    void listarElenco_comApenasAtivos_repassaTrue() throws Exception {
        mockMvc.perform(get("/clubes/5/elenco").param("apenasAtivos", "true"))
                .andExpect(status().isOk());

        verify(clubeJogadorService).listarElenco(5L, true);
    }

    @Test
    void listarTecnicosDoClube_comApenasAtivos_repassaIdEFiltro() throws Exception {
        mockMvc.perform(get("/clubes/5/tecnicos").param("apenasAtivos", "true"))
                .andExpect(status().isOk());

        verify(clubeTecnicoService).listarPorClube(5L, true);
    }

    @Test
    void listarLigasDoClube_comApenasAtivos_repassaIdEFiltro() throws Exception {
        mockMvc.perform(get("/clubes/5/ligas").param("apenasAtivos", "true"))
                .andExpect(status().isOk());

        verify(clubeLigaService).listarPorClube(5L, true);
    }

    @Test
    void listarPartidasDoClube_comFiltros_repassaIdEParametros() throws Exception {
        mockMvc.perform(get("/clubes/5/partidas")
                        .param("rodada", "3")
                        .param("ligaId", "4")
                        .param("estadio", "almei")
                        .param("estadioId", "6"))
                .andExpect(status().isOk());

        verify(partidaService).listarPartidasDoClube(eq(5L), eq(3), eq(4L), eq("almei"), eq(6L), any(Pageable.class));
    }
}