package controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import services.DocumentoService;
import support.dto.DocumentoRequestDTO;
import support.dto.DocumentoResponseDTO;

import java.util.List;

@RestController
@RequestMapping("/api/v1/documenti")
@RequiredArgsConstructor
@Tag(name = "Documenti")
public class DocumentoController {

    private final DocumentoService documentoService;

    @Operation(summary = "I miei documenti")
    @GetMapping
    public List<DocumentoResponseDTO> findMiei() {
        return documentoService.findMiei();
    }

    @Operation(summary = "Documenti di un utente (admin)")
    @GetMapping("/utente/{idUtente}")
    @PreAuthorize("hasRole('ADMIN')")
    public List<DocumentoResponseDTO> findByUtente(@PathVariable Long idUtente) {
        return documentoService.findByUtente(idUtente);
    }

    @Operation(summary = "Aggiungi un documento al mio profilo")
    @PostMapping
    public ResponseEntity<DocumentoResponseDTO> create(@Valid @RequestBody DocumentoRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(documentoService.create(dto));
    }

    @Operation(summary = "Modifica un mio documento")
    @PutMapping("/{id}")
    public DocumentoResponseDTO update(@PathVariable Long id, @Valid @RequestBody DocumentoRequestDTO dto) {
        return documentoService.update(id, dto);
    }

    @Operation(summary = "Elimina un mio documento")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        documentoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
