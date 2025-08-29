package com.pagamentos.api.pagamento.dtos;

import com.pagamentos.api.pagamento.enums.StatusPagamento;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AtualizarStatusDTO {
    private Long idPagamento;
    private StatusPagamento novoStatus;
}