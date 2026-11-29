package controller;

import entities.StatoNoleggio;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import services.NoleggioService;
import support.dto.NoleggioConclusioneDTO;
import support.dto.NoleggioRequestDTO;
import support.dto.NoleggioResponseDTO;
import support.dto.NoleggioSummaryDTO;

import java.util.List;

@RestController
@RequestMapping("/api/v1/noleggi")
@RequiredArgsConstructor
@Tag(name = "Noleggi")
public class NoleggioController {

    private final NoleggioService noleggioService;

    @Operation(summary = "Prenota un veicolo (importo e stato li calcola il server)")
    @PostMapping
    public ResponseEntity<NoleggioResponseDTO> create(@Valid @RequestBody NoleggioRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(noleggioService.create(dto));
    }

    @Operation(summary = "I miei noleggi")
    @GetMapping("/miei")
    public List<NoleggioSummaryDTO> miei() {
        return noleggioService.findMiei();
    }

    @Operation(summary = "Tutti i noleggi, filtrabili per stato (admin)")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<NoleggioSummaryDTO> findAll(@RequestParam(required = false) StatoNoleggio stato) {
        return noleggioService.findAll(stato);
    }

    @Operation(summary = "Dettaglio noleggio (proprietario o admin)")
    @GetMapping("/{id}")
    public NoleggioResponseDTO findById(@PathVariable Long id) {
        return noleggioService.findById(id);
    }

    @Operation(summary = "Annulla un noleggio PRENOTATO (proprietario o admin)")
    @PatchMapping("/{id}/annulla")
    public NoleggioResponseDTO annulla(@PathVariable Long id) {
        return noleggioService.annulla(id);
    }

    @Operation(summary = "Consegna il veicolo: PRENOTATO -> IN_CORSO (admin)")
    @PatchMapping("/{id}/avvia")
    @PreAuthorize("hasRole('ADMIN')")
    public NoleggioResponseDTO avvia(@PathVariable Long id) {
        return noleggioService.avvia(id);
    }

    @Operation(summary = "Riconsegna il veicolo: IN_CORSO -> CONCLUSO (admin)")
    @PatchMapping("/{id}/concludi")
    @PreAuthorize("hasRole('ADMIN')")
    public NoleggioResponseDTO concludi(@PathVariable Long id, @Valid @RequestBody NoleggioConclusioneDTO dto) {
        return noleggioService.concludi(id, dto);
    }
}
