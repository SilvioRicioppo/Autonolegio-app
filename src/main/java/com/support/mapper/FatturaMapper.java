package com.support.mapper;

import com.support.dto.FatturaRequestDTO;
import com.support.dto.FatturaResponseDTO;
import com.entities.Fattura;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface FatturaMapper {

    @Mapping(target = "id", source = "idFattura")
    @Mapping(target = "idPagamento", source = "pagamento.idPagamento")
    @Mapping(target = "importoPagamento", source = "pagamento.importo")
    FatturaResponseDTO toResponseDto(Fattura fattura);

    // "pagamento" viene impostato manualmente nel Service (caricato dal DB
    // tramite idPagamento, con verifica che non abbia già una fattura associata)
    @Mapping(target = "idFattura", ignore = true)
    @Mapping(target = "pagamento", ignore = true)
    Fattura toEntity(FatturaRequestDTO dto);
}
