package league.jardda.backend.controller;

import league.jardda.backend.DTO.JogadorDTO;
import league.jardda.backend.DTO.PageResponse;
import league.jardda.backend.service.ClubeJogadorService;
import league.jardda.backend.service.JogadorService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(JogadorController.class)
class JogadorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JogadorService jogadorService;

    @MockitoBean
    private ClubeJogadorService clubeJogadorService;

    private JogadorDTO neymar() {
        return new JogadorDTO(1L, "Neymar", "Brasil", LocalDate.of(1992, 2, 5), "ATC", false, 0L);
    }

    @Test
    void listar_devolvePageResponseNoFormatoCombinado() throws Exception {
        PageResponse<JogadorDTO> resposta = new PageResponse<>(List.of(neymar()), 0, 10, 1, 1);
        when(jogadorService.listarJogador(any(), any(), any(), any())).thenReturn(resposta);

        mockMvc.perform(get("/jogadores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens.length()").value(1))
                .andExpect(jsonPath("$.itens[0].id").value(1))
                .andExpect(jsonPath("$.itens[0].nome").value("Neymar"))
                .andExpect(jsonPath("$.itens[0].pais").value("Brasil"))
                .andExpect(jsonPath("$.itens[0].dataDeNascimento").value("1992-02-05"))
                .andExpect(jsonPath("$.itens[0].posicao").value("ATC"))
                .andExpect(jsonPath("$.itens[0].lesionado").value(false))
                .andExpect(jsonPath("$.pagina").value(0))
                .andExpect(jsonPath("$.tamanho").value(10))
                .andExpect(jsonPath("$.totalElementos").value(1))
                .andExpect(jsonPath("$.totalPaginas").value(1));
    }

    @Test
    void listar_semSize_usaTamanhoPadrao10() throws Exception {
        mockMvc.perform(get("/jogadores"))
                .andExpect(status().isOk());

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(jogadorService).listarJogador(any(), any(), any(), captor.capture());

        assertThat(captor.getValue().getPageSize()).isEqualTo(10);
        assertThat(captor.getValue().getPageNumber()).isZero();
    }

    @Test
    void listar_sizeAcimaDoLimite_reduzPara30() throws Exception {
        mockMvc.perform(get("/jogadores")
                        .param("page", "2")
                        .param("size", "50"))
                .andExpect(status().isOk());

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(jogadorService).listarJogador(any(), any(), any(), captor.capture());

        assertThat(captor.getValue().getPageSize()).isEqualTo(30);
        assertThat(captor.getValue().getPageNumber()).isEqualTo(2);
    }

    @Test
    void buscarPorId_existente_devolve200ComJson() throws Exception {
        when(jogadorService.buscarPorId(1L)).thenReturn(neymar());

        mockMvc.perform(get("/jogadores/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Neymar"))
                .andExpect(jsonPath("$.pais").value("Brasil"))
                .andExpect(jsonPath("$.dataDeNascimento").value("1992-02-05"))
                .andExpect(jsonPath("$.posicao").value("ATC"))
                .andExpect(jsonPath("$.lesionado").value(false));
    }

    @Test
    void listar_comFiltros_repassaParametrosAoService() throws Exception {
        mockMvc.perform(get("/jogadores")
                        .param("nome", "ney")
                        .param("pais", "brasil")
                        .param("paisId", "1"))
                .andExpect(status().isOk());

        verify(jogadorService).listarJogador(eq("ney"), eq("brasil"), eq(1L), any(Pageable.class));
    }

    @Test
    void listarContratos_comApenasAtivos_repassaIdEFiltro() throws Exception {
        mockMvc.perform(get("/jogadores/5/contratos").param("apenasAtivos", "true"))
                .andExpect(status().isOk());

        verify(clubeJogadorService).listarPorJogador(5L, true);
    }

    @Test
    void buscarClubeAtual_repassaIdAoService() throws Exception {
        mockMvc.perform(get("/jogadores/5/clube-atual"))
                .andExpect(status().isOk());

        verify(clubeJogadorService).buscarClubeAtual(5L);
    }
}