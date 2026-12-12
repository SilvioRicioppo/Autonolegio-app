package com.support.mapper;

import com.support.dto.SegmentoRequestDTO;
import com.support.dto.SegmentoResponseDTO;
import com.entities.Segmento;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SegmentoMapper {

    @Mapping(target = "id", source = "idSegmento")
    SegmentoResponseDTO toResponseDto(Segmento segmento);

    @Mapping(target = "idSegmento", ignore = true)
    @Mapping(target = "veicoli", ignore = true)
    Segmento toEntity(SegmentoRequestDTO dto);

    @Mapping(target = "idSegmento", ignore = true)
    @Mapping(target = "veicoli", ignore = true)
    void updateEntityFromDto(SegmentoRequestDTO dto, @MappingTarget Segmento segmento);
}
