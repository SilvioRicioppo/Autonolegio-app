package com.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.services.FatturaService;
import com.support.dto.FatturaRequestDTO;
import com.support.dto.FatturaResponseDTO;

@RestController
@RequestMapping("/api/v1/fatture")
@RequiredArgsConstructor
@Tag(name = "Fatture")
public class FatturaController {

    private final FatturaService fatturaService;

    @GetMapping("/{id}")
    public FatturaResponseDTO findById(@PathVariable Long id) {
        return fatturaService.findById(id);
    }


    @GetMapping("/pagamento/{idPagamento}")
    public FatturaResponseDTO findByPagamento(@PathVariable Long idPagamento) {
        return fatturaService.findByPagamento(idPagamento);
    }


    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FatturaResponseDTO> create(@Valid @RequestBody FatturaRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(fatturaService.create(dto));
    }
}

