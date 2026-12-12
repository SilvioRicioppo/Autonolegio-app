package com.controller;

import com.entities.StatoNoleggio;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.services.NoleggioService;
import com.support.dto.NoleggioConclusioneDTO;
import com.support.dto.NoleggioRequestDTO;
import com.support.dto.NoleggioResponseDTO;
import com.support.dto.NoleggioSummaryDTO;

import java.util.List;

@RestController
@RequestMapping("/api/v1/noleggi")
@RequiredArgsConstructor
@Tag(name = "Noleggi")
public class NoleggioController {

    private final NoleggioService noleggioService;

    @PostMapping
    public ResponseEntity<NoleggioResponseDTO> create(@Valid @RequestBody NoleggioRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(noleggioService.create(dto));
    }

    @GetMapping("/miei")
    public List<NoleggioSummaryDTO> miei() {
        return noleggioService.findMiei();
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<NoleggioSummaryDTO> findAll(@RequestParam(required = false) StatoNoleggio stato) {
        return noleggioService.findAll(stato);
    }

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
