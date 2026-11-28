package league.jardda.backend.controller;

import league.jardda.backend.entity.Pais;
import league.jardda.backend.service.CidadeService;
import league.jardda.backend.service.ClubeService;
import league.jardda.backend.service.JogadorService;
import league.jardda.backend.service.LigaService;
import league.jardda.backend.service.PaisService;
import league.jardda.backend.service.TecnicoService;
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

@WebMvcTest(PaisController.class)
class PaisControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PaisService paisService;

    @MockitoBean
    private CidadeService cidadeService;

    @MockitoBean
    private LigaService ligaService;

    @MockitoBean
    private JogadorService jogadorService;

    @MockitoBean
    private ClubeService clubeService;

    @MockitoBean
    private TecnicoService tecnicoService;

    private Pais brasil() {
        return Pais.builder().paisId(1L).nomePais("Brasil").sigla("BRA").build();
    }

    @Test
    void buscarPorId_existente_devolve200ComJson() throws Exception {
        when(paisService.buscarPorId(1L)).thenReturn(brasil());

        mockMvc.perform(get("/paises/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paisId").value(1))
                .andExpect(jsonPath("$.nomePais").value("Brasil"))
                .andExpect(jsonPath("$.sigla").value("BRA"));
    }

    @Test
    void listar_devolveTodosOsPaises() throws Exception {
        when(paisService.listarPais()).thenReturn(List.of(brasil()));

        mockMvc.perform(get("/paises"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nomePais").value("Brasil"));
    }

    @Test
    void listarCidadesDoPais_comNome_chamaServiceComIdComoPais() throws Exception {
        mockMvc.perform(get("/paises/5/cidades").param("nome", "joao"))
                .andExpect(status().isOk());

        verify(cidadeService).listarCidade("joao", null, 5L);
    }

    @Test
    void listarLigasDoPais_comNome_chamaServiceComIdComoPais() throws Exception {
        mockMvc.perform(get("/paises/5/ligas").param("nome", "parai"))
                .andExpect(status().isOk());

        verify(ligaService).listarLiga("parai", null, 5L);
    }

    @Test
    void listarClubesDoPais_comCidade_naoTrocaOsDoisIds() throws Exception {
        mockMvc.perform(get("/paises/5/clubes")
                        .param("nome", "bota")
                        .param("cidadeId", "2"))
                .andExpect(status().isOk());

        verify(clubeService).listarClube("bota", null, 2L, 5L);
    }

    @Test
    void listarJogadoresDoPais_comNome_chamaServiceComIdComoPais() throws Exception {
        mockMvc.perform(get("/paises/5/jogadores").param("nome", "ney"))
                .andExpect(status().isOk());

        verify(jogadorService).listarJogador(eq("ney"), isNull(), eq(5L), any(Pageable.class));
    }

    @Test
    void listarTecnicosDoPais_comNome_chamaServiceComIdComoPais() throws Exception {
        mockMvc.perform(get("/paises/5/tecnicos").param("nome", "tit"))
                .andExpect(status().isOk());

        verify(tecnicoService).listarTecnico(eq("tit"), isNull(), eq(5L), any(Pageable.class));
    }
}