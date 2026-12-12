package com.support.mapper;

import com.support.dto.NoleggioRequestDTO;
import com.support.dto.NoleggioResponseDTO;
import com.support.dto.NoleggioSummaryDTO;
import com.entities.Noleggio;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", uses = PagamentoMapper.class, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface NoleggioMapper {

    @Mapping(target = "id", source = "idNoleggio")
    @Mapping(target = "nomeSedeRitiro", source = "sedeRitiro.nome")
    @Mapping(target = "nomeSedeConsegna", source = "sedeConsegna.nome")
    @Mapping(target = "idVeicolo", source = "veicolo.idVeicolo")
    @Mapping(target = "descrizioneVeicolo",
            expression = "java(noleggio.getVeicolo().getMarca() + \" \" + noleggio.getVeicolo().getModello() " +
                    "+ \" - \" + noleggio.getVeicolo().getTarga())")
    @Mapping(target = "idUtente", source = "utente.idUtente")
    @Mapping(target = "nomeUtente",
            expression = "java(noleggio.getUtente().getNome() + \" \" + noleggio.getUtente().getCognome())")
    @Mapping(target = "pagamenti", source = "pagamenti")
    NoleggioResponseDTO toResponseDto(Noleggio noleggio);

    @Mapping(target = "id", source = "idNoleggio")
    @Mapping(target = "descrizioneVeicolo",
            expression = "java(noleggio.getVeicolo().getMarca() + \" \" + noleggio.getVeicolo().getModello() " +
                    "+ \" - \" + noleggio.getVeicolo().getTarga())")
    NoleggioSummaryDTO toSummaryDto(Noleggio noleggio);

    // veicolo, sedi, utente, importo e stato vengono impostati/calcolati
    // manualmente nel Service (verifica disponibilità, calcolo prezzo,
    // utente ricavato dal JWT: nessuno di questi deve arrivare "as-is" dal client)
    @Mapping(target = "idNoleggio", ignore = true)
    @Mapping(target = "veicolo", ignore = true)
    @Mapping(target = "sedeRitiro", ignore = true)
    @Mapping(target = "sedeConsegna", ignore = true)
    @Mapping(target = "utente", ignore = true)
    @Mapping(target = "importo", ignore = true)
    @Mapping(target = "stato", ignore = true)
    @Mapping(target = "pagamenti", ignore = true)
    Noleggio toEntity(NoleggioRequestDTO dto);
}
