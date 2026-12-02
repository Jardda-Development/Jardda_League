package league.jardda.backend.controller;

import league.jardda.backend.DTO.ClubeDTO;
import league.jardda.backend.service.ClubeImagemService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
public class ClubeImagemController {
    private final ClubeImagemService clubeImagemService;

    @PostMapping(value = "/clubes/{id}/imagem", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ClubeDTO> enviarImagem(
            @PathVariable Long id,
            @RequestPart("arquivo") MultipartFile arquivo
    ) {
        return ResponseEntity.ok(clubeImagemService.enviarImagem(id, arquivo));
    }
}