import { StatusPagamento } from '../models/pagamento.model';

export interface AtualizarStatusDTO {
  idPagamento: number;
  novoStatus: StatusPagamento;
}
