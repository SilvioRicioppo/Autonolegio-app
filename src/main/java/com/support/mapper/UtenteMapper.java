package com.support.mapper;


import com.support.dto.UtenteResponseDTO;
import com.support.dto.UtenteSummaryDTO;
import com.support.dto.UtenteUpdateDTO;
import com.entities.Utente;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UtenteMapper {

    @Mapping(target = "id", source = "idUtente")
    @Mapping(target = "numeroDocumenti", expression = "java(utente.getDocumenti().size())")
    @Mapping(target = "numeroNoleggi", expression = "java(utente.getNoleggi().size())")
    UtenteResponseDTO toResponseDto(Utente utente);

    @Mapping(target = "id", source = "idUtente")
    UtenteSummaryDTO toSummaryDto(Utente utente);

    // Solo il telefono è aggiornabile dall'utente; codice fiscale, nome, cognome,
    // email e data di nascita restano collegati all'identità gestita da Keycloak
    // e non vengono toccati da questo metodo.
    void updateEntityFromDto(UtenteUpdateDTO dto, @MappingTarget Utente utente);
}
