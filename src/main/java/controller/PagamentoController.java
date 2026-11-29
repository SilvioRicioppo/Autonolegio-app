package controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import services.PagamentoService;
import support.dto.PagamentoRequestDTO;
import support.dto.PagamentoResponseDTO;

import java.util.List;

@RestController
@RequestMapping("/api/v1/pagamenti")
@RequiredArgsConstructor
@Tag(name = "Pagamenti")
public class PagamentoController {

    private final PagamentoService pagamentoService;

    @Operation(summary = "Paga un noleggio (importo preso dal noleggio; se COMPLETATO genera la fattura)")
    @PostMapping
    public ResponseEntity<PagamentoResponseDTO> create(@Valid @RequestBody PagamentoRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pagamentoService.create(dto));
    }

    @Operation(summary = "Dettaglio pagamento (proprietario o admin)")
    @GetMapping("/{id}")
    public PagamentoResponseDTO findById(@PathVariable Long id) {
        return pagamentoService.findById(id);
    }

    @Operation(summary = "Pagamenti di un noleggio (proprietario o admin)")
    @GetMapping("/noleggio/{idNoleggio}")
    public List<PagamentoResponseDTO> findByNoleggio(@PathVariable Long idNoleggio) {
        return pagamentoService.findByNoleggio(idNoleggio);
    }

    @Operation(summary = "Conferma incasso di un pagamento IN_ATTESA (admin)")
    @PatchMapping("/{id}/conferma")
    @PreAuthorize("hasRole('ADMIN')")
    public PagamentoResponseDTO conferma(@PathVariable Long id) {
        return pagamentoService.conferma(id);
    }
}

