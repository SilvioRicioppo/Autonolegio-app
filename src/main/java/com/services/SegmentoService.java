package com.services;

import com.entities.Segmento;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.repository.SegmentoRepository;
import com.support.dto.SegmentoRequestDTO;
import com.support.dto.SegmentoResponseDTO;
import com.support.exception.BusinessException;
import com.support.exception.ResourceNotFoundException;
import com.support.mapper.SegmentoMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SegmentoService {

    private final SegmentoRepository segmentoRepository;
    private final SegmentoMapper segmentoMapper;

    public List<SegmentoResponseDTO> findAll() {
        return segmentoRepository.findAll().stream().map(segmentoMapper::toResponseDto).toList();
    }

    public SegmentoResponseDTO findById(Long id) {
        return segmentoMapper.toResponseDto(getOrThrow(id));
    }

    @Transactional
    public SegmentoResponseDTO create(SegmentoRequestDTO dto) {
        if (segmentoRepository.existsByNome(dto.nome())) {
            throw new BusinessException("Esiste già un segmento con nome " + dto.nome());
        }
        return segmentoMapper.toResponseDto(segmentoRepository.save(segmentoMapper.toEntity(dto)));
    }

    /** Cambiare la tariffa NON altera i noleggi già creati: conservano l'importo calcolato al momento della prenotazione. */
    @Transactional
    public SegmentoResponseDTO update(Long id, SegmentoRequestDTO dto) {
        Segmento segmento = getOrThrow(id);
        if (!segmento.getNome().equals(dto.nome()) && segmentoRepository.existsByNome(dto.nome())) {
            throw new BusinessException("Esiste già un segmento con nome " + dto.nome());
        }
        segmentoMapper.updateEntityFromDto(dto, segmento);
        return segmentoMapper.toResponseDto(segmento);
    }

    @Transactional
    public void delete(Long id) {
        Segmento segmento = getOrThrow(id);
        if (!segmento.getVeicoli().isEmpty()) {
            throw new BusinessException("Impossibile eliminare il segmento: ci sono veicoli associati");
        }
        segmentoRepository.delete(segmento);
    }

    private Segmento getOrThrow(Long id) {
        return segmentoRepository.findById(id).orElseThrow(() -> ResourceNotFoundException.of("Segmento", id));
    }
}
