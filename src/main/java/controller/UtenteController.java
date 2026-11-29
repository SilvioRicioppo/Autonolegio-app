package controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import services.UtenteService;
import support.dto.UtenteResponseDTO;
import support.dto.UtenteSummaryDTO;
import support.dto.UtenteUpdateDTO;

import java.util.List;

@RestController
@RequestMapping("/api/v1/utenti")
@RequiredArgsConstructor
@Tag(name = "Utenti")
public class UtenteController {

    private final UtenteService utenteService;

    @Operation(summary = "Il mio profilo (alla prima chiamata crea l'utente locale dal token Keycloak)")
    @GetMapping("/me")
    public UtenteResponseDTO me() {
        return utenteService.getMe();
    }

    @Operation(summary = "Aggiorna il mio profilo (telefono; CF e data di nascita impostabili una sola volta)")
    @PutMapping("/me")
    public UtenteResponseDTO updateMe(@Valid @RequestBody UtenteUpdateDTO dto) {
        return utenteService.updateMe(dto);
    }

    @Operation(summary = "Elenco utenti (admin)")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<UtenteSummaryDTO> findAll() {
        return utenteService.findAll();
    }

    @Operation(summary = "Dettaglio utente (admin)")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UtenteResponseDTO findById(@PathVariable Long id) {
        return utenteService.findById(id);
    }
}
