export interface UserSession {
  id: number;
  name: string;
  email: string;
  role: string;
}

export interface AuthResponse {
  token: string;
  tokenType: string;
  user: UserSession;
}

export interface Finca {
  id: number;
  nombre: string;
  ubicacion: string;
  propietario: string;
}

export interface Cultivo {
  id: number;
  nombre: string;
  tipo: string;
  fechaSiembra: string;
  estado: string;
  fincaId: number;
  fincaNombre: string;
}

export interface Lote {
  id: number;
  codigo: string;
  cultivoId: number;
  cultivoNombre: string;
  fincaNombre: string;
  area: number;
  fechaCreacion: string;
  estado: string;
}

export interface EventoTrazabilidad {
  id: number;
  loteId: number;
  loteCodigo: string;
  tipoEvento: string;
  descripcion: string;
  responsable: string;
  fechaEvento: string;
  bloqueId: number | null;
  bloqueIndice: number | null;
  bloqueHash: string | null;
}

export interface Bloque {
  id: number;
  indice: number;
  timestamp: string;
  loteId: number;
  eventoId: number;
  data: string;
  previousHash: string;
  hash: string;
}

export interface BlockchainValidationResponse {
  valid: boolean;
  message: string;
  totalBlocks: number;
}

export interface ApiErrorPayload {
  status?: number;
  error?: string;
  message?: string;
  validationErrors?: Record<string, string>;
}
