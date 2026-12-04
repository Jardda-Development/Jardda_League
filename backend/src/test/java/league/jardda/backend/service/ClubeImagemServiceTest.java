package league.jardda.backend.service;

import league.jardda.backend.entity.Clube;
import league.jardda.backend.entity.ClubeImagem;
import league.jardda.backend.entity.Midia;
import league.jardda.backend.exception.NotFoundException;
import league.jardda.backend.repository.ClubeImagemRepository;
import league.jardda.backend.repository.ClubeRepository;
import league.jardda.backend.repository.MidiaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClubeImagemServiceTest {
    @Mock
    ClubeRepository clubeRepository;
    @Mock
    ClubeImagemRepository clubeImagemRepository;
    @Mock
    MidiaRepository midiaRepository;
    @Mock
    ClubeService clubeService;
    @Mock
    S3Client s3Client;
    @InjectMocks
    ClubeImagemService clubeImagemService;

    private MockMultipartFile arquivo(String tipo) {
        return new MockMultipartFile("arquivo", "escudo", tipo, new byte[]{1, 2, 3});
    }

    @Test
    void recusaTipoNaoPermitido() {
        assertThatThrownBy(() -> clubeImagemService.enviarImagem(10L, arquivo("application/pdf")))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("400");

        verifyNoInteractions(clubeRepository, s3Client);
    }

    @Test
    void naoEnviaAoBucketQuandoClubeNaoExiste() {
        when(clubeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clubeImagemService.enviarImagem(99L, arquivo("image/png")))
                .isInstanceOf(NotFoundException.class);

        verifyNoInteractions(s3Client, midiaRepository);
    }

    @Test
    void enviaAoBucketEDesativaImagemAntiga() {
        ReflectionTestUtils.setField(clubeImagemService, "bucket", "midia");
        ClubeImagem antiga = ClubeImagem.builder().midiaSendoUtilizada(true).build();
        Clube clube = Clube.builder().clubeId(10L).build();
        clube.getImagens().add(antiga);

        when(clubeRepository.findById(10L)).thenReturn(Optional.of(clube));
        when(midiaRepository.save(any(Midia.class))).thenAnswer(chamada -> chamada.getArgument(0));
        when(clubeImagemRepository.save(any(ClubeImagem.class))).thenAnswer(chamada -> chamada.getArgument(0));

        clubeImagemService.enviarImagem(10L, arquivo("image/png"));

        ArgumentCaptor<PutObjectRequest> requisicao = ArgumentCaptor.forClass(PutObjectRequest.class);
        verify(s3Client).putObject(requisicao.capture(), any(RequestBody.class));
        assertThat(requisicao.getValue().bucket()).isEqualTo("midia");
        assertThat(requisicao.getValue().key()).startsWith("escudos/clube-10-").endsWith(".png");
        assertThat(requisicao.getValue().contentType()).isEqualTo("image/png");

        assertThat(antiga.isMidiaSendoUtilizada()).isFalse();
        assertThat(clube.getImagens()).hasSize(2);
        verify(clubeService).buscarPorId(10L);
    }
}