package controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import services.FilialeService;
import support.dto.FilialeRequestDTO;
import support.dto.FilialeResponseDTO;

import java.util.List;

@RestController
@RequestMapping("/api/v1/filiali")
@RequiredArgsConstructor
@Tag(name = "Filiali")
public class FilialeController {

    private final FilialeService filialeService;

    @Operation(summary = "Elenco filiali (pubblico)")
    @GetMapping
    public List<FilialeResponseDTO> findAll(@RequestParam(defaultValue = "false") boolean soloAttive) {
        return filialeService.findAll(soloAttive);
    }

    @Operation(summary = "Dettaglio filiale (pubblico)")
    @GetMapping("/{id}")
    public FilialeResponseDTO findById(@PathVariable Long id) {
        return filialeService.findById(id);
    }

    @Operation(summary = "Crea filiale (admin)")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FilialeResponseDTO> create(@Valid @RequestBody FilialeRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(filialeService.create(dto));
    }

    @Operation(summary = "Aggiorna filiale (admin)")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public FilialeResponseDTO update(@PathVariable Long id, @Valid @RequestBody FilialeRequestDTO dto) {
        return filialeService.update(id, dto);
    }

    @Operation(summary = "Elimina filiale (admin)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        filialeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
