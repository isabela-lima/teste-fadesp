package com.pagamentos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import com.pagamentos.api.pagamento.Pagamento;
import com.pagamentos.api.pagamento.PagamentoRepository;
import com.pagamentos.api.pagamento.PagamentoService;
import com.pagamentos.api.pagamento.dtos.AtualizarStatusDTO;
import com.pagamentos.api.pagamento.dtos.CriarPagamentoDTO;
import com.pagamentos.api.pagamento.enums.MetodoPagamento;
import com.pagamentos.api.pagamento.enums.StatusPagamento;

public class PagamentoServiceTest {

  @InjectMocks
  private PagamentoService pagamentoService;

  @Mock
  private PagamentoRepository pagamentoRepository;

  @BeforeEach
  public void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  public void testAdicionarPagamento() {
    CriarPagamentoDTO dto = new CriarPagamentoDTO();
    dto.setCpfCnpj("12345678909");
    dto.setMetodoPagamento(MetodoPagamento.CARTAO_CREDITO);
    dto.setNumeroCartao("4111111111111111");
    dto.setValor(BigDecimal.valueOf(100.0));

    Pagamento pagamentoSalvo = new Pagamento();
    pagamentoSalvo.setId(1L);
    pagamentoSalvo.setCpfCnpj(dto.getCpfCnpj());
    pagamentoSalvo.setMetodoPagamento(dto.getMetodoPagamento());
    pagamentoSalvo.setNumeroCartao(dto.getNumeroCartao());
    pagamentoSalvo.setValor(dto.getValor());
    pagamentoSalvo.setStatus(StatusPagamento.PENDENTE_PROCESSAMENTO);

    when(pagamentoRepository.save(any(Pagamento.class))).thenReturn(pagamentoSalvo);

    Pagamento pagamento = pagamentoService.adicionarPagamento(dto);

    assertNotNull(pagamento);
    assertEquals(dto.getCpfCnpj(), pagamento.getCpfCnpj());
    assertEquals(dto.getMetodoPagamento(), pagamento.getMetodoPagamento());
    assertEquals(dto.getNumeroCartao(), pagamento.getNumeroCartao());
    assertEquals(dto.getValor(), pagamento.getValor());

    verify(pagamentoRepository, times(1)).save(any(Pagamento.class));
  }

@SuppressWarnings("unchecked")
  @Test
  public void testListarPagamentos() {
    Pagamento pagamento1 = new Pagamento();
    pagamento1.setId(1L);
    pagamento1.setCpfCnpj("12345678909");
    pagamento1.setMetodoPagamento(MetodoPagamento.CARTAO_CREDITO);
    pagamento1.setNumeroCartao("4111111111111111");
    pagamento1.setValor(BigDecimal.valueOf(100.0));
    pagamento1.setStatus(StatusPagamento.PENDENTE_PROCESSAMENTO);

    Pagamento pagamento2 = new Pagamento();
    pagamento2.setId(2L);
    pagamento2.setCpfCnpj("98765432100");
    pagamento2.setMetodoPagamento(MetodoPagamento.BOLETO);
    pagamento2.setNumeroCartao(null);
    pagamento2.setValor(BigDecimal.valueOf(200.0));
    pagamento2.setStatus(StatusPagamento.PENDENTE_PROCESSAMENTO);

    List<Pagamento> pagamentos = List.of(pagamento1, pagamento2);
    org.springframework.data.domain.PageImpl<Pagamento> pageResult = new org.springframework.data.domain.PageImpl<>(pagamentos);

    when(pagamentoRepository.findAll(any(Specification.class), any(org.springframework.data.domain.Pageable.class)))
        .thenReturn(pageResult);

    org.springframework.data.domain.Page<Pagamento> resultado = pagamentoService.listar(
        "12345678909", StatusPagamento.PENDENTE_PROCESSAMENTO, null, 
        org.springframework.data.domain.PageRequest.of(0, 10));

    assertNotNull(resultado);
    assertEquals(2, resultado.getContent().size());
    verify(pagamentoRepository, times(1)).findAll(any(Specification.class), any(org.springframework.data.domain.Pageable.class));
  }

  @Test
  public void testInativarPagamento() {
    Pagamento pagamento = new Pagamento();
    pagamento.setId(1L);
    pagamento.setStatus(StatusPagamento.PENDENTE_PROCESSAMENTO);
    pagamento.setAtivo(true);

    when(pagamentoRepository.findById(1L)).thenReturn(java.util.Optional.of(pagamento));

    pagamentoService.inativar(1L);

    assertEquals(false, pagamento.getAtivo());

    verify(pagamentoRepository, times(1)).findById(1L);

    verify(pagamentoRepository, times(1)).save(pagamento);
  }

  @Test
  public void testAtualizarStatus() {
    AtualizarStatusDTO dto = new AtualizarStatusDTO();
    dto.setIdPagamento(1L);
    dto.setNovoStatus(StatusPagamento.PROCESSADO_SUCESSO);

    Pagamento pagamentoExistente = new Pagamento();
    pagamentoExistente.setId(1L);
    pagamentoExistente.setIdPagamento(1L);
    pagamentoExistente.setStatus(StatusPagamento.PENDENTE_PROCESSAMENTO);

    when(pagamentoRepository.findById(1L)).thenReturn(java.util.Optional.of(pagamentoExistente));
    when(pagamentoRepository.save(any(Pagamento.class))).thenReturn(pagamentoExistente);

    Pagamento resultado = pagamentoService.atualizarStatus(dto);

    assertNotNull(resultado);

    assertEquals(dto.getNovoStatus(), resultado.getStatus());

    verify(pagamentoRepository, times(1)).findById(1L);
    verify(pagamentoRepository, times(1)).save(pagamentoExistente);
  }
}
