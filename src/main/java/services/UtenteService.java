package services;

import entities.Utente;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import repository.UtenteRepository;
import security.CurrentUserService;
import support.dto.UtenteResponseDTO;
import support.dto.UtenteSummaryDTO;
import support.dto.UtenteUpdateDTO;
import support.exception.BusinessException;
import support.exception.ResourceNotFoundException;
import support.mapper.UtenteMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UtenteService {

    private final UtenteRepository utenteRepository;
    private final UtenteMapper utenteMapper;
    private final CurrentUserService currentUserService;

    /** Profilo del chiamante. Al primo accesso l'utente locale viene creato dal token (JIT provisioning). */
    @Transactional // non readOnly: può dover creare l'utente
    public UtenteResponseDTO getMe() {
        return utenteMapper.toResponseDto(currentUserService.getCurrentUtente());
    }

    @Transactional
    public UtenteResponseDTO updateMe(UtenteUpdateDTO dto) {
        Utente utente = currentUserService.getCurrentUtente();

        if (dto.codiceFiscale() != null) {
            if (utente.getCodiceFiscale() == null) {
                if (utenteRepository.existsByCodiceFiscale(dto.codiceFiscale())) {
                    throw new BusinessException("Codice fiscale già associato a un altro utente");
                }
                utente.setCodiceFiscale(dto.codiceFiscale());
            } else if (!utente.getCodiceFiscale().equals(dto.codiceFiscale())) {
                throw new BusinessException("Il codice fiscale non è modificabile: contatta l'assistenza");
            }
        }

        if (dto.dataNascita() != null) {
            if (utente.getDataNascita() == null) {
                utente.setDataNascita(dto.dataNascita());
            } else if (!utente.getDataNascita().equals(dto.dataNascita())) {
                throw new BusinessException("La data di nascita non è modificabile: contatta l'assistenza");
            }
        }

        utenteMapper.updateEntityFromDto(dto, utente); // solo telefono
        return utenteMapper.toResponseDto(utente);
    }

    // --- solo admin ---

    public List<UtenteSummaryDTO> findAll() {
        return utenteRepository.findAll().stream().map(utenteMapper::toSummaryDto).toList();
    }

    public UtenteResponseDTO findById(Long id) {
        return utenteMapper.toResponseDto(
                utenteRepository.findById(id).orElseThrow(() -> ResourceNotFoundException.of("Utente", id)));
    }
}
