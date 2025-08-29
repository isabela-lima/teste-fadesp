package com.pagamentos.api.pagamento;

import com.pagamentos.api.pagamento.enums.MetodoPagamento;
import com.pagamentos.api.pagamento.enums.StatusPagamento;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
public class Pagamento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long idPagamento;

    private String cpfCnpj;

    @Enumerated(EnumType.STRING)
    private MetodoPagamento metodoPagamento;

    private String numeroCartao;

    private BigDecimal valor;

    @Setter
    @Enumerated(EnumType.STRING)
    private StatusPagamento status;

    private Boolean ativo = true;

}
