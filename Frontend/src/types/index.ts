export type UserRole = 'MEMBER' | 'ADMIN';

export interface Usuario {
    id: number;
    nome: string;
    email: string;
    telefone?: string;
    dataNascimento?: string; // ISO Date string (YYYY-MM-DD)
    role: UserRole;
    avatarUrl?: string;
    createdAt: string; // ISO DateTime
}

export interface AuthResponse {
    token: string;
    user: Usuario;
}

export interface Musica {
    id: number;
    titulo: string;
    artista: string; // Cantor ou Banda original
    tom?: string; // Ex: "G", "Cm"
    linkSpotify?: string;
    linkYoutube?: string;
}

export interface CultoMusica {
    musica: Musica;
    ordem: number; // 1, 2, 3...
    minutoInicio?: string; // Opcional: "00:15:30"
}

export interface Culto {
    id: number;
    data: string; // ISO DateTime
    titulo: string;
    descricao?: string;
    pregador: string;
    youtubeVideoId: string;
    thumbnailUrl: string;
    setlist: CultoMusica[];
}

export interface Evento {
    id: number;
    titulo: string;
    descricao: string;
    dataInicio: string; // ISO DateTime
    dataFim?: string;   // ISO DateTime
    local: string;
    imagemUrl?: string;
    capacidadeMaxima?: number;
    totalInscritos: number;
    permiteInscricao: boolean;
}

export interface Inscricao {
    id: number;
    eventoId: number;
    usuarioId: number;
    dataInscricao: string;
    status: 'CONFIRMADO' | 'CANCELADO' | 'FILA_ESPERA';
}
