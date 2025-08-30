import { MetodoPagamento } from '../models/pagamento.model';

export interface CriarPagamentoDTO {
  cpfCnpj: string;
  metodoPagamento: MetodoPagamento;
  numeroCartao?: string;
  valor: number;
}
