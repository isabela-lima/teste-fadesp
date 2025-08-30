import { CommonModule } from '@angular/common';
import { Component, OnDestroy, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatDividerModule } from '@angular/material/divider';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { CriarPagamentoDTO } from '../../models/criar-pagamento.dto';
import { PagamentoService } from '../../services/pagamento';

@Component({
  selector: 'app-pagamento',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    CommonModule,
    MatDialogModule,
    MatFormFieldModule,
    MatSelectModule,
    MatButtonModule,
    MatInputModule,
    MatDividerModule,
    MatIconModule,
    MatSnackBarModule,
  ],
  templateUrl: './pagamento.html',
  styleUrls: ['./pagamento.css'],
})
export class PagamentoComponent implements OnInit, OnDestroy {
  pagamentoForm: FormGroup;
  private destroy$ = new Subject<void>();

  constructor(
    private formBuilder: FormBuilder,
    public dialogRef: MatDialogRef<PagamentoComponent>,
    private pagamentoService: PagamentoService,
    private snackBar: MatSnackBar
  ) {
    this.pagamentoForm = this.formBuilder.group({
      cpfCnpj: ['', [Validators.required, Validators.pattern(/^\d{11}$|^\d{14}$/)]],
      metodoPagamento: ['', Validators.required],
      numeroCartao: [{ value: '', disabled: true }],
      valor: [null, [Validators.required, Validators.min(0.01)]],
    });
  }

  ngOnInit(): void {
    this.pagamentoForm
      .get('metodoPagamento')
      ?.valueChanges.pipe(takeUntil(this.destroy$))
      .subscribe((metodo) => {
        const numeroCartaoControl = this.pagamentoForm.get('numeroCartao');

        if (metodo === 'CARTAO_CREDITO' || metodo === 'CARTAO_DEBITO') {
          numeroCartaoControl?.enable();
          numeroCartaoControl?.setValidators([Validators.required]);
        } else {
          numeroCartaoControl?.disable();
          numeroCartaoControl?.clearValidators();
          numeroCartaoControl?.setValue('');
        }
        numeroCartaoControl?.updateValueAndValidity();
      });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  salvarPagamento(): void {
    if (this.pagamentoForm.invalid) {
      return;
    }
    const novoPagamento: CriarPagamentoDTO = this.pagamentoForm.value;

    this.pagamentoService.adicionarPagamento(novoPagamento).subscribe({
      next: () => {
        this.snackBar.open('Pagamento Salvo com Sucesso', 'Fechar', {
          duration: 3000,
          panelClass: ['success-snackbar'],
        });
        this.dialogRef.close(true);
      },
      error: (error) => {
        this.snackBar.open(
          error.error?.message || 'Erro ao salvar pagamento. Tente novamente.',
          'Fechar',
          {
            duration: 3000,
            panelClass: ['error-snackbar'],
          }
        );
        console.error('Erro ao salvar pagamento', error);
      },
    });
  }

  cancelDialog(): void {
    this.dialogRef.close();
  }
}
