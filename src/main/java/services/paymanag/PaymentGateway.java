package services.paymanag;

import entities.MetodoPagamento;
import entities.StatoPagamento;

import java.math.BigDecimal;

/** Punto di integrazione con il gateway di pagamento (Stripe, PayPal, ...). */
public interface PaymentGateway {
    StatoPagamento addebita(BigDecimal importo, MetodoPagamento metodo);
}
