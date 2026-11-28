package league.jardda.backend.controller;

import league.jardda.backend.DTO.EstadioDTO;
import league.jardda.backend.service.EstadioService;
import league.jardda.backend.service.PartidaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.data.domain.Pageable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;

@WebMvcTest(EstadioController.class)
class EstadioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EstadioService estadioService;

    @MockitoBean
    private PartidaService partidaService;

    @Test
    void buscarPorId_existente_devolve200ComJson() throws Exception {
        EstadioDTO dto = new EstadioDTO(1L, "Almeidão", "João Pessoa", 3L, "Botafogo");
        when(estadioService.buscarPorId(1L)).thenReturn(dto);

        mockMvc.perform(get("/estadios/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Almeidão"))
                .andExpect(jsonPath("$.cidade").value("João Pessoa"))
                .andExpect(jsonPath("$.clubeId").value(3))
                .andExpect(jsonPath("$.clubeNome").value("Botafogo"));
    }

    @Test
    void listar_comFiltros_repassaParametrosAoService() throws Exception {
        EstadioDTO dto = new EstadioDTO(1L, "Almeidão", "João Pessoa", 3L, "Botafogo");
        when(estadioService.listarEstadio("almei", "bota", 2L, 3L)).thenReturn(List.of(dto));

        mockMvc.perform(get("/estadios")
                        .param("nome", "almei")
                        .param("clube", "bota")
                        .param("cidadeId", "2")
                        .param("clubeId", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nome").value("Almeidão"));

        verify(estadioService).listarEstadio("almei", "bota", 2L, 3L);
    }

    @Test
    void listarPartidasDoEstadio_comFiltros_chamaServiceComIdComoEstadio() throws Exception {
        mockMvc.perform(get("/estadios/5/partidas")
                        .param("clubeCasa", "bota")
                        .param("clubeFora", "treze")
                        .param("rodada", "3")
                        .param("ligaId", "4"))
                .andExpect(status().isOk());

        verify(partidaService).listarPartida(eq("bota"), eq("treze"), eq(3), eq(4L),
                isNull(), eq(5L), any(Pageable.class));
    }
}