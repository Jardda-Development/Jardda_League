package league.jardda.backend.controller;

import league.jardda.backend.DTO.TecnicoDTO;
import league.jardda.backend.service.ClubeTecnicoService;
import league.jardda.backend.service.TecnicoService;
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

@WebMvcTest(TecnicoController.class)
class TecnicoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TecnicoService tecnicoService;

    @MockitoBean
    private ClubeTecnicoService clubeTecnicoService;

    @Test
    void buscarPorId_existente_devolve200ComJson() throws Exception {
        TecnicoDTO dto = new TecnicoDTO(1L, "Tite", LocalDate.of(1961, 5, 25), "Brasil");
        when(tecnicoService.buscarPorId(1L)).thenReturn(dto);

        mockMvc.perform(get("/tecnicos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Tite"))
                .andExpect(jsonPath("$.dataDeNascimento").value("1961-05-25"))
                .andExpect(jsonPath("$.pais").value("Brasil"));
    }

    @Test
    void listar_comFiltros_repassaParametrosAoService() throws Exception {
        mockMvc.perform(get("/tecnicos")
                        .param("nome", "tit")
                        .param("pais", "brasil")
                        .param("paisId", "1"))
                .andExpect(status().isOk());

        verify(tecnicoService).listarTecnico(eq("tit"), eq("brasil"), eq(1L), any(Pageable.class));
    }

    @Test
    void listarContratos_comApenasAtivos_repassaIdEFiltro() throws Exception {
        mockMvc.perform(get("/tecnicos/5/contratos").param("apenasAtivos", "true"))
                .andExpect(status().isOk());

        verify(clubeTecnicoService).listarPorTecnico(5L, true);
    }
}