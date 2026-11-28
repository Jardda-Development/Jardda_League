package league.jardda.backend.controller;

import league.jardda.backend.DTO.LigaDTO;
import league.jardda.backend.service.ClubeLigaService;
import league.jardda.backend.service.LigaService;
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

@WebMvcTest(LigaController.class)
class LigaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LigaService ligaService;

    @MockitoBean
    private PartidaService partidaService;

    @MockitoBean
    private ClubeLigaService clubeLigaService;

    @Test
    void buscarPorId_existente_devolve200ComJson() throws Exception {
        LigaDTO dto = new LigaDTO(1L, "Paraibano", "Brasil", "pontos_corridos", "estadual");
        when(ligaService.buscarPorId(1L)).thenReturn(dto);

        mockMvc.perform(get("/ligas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Paraibano"))
                .andExpect(jsonPath("$.pais").value("Brasil"))
                .andExpect(jsonPath("$.estilo").value("pontos_corridos"))
                .andExpect(jsonPath("$.categoria").value("estadual"));
    }

    @Test
    void listar_comFiltros_repassaParametrosAoService() throws Exception {
        LigaDTO dto = new LigaDTO(1L, "Paraibano", "Brasil", "pontos_corridos", "estadual");
        when(ligaService.listarLiga("parai", "brasil", 1L)).thenReturn(List.of(dto));

        mockMvc.perform(get("/ligas")
                        .param("nome", "parai")
                        .param("pais", "brasil")
                        .param("paisId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nome").value("Paraibano"));

        verify(ligaService).listarLiga("parai", "brasil", 1L);
    }

    @Test
    void listarClubesDaLiga_comApenasAtivos_repassaIdEFiltro() throws Exception {
        mockMvc.perform(get("/ligas/5/clubes").param("apenasAtivos", "true"))
                .andExpect(status().isOk());

        verify(clubeLigaService).listarPorLiga(5L, true);
    }

    @Test
    void listarPartidasDaLiga_comFiltros_chamaServiceComIdComoLiga() throws Exception {
        mockMvc.perform(get("/ligas/5/partidas")
                        .param("clubeCasa", "bota")
                        .param("clubeFora", "treze")
                        .param("rodada", "3")
                        .param("estadio", "almei")
                        .param("estadioId", "6"))
                .andExpect(status().isOk());

        verify(partidaService).listarPartida(eq("bota"), eq("treze"), eq(3), eq(5L),
                eq("almei"), eq(6L), any(Pageable.class));
    }
}