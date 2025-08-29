package com.pagamentos.api.pagamento.dtos;

import com.pagamentos.api.pagamento.enums.MetodoPagamento;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Setter
@Getter
public class CriarPagamentoDTO {
    private String cpfCnpj;

    private MetodoPagamento metodoPagamento;

    private String numeroCartao;

    private BigDecimal valor;
}
