package repository;

import entities.Noleggio;
import entities.Pagamento;
import entities.StatoPagamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface PagamentoRepository extends JpaRepository<Pagamento, Integer> {

    List<Pagamento> findByNoleggio_IdNoleggio(Long idNoleggio);
    boolean existsByNoleggio_IdNoleggioAndStatoIn(Long idNoleggio, Collection<StatoPagamento> stati);
    Pagamento findByid(Long idPagamento);

}
