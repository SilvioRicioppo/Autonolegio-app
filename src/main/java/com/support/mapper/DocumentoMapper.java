package com.support.mapper;

import com.support.dto.DocumentoRequestDTO;
import com.support.dto.DocumentoResponseDTO;
import com.entities.Documento;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface DocumentoMapper {

    @Mapping(target = "id", source = "idDocumento")
    @Mapping(target = "scaduto", expression = "java(documento.getScadenza().isBefore(java.time.LocalDate.now()))")
    DocumentoResponseDTO toResponseDto(Documento documento);

    // "utente" viene impostato manualmente nel Service (va caricato dal DB
    // in base al keycloakId ricavato dal JWT, non arriva nel body della request)
    @Mapping(target = "idDocumento", ignore = true)
    @Mapping(target = "utente", ignore = true)
    Documento toEntity(DocumentoRequestDTO dto);

    @Mapping(target = "idDocumento", ignore = true)
    @Mapping(target = "utente", ignore = true)
    void updateEntityFromDto(DocumentoRequestDTO dto, @MappingTarget Documento documento);
}
