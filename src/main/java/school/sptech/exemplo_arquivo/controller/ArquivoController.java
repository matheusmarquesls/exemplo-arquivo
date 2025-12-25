package school.sptech.exemplo_arquivo.controller;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import school.sptech.exemplo_arquivo.entity.Arquivo;
import school.sptech.exemplo_arquivo.repository.ArquivoRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/arquivos")
public class ArquivoController {

    private final ArquivoRepository arquivoRepository;

    public ArquivoController(ArquivoRepository arquivoRepository) {
        this.arquivoRepository = arquivoRepository;
    }

    @PostMapping
    public ResponseEntity<List<Arquivo>> upload(@RequestParam("files") MultipartFile[] files) {
        List<Arquivo> arquivosSalvos = new ArrayList<>();
        String tempDir = System.getProperty("java.io.tmpdir");

        for (MultipartFile file : files) {
            try {
                String nomeOriginalCompleto = file.getOriginalFilename();
                long tamanho = file.getSize();

                String nomeSemExtensao = "";
                String extensao = "";

                if (nomeOriginalCompleto != null && nomeOriginalCompleto.contains(".")) {
                    int ponto = nomeOriginalCompleto.lastIndexOf('.');
                    nomeSemExtensao = nomeOriginalCompleto.substring(0, ponto);
                    extensao = nomeOriginalCompleto.substring(ponto + 1);
                }

                String nomeAlteradoSemExtensao = nomeSemExtensao + "_" + System.currentTimeMillis();
                Path destino = Paths.get(tempDir, nomeAlteradoSemExtensao + "." + extensao);
                file.transferTo(destino);

                Arquivo arquivo = Arquivo.builder()
                        .tipoArquivo(extensao)
                        .nomeOriginal(nomeSemExtensao)
                        .nomeAlterado(nomeAlteradoSemExtensao)
                        .tamanho(tamanho)
                        .build();

                Arquivo salvo = arquivoRepository.save(arquivo);
                arquivosSalvos.add(salvo);

            } catch (IOException e) {
                return ResponseEntity.status(422).build();
            }
        }

        return ResponseEntity.ok(arquivosSalvos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ByteArrayResource> buscarPorId(@PathVariable Integer id) {
        Optional<Arquivo> arquivoOptional = arquivoRepository.findById(id);

        if (arquivoOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Arquivo arquivo = arquivoOptional.get();
        String tempDir = System.getProperty("java.io.tmpdir");
        Path caminho = Paths.get(tempDir, arquivo.getNomeAlteradoComExtensao());

        if (!Files.exists(caminho)) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).build();
        }

        try {
            ByteArrayResource resource = new ByteArrayResource(Files.readAllBytes(caminho));

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + arquivo.getNomeOriginalComExtensao() + "\"")
                    .contentType(MediaTypeFactory.getMediaType(arquivo.getNomeOriginalComExtensao()).orElse(MediaType.APPLICATION_OCTET_STREAM))
                    .contentLength(arquivo.getTamanho())
                    .body(resource);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
