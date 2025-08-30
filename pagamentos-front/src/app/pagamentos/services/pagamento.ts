import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AtualizarStatusDTO } from '../models/atualizar-status.dto';
import { CriarPagamentoDTO } from '../models/criar-pagamento.dto';
import { Pagamento } from '../models/pagamento.model';

export interface PaginatedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

@Injectable({
  providedIn: 'root',
})
export class PagamentoService {
  private apiUrl = `${environment.apiUrl}/pagamentos`;

  constructor(private http: HttpClient) {}

  listarPagamentos(
    filtros?: any,
    page: number = 0,
    size: number = 10
  ): Observable<PaginatedResponse<Pagamento>> {
    let params = new HttpParams().set('page', page.toString()).set('size', size.toString());

    if (filtros) {
      if (filtros.cpfCnpj) {
        params = params.append('cpfCnpj', filtros.cpfCnpj);
      }
      if (filtros.status) {
        params = params.append('status', filtros.status);
      }
    }

    return this.http.get<PaginatedResponse<Pagamento>>(this.apiUrl, { params });
  }

  adicionarPagamento(pagamento: CriarPagamentoDTO): Observable<Pagamento> {
    return this.http.post<Pagamento>(this.apiUrl, pagamento);
  }

  inativarPagamento(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  atualizarStatus(dto: AtualizarStatusDTO): Observable<Pagamento> {
    return this.http.put<Pagamento>(`${this.apiUrl}/status`, dto);
  }
}
