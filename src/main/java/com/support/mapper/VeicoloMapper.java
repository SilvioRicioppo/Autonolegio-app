package com.support.mapper;

import com.support.dto.VeicoloRequestDTO;
import com.support.dto.VeicoloResponseDTO;
import com.support.dto.VeicoloSummaryDTO;
import com.entities.Veicolo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface VeicoloMapper {

    @Mapping(target = "id", source = "idVeicolo")
    @Mapping(target = "idSegmento", source = "segmento.idSegmento")
    @Mapping(target = "nomeSegmento", source = "segmento.nome")
    @Mapping(target = "tariffaGiornaliera", source = "segmento.tariffa")
    @Mapping(target = "idFiliale", source = "sede.idFiliale")
    @Mapping(target = "nomeFiliale", source = "sede.nome")
    @Mapping(target = "cittaFiliale", source = "sede.citta")
    VeicoloResponseDTO toResponseDto(Veicolo veicolo);

    @Mapping(target = "nomeSegmento", source = "segmento.nome")
    @Mapping(target = "tariffaGiornaliera", source = "segmento.tariffa")
    @Mapping(target = "cittaFiliale", source = "sede.citta")
    VeicoloSummaryDTO toSummaryDto(Veicolo veicolo);

    // idVeicolo, segmento e sede vengono impostati manualmente nel Service
    // (servono i rispettivi entity caricati dal DB, non solo l'id)
    @Mapping(target = "idVeicolo", ignore = true)
    @Mapping(target = "segmento", ignore = true)
    @Mapping(target = "sede", ignore = true)
    @Mapping(target = "noleggi", ignore = true)
    Veicolo toEntity(VeicoloRequestDTO dto);

    @Mapping(target = "idVeicolo", ignore = true)
    @Mapping(target = "segmento", ignore = true)
    @Mapping(target = "sede", ignore = true)
    @Mapping(target = "noleggi", ignore = true)
    void updateEntityFromDto(VeicoloRequestDTO dto, @MappingTarget Veicolo veicolo);
}
