import type { Culto, Evento, Usuario } from '../types';

// Helper para simular delay de rede
const delay = (ms: number) => new Promise(resolve => setTimeout(resolve, ms));

// --- DADOS MOCKADOS ---

const MOCK_MUSICAS = [
    { id: 1, titulo: "Aclame ao Senhor", artista: "Diante do Trono", tom: "A" },
    { id: 2, titulo: "Ousado Amor", artista: "Isaias Saad", tom: "C" },
    { id: 3, titulo: "Porque Ele Vive", artista: "Harpa Cristã", tom: "G" },
    { id: 4, titulo: "Lugar Secreto", artista: "Gabriela Rocha", tom: "Em" },
];

const MOCK_CULTOS: Culto[] = [
    {
        id: 1,
        data: "2023-10-29T19:00:00",
        titulo: "Culto de Domingo - A Fé que Move Montanhas",
        descricao: "Uma mensagem poderosa sobre como a fé pode transformar realidades.",
        pregador: "Pastor Matheus",
        youtubeVideoId: "ePdRgBWhvog", // Exemplo
        thumbnailUrl: "https://scontent-bsb1-1.cdninstagram.com/v/t39.30808-6/472367102_18364252666191191_5909713748035074277_n.jpg?stp=dst-jpg_e35_tt6&_nc_cat=101&ig_cache_key=MzQ1MzIzOTMyMjgzOTc3NTY5Mw%3D%3D.3-ccb7-5&ccb=7-5&_nc_sid=58cdad&efg=eyJ2ZW5jb2RlX3RhZyI6InhwaWRzLjE0NDB4MTgwMC5zZHIuQzMifQ%3D%3D&_nc_ohc=CiUnrtBJMPAQ7kNvwH-TqcO&_nc_oc=AdmzqRXj2OTmKYQ3AitXibMhyQ9bxIwIfrBRjTZArlW2XBmIhSIdXk7sUV5Mt3_wzx4M13GXmeggCSv6g-LWvyTF&_nc_ad=z-m&_nc_cid=0&_nc_zt=23&_nc_ht=scontent-bsb1-1.cdninstagram.com&_nc_gid=LcP-Y7BXkVL4OD8n_xjMYg&oh=00_AfjsDYaZtOLXt4NgK78egu8CgaofO4s3WBypRvYO9QM27w&oe=692D4359",
        setlist: [
            { musica: MOCK_MUSICAS[0], ordem: 1, minutoInicio: "00:10:00" },
            { musica: MOCK_MUSICAS[1], ordem: 2, minutoInicio: "00:15:30" },
        ]
    },
    {
        id: 2,
        data: "2023-10-22T19:00:00",
        titulo: "Culto de Domingo A fé memoravel de um heroí esquecido",
        pregador: "Pastor Guilherme",
        youtubeVideoId: "o6bSuclgy5w", // Exemplo
        thumbnailUrl: "https://scontent-bsb1-1.cdninstagram.com/v/t51.75761-15/474144752_18367804198191191_1786473942206817120_n.jpg?stp=dst-jpg_e35_tt6&_nc_cat=107&ig_cache_key=MzU1NzAwMjUwNjA5MTg1MzE0MA%3D%3D.3-ccb7-5&ccb=7-5&_nc_sid=58cdad&efg=eyJ2ZW5jb2RlX3RhZyI6InhwaWRzLjEwODB4MTM1MC5zZHIuQzMifQ%3D%3D&_nc_ohc=CO2ZYsGH9VkQ7kNvwF1SFTL&_nc_oc=Admh0E3s_3GWx7Nzgt5gwiwv7YPZPpCONnCF2R9HDWRYOXGjJV4-2BlwktFoMIEkZHilyC_XTybGE0nX6dgI2xOK&_nc_ad=z-m&_nc_cid=0&_nc_zt=23&_nc_ht=scontent-bsb1-1.cdninstagram.com&_nc_gid=dvtBnKkdAsdLQY4_WSInyg&oh=00_Afhbpx0NeV9IePN2upfE2x9wJ7KTYgLP7bKR5wLAucCdpw&oe=692D38C1",
        setlist: [
            { musica: MOCK_MUSICAS[2], ordem: 1 },
            { musica: MOCK_MUSICAS[3], ordem: 2 },
        ]
    }
];

const MOCK_EVENTOS: Evento[] = [
    {
        id: 1,
        titulo: "Retiro de Jovens 2024",
        descricao: "Um final de semana incrível de comunhão e adoração.",
        dataInicio: "2024-02-10T08:00:00",
        dataFim: "2024-02-13T12:00:00",
        local: "Sítio Recanto de Paz",
        imagemUrl: "https://images.unsplash.com/photo-1523580494863-6f3031224c94?q=80&w=2070&auto=format&fit=crop",
        capacidadeMaxima: 100,
        totalInscritos: 45,
        permiteInscricao: true
    },
    {
        id: 2,
        titulo: "Cantata de Natal",
        descricao: "Venha celebrar o nascimento de Jesus conosco.",
        dataInicio: "2023-12-24T19:30:00",
        local: "Templo Principal",
        imagemUrl: "https://images.unsplash.com/photo-1512389142860-9c449e58a543?q=80&w=2069&auto=format&fit=crop",
        totalInscritos: 0,
        permiteInscricao: false
    }
];

const MOCK_USER: Usuario = {
    id: 1,
    nome: "Membro Exemplo",
    email: "membro@email.com",
    role: "MEMBER",
    createdAt: "2023-01-01T10:00:00"
};

// --- SERVIÇOS ---

export const api = {
    cultos: {
        list: async (): Promise<Culto[]> => {
            await delay(800);
            return MOCK_CULTOS;
        },
        getById: async (id: number): Promise<Culto | undefined> => {
            await delay(500);
            return MOCK_CULTOS.find(c => c.id === id);
        }
    },
    eventos: {
        list: async (): Promise<Evento[]> => {
            await delay(800);
            return MOCK_EVENTOS;
        }
    },
    auth: {
        login: async (email: string): Promise<Usuario> => {
            await delay(1000);
            return { ...MOCK_USER, email };
        }
    }
};
