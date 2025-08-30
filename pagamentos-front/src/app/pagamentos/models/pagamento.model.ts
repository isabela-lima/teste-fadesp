export type MetodoPagamento = 'BOLETO' | 'PIX' | 'CARTAO_CREDITO' | 'CARTAO_DEBITO';

export type StatusPagamento = 'PENDENTE_PROCESSAMENTO' | 'PROCESSADO_SUCESSO' | 'PROCESSADO_FALHA';

export interface Pagamento {
  id: number;
  idPagamento?: number;
  cpfCnpj: string;
  metodoPagamento: MetodoPagamento;
  numeroCartao?: string;
  valor: number;
  status: StatusPagamento;
  ativo: boolean;
}
