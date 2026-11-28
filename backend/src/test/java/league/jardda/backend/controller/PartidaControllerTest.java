package league.jardda.backend.controller;

import league.jardda.backend.DTO.PartidaDTO;
import league.jardda.backend.service.EstatisticaPartidaService;
import league.jardda.backend.service.PartidaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PartidaController.class)
class PartidaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PartidaService partidaService;

    @MockitoBean
    private EstatisticaPartidaService estatisticaPartidaService;

    @Test
    void buscarPorId_existente_devolve200ComJson() throws Exception {
        PartidaDTO dto = new PartidaDTO(1L, 2L, "Botafogo", 3L, "Treze", 4L, "Paraibano",
                5L, "Almeidão", LocalDate.of(2026, 3, 1), 1000, 1);
        when(partidaService.buscarPorId(1L)).thenReturn(dto);

        mockMvc.perform(get("/partidas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.clubeCasaId").value(2))
                .andExpect(jsonPath("$.clubeCasa").value("Botafogo"))
                .andExpect(jsonPath("$.clubeForaId").value(3))
                .andExpect(jsonPath("$.clubeFora").value("Treze"))
                .andExpect(jsonPath("$.ligaId").value(4))
                .andExpect(jsonPath("$.liga").value("Paraibano"))
                .andExpect(jsonPath("$.estadioId").value(5))
                .andExpect(jsonPath("$.estadio").value("Almeidão"))
                .andExpect(jsonPath("$.data").value("2026-03-01"))
                .andExpect(jsonPath("$.publico").value(1000))
                .andExpect(jsonPath("$.rodada").value(1));
    }

    @Test
    void listar_comFiltros_repassaParametrosAoService() throws Exception {
        mockMvc.perform(get("/partidas")
                        .param("clubeCasa", "bota")
                        .param("clubeFora", "treze")
                        .param("rodada", "3")
                        .param("ligaId", "4")
                        .param("estadio", "almei")
                        .param("estadioId", "5"))
                .andExpect(status().isOk());

        verify(partidaService).listarPartida(eq("bota"), eq("treze"), eq(3), eq(4L),
                eq("almei"), eq(5L), any(Pageable.class));
    }

    @Test
    void buscarEstatisticas_repassaIdAoService() throws Exception {
        mockMvc.perform(get("/partidas/5/estatisticas"))
                .andExpect(status().isOk());

        verify(estatisticaPartidaService).buscarPorPartida(5L);
    }
}