package com.support.mapper;

import com.support.dto.PagamentoRequestDTO;
import com.support.dto.PagamentoResponseDTO;
import com.entities.Pagamento;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PagamentoMapper {

    @Mapping(target = "id", source = "idPagamento")
    @Mapping(target = "idNoleggio", source = "noleggio.idNoleggio")
    @Mapping(target = "idFattura", source = "fattura.idFattura") // null se non ancora generata
    PagamentoResponseDTO toResponseDto(Pagamento pagamento);

    // "noleggio" viene impostato manualmente nel Service (caricato dal DB
    // tramite idNoleggio). "importo" viene preso dal Noleggio associato,
    // non dal client. "stato" lo decide l'esito del gateway di pagamento.
    @Mapping(target = "idPagamento", ignore = true)
    @Mapping(target = "noleggio", ignore = true)
    @Mapping(target = "importo", ignore = true)
    @Mapping(target = "stato", ignore = true)
    @Mapping(target = "fattura", ignore = true)
    Pagamento toEntity(PagamentoRequestDTO dto);
}
