package com.google.genai.Financas.Controller;

import com.google.genai.Financas.Principal.LeitorExtrato;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

@RestController
@CrossOrigin("*")
@RequestMapping("/extratos")
public class ExtratoController {

    private static final String UPLOAD_DIR = "uploads/";

    @PostMapping("/upload")
    public ResponseEntity<String> uploadExtrato(MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                return ResponseEntity.badRequest().body("Nenhum arquivo foi selecionado. O parâmetro 'file' é obrigatório.");
            }

            // Verifica se o arquivo é um PDF
            String contentType = file.getContentType();
            if (contentType == null || !contentType.toLowerCase().contains("pdf")) {
                return ResponseEntity.badRequest().body("Apenas arquivos PDF são permitidos. Tipo recebido: " + (contentType != null ? contentType : "desconhecido"));
            }

            // Processa o PDF diretamente do upload sem salvar no disco
            LeitorExtrato leitorExtrato = new LeitorExtrato();

            // Lê o PDF diretamente do InputStream do multipart
            String resultadoIA = leitorExtrato.processarExtrato(file.getInputStream());

            return ResponseEntity.ok(resultadoIA);
        } catch (IOException e) {
            return ResponseEntity.status(500).body("Erro ao processar o arquivo: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(400).body("Erro no processamento: " + e.getMessage());
        }
    }

    @GetMapping("/download/{fileName}")
    public ResponseEntity<Resource> downloadExtrato(@PathVariable String fileName) {
        try {
            // Sanitiza o nome do arquivo para prevenir ataques de traversão de caminho
            fileName = sanitizeFileName(fileName);
            Path filePath = Paths.get(UPLOAD_DIR).resolve(fileName);

            // Verifica se o caminho do arquivo está dentro do diretório permitido
            Path uploadDir = Paths.get(UPLOAD_DIR).normalize();
            Path normalizedPath = filePath.normalize();

            if (!normalizedPath.toString().startsWith(uploadDir.toString())) {
                return ResponseEntity.badRequest().build();
            }

            if (!Files.exists(normalizedPath)) {
                return ResponseEntity.notFound().build();
            }

            ByteArrayResource resource = new ByteArrayResource(Files.readAllBytes(normalizedPath));
            String contentType = Files.probeContentType(normalizedPath);

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/lista")
    public ResponseEntity<List<String>> listarExtratos() {
        try {
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                return ResponseEntity.ok(java.util.Collections.emptyList());
            }

            List<String> files = java.util.stream.Stream
                    .of(uploadPath.toFile().listFiles())
                    .filter(file -> file.isFile() && file.getName().toLowerCase().endsWith(".pdf"))
                    .map(file -> file.getName())
                    .collect(java.util.stream.Collectors.toList());

            return ResponseEntity.ok(files);
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @DeleteMapping("/{fileName}")
    public ResponseEntity<String> deletarExtrato(@PathVariable String fileName) {
        try {
            fileName = sanitizeFileName(fileName);
            Path filePath = Paths.get(UPLOAD_DIR).resolve(fileName);

            // Verifica se o caminho do arquivo está dentro do diretório permitido
            Path uploadDir = Paths.get(UPLOAD_DIR).normalize();
            Path normalizedPath = filePath.normalize();

            if (!normalizedPath.toString().startsWith(uploadDir.toString())) {
                return ResponseEntity.badRequest().body("Nome de arquivo inválido.");
            }

            if (Files.exists(normalizedPath)) {
                Files.delete(normalizedPath);
                return ResponseEntity.ok("Arquivo deletado com sucesso.");
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Erro ao deletar o arquivo: " + e.getMessage());
        }
    }

    private String sanitizeFileName(String fileName) {
        // Remove caracteres potencialmente perigosos
        if (fileName == null) {
            return "arquivo.pdf";
        }
        // Remove qualquer caminho e mantém apenas o nome do arquivo
        fileName = Paths.get(fileName).getFileName().toString();
        // Remove caracteres especiais que poderiam ser usados para ataques
        fileName = fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
        // Garante extensão .pdf
        if (!fileName.toLowerCase().endsWith(".pdf")) {
            fileName += ".pdf";
        }
        return fileName;
    }
}