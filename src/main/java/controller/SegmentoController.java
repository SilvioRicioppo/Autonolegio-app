package controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import services.SegmentoService;
import support.dto.SegmentoRequestDTO;
import support.dto.SegmentoResponseDTO;

import java.util.List;

@RestController
@RequestMapping("/api/v1/segmenti")
@RequiredArgsConstructor
@Tag(name = "Segmenti")
public class SegmentoController {

    private final SegmentoService segmentoService;

    @Operation(summary = "Elenco segmenti con tariffe (pubblico)")
    @GetMapping
    public List<SegmentoResponseDTO> findAll() {
        return segmentoService.findAll();
    }

    @Operation(summary = "Dettaglio segmento (pubblico)")
    @GetMapping("/{id}")
    public SegmentoResponseDTO findById(@PathVariable Long id) {
        return segmentoService.findById(id);
    }

    @Operation(summary = "Crea segmento (admin)")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SegmentoResponseDTO> create(@Valid @RequestBody SegmentoRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(segmentoService.create(dto));
    }

    @Operation(summary = "Aggiorna segmento (admin)")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public SegmentoResponseDTO update(@PathVariable Long id, @Valid @RequestBody SegmentoRequestDTO dto) {
        return segmentoService.update(id, dto);
    }

    @Operation(summary = "Elimina segmento (admin)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        segmentoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

