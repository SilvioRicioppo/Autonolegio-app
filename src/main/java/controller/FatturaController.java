package controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import services.FatturaService;
import support.dto.FatturaRequestDTO;
import support.dto.FatturaResponseDTO;

@RestController
@RequestMapping("/api/v1/fatture")
@RequiredArgsConstructor
@Tag(name = "Fatture")
public class FatturaController {

    private final FatturaService fatturaService;

    @Operation(summary = "Dettaglio fattura (proprietario o admin)")
    @GetMapping("/{id}")
    public FatturaResponseDTO findById(@PathVariable Long id) {
        return fatturaService.findById(id);
    }

    @Operation(summary = "Fattura di un pagamento (proprietario o admin)")
    @GetMapping("/pagamento/{idPagamento}")
    public FatturaResponseDTO findByPagamento(@PathVariable Long idPagamento) {
        return fatturaService.findByPagamento(idPagamento);
    }

    @Operation(summary = "Genera manualmente una fattura (admin) - di norma è automatica")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FatturaResponseDTO> create(@Valid @RequestBody FatturaRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(fatturaService.create(dto));
    }
}

