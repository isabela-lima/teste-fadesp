import { Routes } from '@angular/router';
import { PagamentoListaComponent } from './pagamentos/pages/pagamento-lista/pagamento-lista';

export const routes: Routes = [
  { path: 'pagamentos', component: PagamentoListaComponent },
  { path: '', redirectTo: 'pagamentos', pathMatch: 'full' },
];
