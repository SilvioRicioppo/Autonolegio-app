package com.support.mapper;

import com.support.dto.FilialeRequestDTO;
import com.support.dto.FilialeResponseDTO;
import com.entities.Filiale;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface FilialeMapper {

    @Mapping(target = "id", source = "idFiliale")
    @Mapping(target = "numeroVeicoli", expression = "java(filiale.getVeicoli().size())")
    FilialeResponseDTO toResponseDto(Filiale filiale);

    @Mapping(target = "idFiliale", ignore = true)
    @Mapping(target = "veicoli", ignore = true)
    @Mapping(target = "noleggiRitiro", ignore = true)
    @Mapping(target = "noleggiConsegna", ignore = true)
    Filiale toEntity(FilialeRequestDTO dto);

    @Mapping(target = "idFiliale", ignore = true)
    @Mapping(target = "veicoli", ignore = true)
    @Mapping(target = "noleggiRitiro", ignore = true)
    @Mapping(target = "noleggiConsegna", ignore = true)
    void updateEntityFromDto(FilialeRequestDTO dto, @MappingTarget Filiale filiale);
}
