package league.jardda.backend.service;

import league.jardda.backend.DTO.ClubeDTO;
import league.jardda.backend.entity.Clube;
import league.jardda.backend.entity.ClubeImagem;
import league.jardda.backend.entity.Midia;
import league.jardda.backend.exception.NotFoundException;
import league.jardda.backend.repository.ClubeImagemRepository;
import league.jardda.backend.repository.ClubeRepository;
import league.jardda.backend.repository.MidiaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClubeImagemService {
    private static final Map<String, String> EXTENSOES = Map.of(
            "image/png", "png",
            "image/jpeg", "jpg",
            "image/webp", "webp"
    );

    private final ClubeRepository clubeRepository;
    private final ClubeImagemRepository clubeImagemRepository;
    private final MidiaRepository midiaRepository;
    private final ClubeService clubeService;
    private final S3Client s3Client;

    @Value("${s3.bucket}")
    private String bucket;

    @Transactional
    public ClubeDTO enviarImagem(Long clubeId, MultipartFile arquivo) {
        String tipo = arquivo.getContentType();
        if (arquivo.isEmpty() || tipo == null || !EXTENSOES.containsKey(tipo)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Envie uma imagem PNG, JPEG ou WEBP.");
        }

        Clube clube = clubeRepository.findById(clubeId)
                .orElseThrow(() -> new NotFoundException("Clube com id " + clubeId + " não encontrado."));

        String chave = "escudos/clube-" + clubeId + "-" + UUID.randomUUID() + "." + EXTENSOES.get(tipo);
        enviarAoBucket(chave, tipo, arquivo);

        clube.getImagens().forEach(imagem -> imagem.setMidiaSendoUtilizada(false));
        clubeImagemRepository.flush();

        Midia midia = midiaRepository.save(Midia.builder()
                .chave(chave)
                .tamanhoBytes(arquivo.getSize())
                .dataRegistro(LocalDate.now())
                .build());

        ClubeImagem nova = clubeImagemRepository.save(ClubeImagem.builder()
                .clube(clube)
                .midia(midia)
                .midiaSendoUtilizada(true)
                .build());
        clube.getImagens().add(nova);

        return clubeService.buscarPorId(clubeId);
    }

    private void enviarAoBucket(String chave, String tipo, MultipartFile arquivo) {
        PutObjectRequest requisicao = PutObjectRequest.builder()
                .bucket(bucket)
                .key(chave)
                .contentType(tipo)
                .build();
        try {
            s3Client.putObject(requisicao, RequestBody.fromBytes(arquivo.getBytes()));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}