package com.controller;

import com.support.dto.VeicoloRequestDTO;
import com.support.dto.VeicoloResponseDTO;
import com.support.dto.VeicoloSummaryDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.services.VeicoloService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/veicoli")
@RequiredArgsConstructor
public class VeicoloController {

    private final VeicoloService veicoloService;

    @GetMapping
    public ResponseEntity<List<VeicoloSummaryDTO>> findAll() {
        return ResponseEntity.ok(veicoloService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<VeicoloResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(veicoloService.findById(id));
    }


    @GetMapping("/disponibili")
    public ResponseEntity<List<VeicoloSummaryDTO>> findDisponibili(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInizio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFine,
            @RequestParam(required = false) Long idSegmento,
            @RequestParam(required = false) Long idFiliale) {

        return ResponseEntity.ok(
                veicoloService.findDisponibiliPerPeriodo(dataInizio, dataFine, idSegmento, idFiliale));
    }


    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<VeicoloResponseDTO> create(@Valid @RequestBody VeicoloRequestDTO dto) {
        VeicoloResponseDTO creato = veicoloService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creato);
    }


    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<VeicoloResponseDTO> update(
            @PathVariable Long id, @Valid @RequestBody VeicoloRequestDTO dto) {
        return ResponseEntity.ok(veicoloService.update(id, dto));
    }


    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        veicoloService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
