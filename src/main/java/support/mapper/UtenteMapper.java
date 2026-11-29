package support.mapper;


import support.dto.UtenteResponseDTO;
import support.dto.UtenteSummaryDTO;
import support.dto.UtenteUpdateDTO;
import entities.Utente;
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
