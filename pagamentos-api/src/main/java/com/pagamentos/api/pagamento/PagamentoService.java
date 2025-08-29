package com.pagamentos.api.pagamento;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pagamentos.api.pagamento.dtos.AtualizarStatusDTO;
import com.pagamentos.api.pagamento.dtos.CriarPagamentoDTO;
import com.pagamentos.api.pagamento.enums.StatusPagamento;

import jakarta.transaction.Transactional;

@Service
public class PagamentoService {
    @Autowired
    private PagamentoRepository pagamentoRepository;

    @Transactional
    public Pagamento adicionarPagamento(CriarPagamentoDTO dto) {
        Pagamento pagamento = new Pagamento();
        pagamento.setCpfCnpj(dto.getCpfCnpj());
        pagamento.setMetodoPagamento(dto.getMetodoPagamento());
        pagamento.setNumeroCartao(dto.getNumeroCartao());
        pagamento.setValor(dto.getValor());
        pagamento.setStatus(StatusPagamento.PENDENTE_PROCESSAMENTO);

        return pagamentoRepository.save(pagamento);
    }

    public Page<Pagamento> listar(String cpfCnpj, StatusPagamento status, String idPagamento, Pageable pageable) {
        Specification<Pagamento> spec = Specification.unrestricted();

        if (cpfCnpj != null && !cpfCnpj.isEmpty()) {
            spec = spec.and(
                    (root, query, criteriaBuilder) -> criteriaBuilder.like(root.get("cpfCnpj"), "%" + cpfCnpj + "%"));
        }

        if (status != null) {
            spec = spec.and((root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("status"), status));
        }

        if (idPagamento != null && !idPagamento.isEmpty()) {
            spec = spec.and((root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("idPagamento"),
                    Long.parseLong(idPagamento)));
        }

        return pagamentoRepository.findAll(spec, pageable);
    }

    @Transactional
    public Pagamento inativar(Long id) {
        Pagamento pagamento = pagamentoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pagamento não encontrado"));

        if (pagamento.getStatus() != StatusPagamento.PENDENTE_PROCESSAMENTO) {
            throw new RuntimeException("Pagamento não pode ser inativado");
        }

        pagamento.setAtivo(false);
        return pagamentoRepository.save(pagamento);
    }

    @Transactional
    public Pagamento atualizarStatus(AtualizarStatusDTO dto) {
        Pagamento pagamento = pagamentoRepository.findById(dto.getIdPagamento())
                .orElseThrow(() -> new RuntimeException("Pagamento não encontrado"));

        if (pagamento.getStatus() == StatusPagamento.PROCESSADO_SUCESSO) {
            throw new RuntimeException("Pagamento com status PROCESSADO_SUCESSO não pode ser alterado.");
        }

        if (pagamento.getStatus() == StatusPagamento.PROCESSADO_FALHA
                && dto.getNovoStatus() == StatusPagamento.PROCESSADO_SUCESSO) {
            throw new RuntimeException("Pagamento com falha não pode ser alterado para sucesso diretamente.");
        }

        pagamento.setStatus(dto.getNovoStatus());
        return pagamentoRepository.save(pagamento);
    }

    @KafkaListener(topics = "pagamentos", groupId = "pagamento_group")
    public void consumirMensagemDeAtualizacao(String mensagem) throws Exception {
        System.out.println("Mensagem recebida do Kafka: " + mensagem);

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            AtualizarStatusDTO dto = objectMapper.readValue(mensagem, AtualizarStatusDTO.class);
            atualizarStatus(dto);
        } catch (Exception e) {
            System.err.println("Erro ao processar mensagem do Kafka: " + e.getMessage());
        }
    }
}