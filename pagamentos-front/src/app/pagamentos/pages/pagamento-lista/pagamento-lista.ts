import { AfterViewInit, Component, OnInit, ViewChild } from '@angular/core';
import { MatDialog } from '@angular/material/dialog';
import { MatPaginator, PageEvent } from '@angular/material/paginator';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatTableDataSource } from '@angular/material/table';
import { Pagamento, StatusPagamento } from '../../models/pagamento.model';

import { CommonModule } from '@angular/common';
import { MatButtonModule } from '@angular/material/button';
import { MatOptionModule } from '@angular/material/core';
import { MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatPaginatorModule } from '@angular/material/paginator';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBarModule } from '@angular/material/snack-bar';
import { MatTableModule } from '@angular/material/table';
import { PagamentoComponent } from '../../components/pagamento/pagamento';
import { AtualizarStatusDTO } from '../../models/atualizar-status.dto';
import { PagamentoService } from '../../services/pagamento';

@Component({
  selector: 'app-pagamento-lista',
  standalone: true,
  imports: [
    CommonModule,
    MatButtonModule,
    MatDialogModule,
    MatTableModule,
    MatFormFieldModule,
    MatSelectModule,
    MatOptionModule,
    MatInputModule,
    MatIconModule,
    MatPaginatorModule,
    MatSnackBarModule,
    MatProgressSpinnerModule,
  ],
  templateUrl: './pagamento-lista.html',
  styleUrl: './pagamento-lista.css',
})
export class PagamentoListaComponent implements OnInit, AfterViewInit {
  displayedColumns: string[] = ['cpfCnpj', 'metodoPagamento', 'valor', 'status', 'acoes'];
  dataSource = new MatTableDataSource<Pagamento>();
  totalPagamentos = 0;
  currentPageIndex = 0;
  currentPageSize = 5;
  isLoading = false;

  filtroTexto: string = '';
  filtroStatus: StatusPagamento | null = null;

  @ViewChild(MatPaginator) paginator!: MatPaginator;

  constructor(
    public dialog: MatDialog,
    public pagamentoService: PagamentoService,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {}

  ngAfterViewInit() {
    setTimeout(() => {
      this.carregarPagamentos();
    });
  }

  carregarPagamentos(pageIndex?: number, pageSize?: number): void {
    if (this.isLoading) {
      return;
    }

    this.isLoading = true;

    const currentPageIndex = pageIndex !== undefined ? pageIndex : this.paginator?.pageIndex || 0;
    const currentPageSize = pageSize !== undefined ? pageSize : this.paginator?.pageSize || 5;

    const filtros = {
      cpfCnpj: this.filtroTexto || null,
      status: this.filtroStatus,
    };

    this.pagamentoService.listarPagamentos(filtros, currentPageIndex, currentPageSize).subscribe({
      next: (response) => {
        this.dataSource.data = response.content;
        this.totalPagamentos = response.totalElements;

        this.currentPageIndex = currentPageIndex;
        this.currentPageSize = currentPageSize;

        this.isLoading = false;
      },
      error: (err) => {
        this.isLoading = false;
        this.snackBar.open(
          'Falha ao carregar pagamentos. Verifique a conexão com a API.',
          'Fechar',
          {
            duration: 5000,
            panelClass: ['error-snackbar'],
          }
        );
      },
    });
  }

  onPageChange(event: PageEvent): void {
    this.carregarPagamentos(event.pageIndex, event.pageSize);
  }

  aplicarFiltroTexto(event: Event): void {
    const target = event.target as HTMLInputElement;
    this.filtroTexto = target.value;
    this.currentPageIndex = 0;
    this.carregarPagamentos(0, this.currentPageSize);
  }

  aplicarFiltroStatus(status: StatusPagamento | null): void {
    this.filtroStatus = status;
    this.currentPageIndex = 0;
    this.carregarPagamentos(0, this.currentPageSize);
  }

  abrirModalNovoPagamento(): void {
    const dialogRef = this.dialog.open(PagamentoComponent, {
      minWidth: '60vw',
      panelClass: 'custom-dialog-shape',
    });

    dialogRef.afterClosed().subscribe((result) => {
      if (result) {
        this.carregarPagamentos();
      }
    });
  }

  inativarPagamento(pagamento: Pagamento): void {
    if (pagamento.status !== 'PENDENTE_PROCESSAMENTO') {
      this.snackBar.open('Apenas pagamentos pendentes podem ser inativados.', 'Fechar', {
        duration: 3000,
        panelClass: ['error-snackbar'],
      });
      return;
    }

    this.pagamentoService.inativarPagamento(pagamento.id).subscribe({
      next: () => {
        this.snackBar.open('Pagamento inativado com sucesso!', 'Fechar', {
          duration: 3000,
          panelClass: ['success-snackbar'],
        });
        this.carregarPagamentos();
      },
      error: (err) => {
        this.snackBar.open(err.error?.message || 'Erro ao inativar pagamento.', 'Fechar', {
          duration: 3000,
          panelClass: ['error-snackbar'],
        });
      },
    });
  }

  processarPagamento(pagamento: Pagamento): void {
    if (pagamento.status !== 'PENDENTE_PROCESSAMENTO') {
      this.snackBar.open('Apenas pagamentos pendentes podem ser processados.', 'Fechar', {
        duration: 5000,
        panelClass: ['error-snackbar'],
      });
      return;
    }

    const dto: AtualizarStatusDTO = {
      idPagamento: pagamento.id,
      novoStatus: 'PROCESSADO_SUCESSO',
    };

    this.pagamentoService.atualizarStatus(dto).subscribe({
      next: () => {
        this.snackBar.open('Pagamento processado com sucesso.', 'Fechar', {
          duration: 5000,
          panelClass: ['success-snackbar'],
        });
        this.carregarPagamentos();
      },
      error: (err) => {
        this.snackBar.open(err.error?.message || 'Erro ao processar pagamento.', 'Fechar', {
          duration: 5000,
          panelClass: ['error-snackbar'],
        });
      },
    });
  }

  formatarStatus(status: string): string {
    switch (status) {
      case 'PROCESSADO_SUCESSO':
        return 'Processado com sucesso';
      case 'PENDENTE_PROCESSAMENTO':
        return 'Pendente de Processamento';
      case 'PROCESSADO_FALHA':
        return 'Processado com falha';
      default:
        return status;
    }
  }

  formatarMetodoPagamento(metodo: string): string {
    const metodoUpper = metodo ? metodo.toUpperCase() : '';
    switch (metodoUpper) {
      case 'CARTAO_CREDITO':
        return 'Cartão de Crédito';
      case 'CARTAO_DEBITO':
        return 'Cartão de Débito';
      case 'BOLETO':
        return 'Boleto';
      case 'PIX':
        return 'Pix';
      default:
        return metodo;
    }
  }
}
