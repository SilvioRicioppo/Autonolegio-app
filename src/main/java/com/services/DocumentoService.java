package com.services;

import com.entities.Documento;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.repository.DocumentoRepository;
import com.security.CurrentUserService;
import com.support.dto.DocumentoRequestDTO;
import com.support.dto.DocumentoResponseDTO;
import com.support.exception.ResourceNotFoundException;
import com.support.mapper.DocumentoMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DocumentoService {

    private final DocumentoRepository documentoRepository;
    private final DocumentoMapper documentoMapper;
    private final CurrentUserService currentUserService;

    @Transactional // getCurrentUtente può creare l'utente al primo accesso
    public List<DocumentoResponseDTO> findMiei() {
        Long idUtente = currentUserService.getCurrentUtente().getIdUtente();
        return documentoRepository.findByUtente_IdUtenteOrderByScadenzaDesc(idUtente).stream()
                .map(documentoMapper::toResponseDto).toList();
    }

    /** Solo admin */
    public List<DocumentoResponseDTO> findByUtente(Long idUtente) {
        return documentoRepository.findByUtente_IdUtenteOrderByScadenzaDesc(idUtente).stream()
                .map(documentoMapper::toResponseDto).toList();
    }

    @Transactional
    public DocumentoResponseDTO create(DocumentoRequestDTO dto) {
        Documento documento = documentoMapper.toEntity(dto);
        documento.setUtente(currentUserService.getCurrentUtente()); // dal JWT, mai dal body
        return documentoMapper.toResponseDto(documentoRepository.save(documento));
    }

    @Transactional
    public DocumentoResponseDTO update(Long id, DocumentoRequestDTO dto) {
        Documento documento = getOrThrow(id);
        currentUserService.assertOwnerOrAdmin(documento.getUtente().getIdUtente());
        documentoMapper.updateEntityFromDto(dto, documento);
        return documentoMapper.toResponseDto(documento);
    }

    @Transactional
    public void delete(Long id) {
        Documento documento = getOrThrow(id);
        currentUserService.assertOwnerOrAdmin(documento.getUtente().getIdUtente());
        documentoRepository.delete(documento);
    }

    private Documento getOrThrow(Long id) {
        return documentoRepository.findById(Math.toIntExact(id)).orElseThrow(() -> ResourceNotFoundException.of("Documento", id));
    }
}
