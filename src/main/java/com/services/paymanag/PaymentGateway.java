package com.services.paymanag;

import com.entities.MetodoPagamento;
import com.entities.StatoPagamento;

import java.math.BigDecimal;

/** Punto di integrazione con il gateway di pagamento (Stripe, PayPal, ...). */
public interface PaymentGateway {
    StatoPagamento addebita(BigDecimal importo, MetodoPagamento metodo);
}
