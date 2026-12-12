package com.services;


import com.entities.Noleggio;
import com.entities.Pagamento;
import com.entities.StatoNoleggio;
import com.entities.StatoPagamento;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.repository.NoleggioRepository;
import com.repository.PagamentoRepository;
import com.security.CurrentUserService;
import com.services.paymanag.PagamentoCompletatoEvent;
import com.services.paymanag.PaymentGateway;
import com.support.dto.PagamentoRequestDTO;
import com.support.dto.PagamentoResponseDTO;
import com.support.exception.BusinessException;
import com.support.exception.ResourceNotFoundException;
import com.support.mapper.PagamentoMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final NoleggioRepository noleggioRepository;
    private final PagamentoMapper pagamentoMapper;
    private final PaymentGateway paymentGateway;
    private final CurrentUserService currentUserService;
    private final ApplicationEventPublisher eventPublisher;

    public PagamentoResponseDTO findById(Long id) {
        Pagamento pagamento = getOrThrow(id);
        currentUserService.assertOwnerOrAdmin(pagamento.getNoleggio().getUtente().getIdUtente());
        return pagamentoMapper.toResponseDto(pagamento);
    }

    public List<PagamentoResponseDTO> findByNoleggio(Long idNoleggio) {
        Noleggio noleggio = noleggioRepository.findById(idNoleggio)
                .orElseThrow(() -> ResourceNotFoundException.of("Noleggio", idNoleggio));
        currentUserService.assertOwnerOrAdmin(noleggio.getUtente().getIdUtente());
        return pagamentoRepository.findByNoleggio_IdNoleggio(idNoleggio).stream()
                .map(pagamentoMapper::toResponseDto).toList();
    }

    @Transactional
    public PagamentoResponseDTO create(PagamentoRequestDTO dto) {
        Noleggio noleggio = noleggioRepository.findById(dto.idNoleggio())
                .orElseThrow(() -> ResourceNotFoundException.of("Noleggio", dto.idNoleggio()));
        currentUserService.assertOwnerOrAdmin(noleggio.getUtente().getIdUtente());

        if (noleggio.getStato() != StatoNoleggio.PRENOTATO && noleggio.getStato() != StatoNoleggio.IN_CORSO) {
            throw new BusinessException("Il noleggio non è pagabile nello stato " + noleggio.getStato());
        }
        if (pagamentoRepository.existsByNoleggio_IdNoleggioAndStatoIn(
                noleggio.getIdNoleggio(), List.of(StatoPagamento.COMPLETATO, StatoPagamento.IN_ATTESA))) {
            throw new BusinessException("Esiste già un pagamento in attesa o completato per questo noleggio");
        }

        Pagamento pagamento = pagamentoMapper.toEntity(dto);
        pagamento.setNoleggio(noleggio);
        pagamento.setImporto(noleggio.getImporto());   // l'importo lo decide il server, non il client
        pagamento.setStato(paymentGateway.addebita(noleggio.getImporto(), dto.metodo()));
        pagamento = pagamentoRepository.save(pagamento);

        if (pagamento.getStato() == StatoPagamento.COMPLETATO) {
            eventPublisher.publishEvent(new PagamentoCompletatoEvent(pagamento.getIdPagamento()));
        }
        return pagamentoMapper.toResponseDto(pagamento);
    }

    /** Admin: conferma l'incasso di un pagamento IN_ATTESA (bonifico ricevuto, contanti incassati). */
    @Transactional
    public PagamentoResponseDTO conferma(Long id) {
        Pagamento pagamento = getOrThrow(id);
        if (pagamento.getStato() != StatoPagamento.IN_ATTESA) {
            throw new BusinessException("Si può confermare solo un pagamento IN_ATTESA");
        }
        pagamento.setStato(StatoPagamento.COMPLETATO);
        eventPublisher.publishEvent(new PagamentoCompletatoEvent(pagamento.getIdPagamento()));
        return pagamentoMapper.toResponseDto(pagamento);
    }

    private Pagamento getOrThrow(Long id) {
        return pagamentoRepository.findById(Math.toIntExact(id)).orElseThrow(() -> ResourceNotFoundException.of("Pagamento", id));
    }
}

