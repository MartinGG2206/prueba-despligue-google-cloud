import { Routes } from '@angular/router';

import { AuthGuard } from './guards/auth.guard';
import { BlockchainViewerComponent } from './pages/blockchain/blockchain-viewer.component';
import { CultivosComponent } from './pages/cultivos/cultivos.component';
import { DashboardComponent } from './pages/dashboard/dashboard.component';
import { FincasComponent } from './pages/fincas/fincas.component';
import { LoginComponent } from './pages/login/login.component';
import { LotesComponent } from './pages/lotes/lotes.component';
import { RegisterComponent } from './pages/register/register.component';
import { TrazabilidadComponent } from './pages/trazabilidad/trazabilidad.component';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'dashboard', component: DashboardComponent, canActivate: [AuthGuard] },
  { path: 'fincas', component: FincasComponent, canActivate: [AuthGuard] },
  { path: 'cultivos', component: CultivosComponent, canActivate: [AuthGuard] },
  { path: 'lotes', component: LotesComponent, canActivate: [AuthGuard] },
  { path: 'trazabilidad/:loteId', component: TrazabilidadComponent, canActivate: [AuthGuard] },
  { path: 'blockchain', component: BlockchainViewerComponent, canActivate: [AuthGuard] },
  { path: '**', redirectTo: 'dashboard' },
];
