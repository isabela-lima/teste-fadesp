package com.pagamentos.api.pagamento;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pagamentos.api.kafka.KafkaProducerService;
import com.pagamentos.api.pagamento.dtos.AtualizarStatusDTO;
import com.pagamentos.api.pagamento.dtos.CriarPagamentoDTO;
import com.pagamentos.api.pagamento.enums.StatusPagamento;

@RestController
@RequestMapping("/pagamentos")
public class PagamentoController {

    @Autowired
    private PagamentoService pagamentoService;

    @Autowired
    private KafkaProducerService kafkaProducerService;

    @PostMapping
    public Pagamento criarPagamento(@RequestBody CriarPagamentoDTO dto) {
        Pagamento pagamento = pagamentoService.adicionarPagamento(dto);
        kafkaProducerService.enviarMensagemDeAtualizacao("Pagamento criado: " + pagamento.getId());
        return pagamento;
    }

    @GetMapping
    public Page<Pagamento> listarPagamentos(
            @RequestParam(required = false) String cpfCnpj,
            @RequestParam(required = false) StatusPagamento status,
            @RequestParam(required = false) String idPagamento,
            Pageable pageable) {
        return pagamentoService.listar(cpfCnpj, status, idPagamento, pageable);
    }

    @DeleteMapping("/{id}")
    public void inativarPagamento(@PathVariable Long id) {
        pagamentoService.inativar(id);
    }

    @PutMapping("/status")
    public Pagamento atualizarStatus(@RequestBody AtualizarStatusDTO dto) {
        return pagamentoService.atualizarStatus(dto);
    }

    @PostMapping("/simular-processamento")
    public void simularProcessamento(@RequestBody AtualizarStatusDTO dto) throws Exception {
        ObjectMapper objectMapper = new ObjectMapper();
        String mensagem = objectMapper.writeValueAsString(dto);
        kafkaProducerService.enviarMensagemDeAtualizacao(mensagem);
    }

}