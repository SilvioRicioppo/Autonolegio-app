package services;

import entities.Filiale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import repository.FilialeRepository;
import support.dto.FilialeRequestDTO;
import support.dto.FilialeResponseDTO;
import support.exception.BusinessException;
import support.exception.ResourceNotFoundException;
import support.mapper.FilialeMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FilialeService {

    private final FilialeRepository filialeRepository;
    private final FilialeMapper filialeMapper;

    public List<FilialeResponseDTO> findAll(boolean soloAttive) {
        List<Filiale> filiali = soloAttive ? filialeRepository.findByAttivaTrue() : filialeRepository.findAll();
        return filiali.stream().map(filialeMapper::toResponseDto).toList();
    }

    public FilialeResponseDTO findById(Long id) {
        return filialeMapper.toResponseDto(getOrThrow(id));
    }

    @Transactional
    public FilialeResponseDTO create(FilialeRequestDTO dto) {
        Filiale filiale = filialeMapper.toEntity(dto);
        if (dto.attiva() == null) {
            filiale.setAttiva(true);
        }
        return filialeMapper.toResponseDto(filialeRepository.save(filiale));
    }

    @Transactional
    public FilialeResponseDTO update(Long id, FilialeRequestDTO dto) {
        Filiale filiale = getOrThrow(id);
        filialeMapper.updateEntityFromDto(dto, filiale); // attiva null = invariato
        return filialeMapper.toResponseDto(filiale);
    }

    @Transactional
    public void delete(Long id) {
        Filiale filiale = getOrThrow(id);
        if (!filiale.getVeicoli().isEmpty()
                || !filiale.getNoleggiRitiro().isEmpty()
                || !filiale.getNoleggiConsegna().isEmpty()) {
            throw new BusinessException(
                    "Impossibile eliminare la filiale: ha veicoli o noleggi associati. Disattivala invece.");
        }
        filialeRepository.delete(filiale);
    }

    private Filiale getOrThrow(Long id) {
        return filialeRepository.findById(id).orElseThrow(() -> ResourceNotFoundException.of("Filiale", id));
    }
}
