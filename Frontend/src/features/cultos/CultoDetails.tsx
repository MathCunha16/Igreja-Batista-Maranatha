import { useParams, Link } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { api } from '../../services/api.mock';
import { format } from 'date-fns';
import { ptBR } from 'date-fns/locale';
import { Calendar, User, Music, Share2, ArrowLeft } from 'lucide-react';

export const CultoDetails = () => {
    const { id } = useParams<{ id: string }>();
    const cultoId = Number(id);

    const { data: culto, isLoading } = useQuery({
        queryKey: ['culto', cultoId],
        queryFn: () => api.cultos.getById(cultoId),
        enabled: !!cultoId,
    });

    if (isLoading) {
        return (
            <div className="flex items-center justify-center min-h-[50vh]">
                <div className="animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-primary-600"></div>
            </div>
        );
    }

    if (!culto) {
        return (
            <div className="container mx-auto px-4 py-12 text-center">
                <h2 className="text-2xl font-bold text-gray-800 mb-4">Culto não encontrado</h2>
                <Link to="/cultos" className="text-primary-600 hover:underline">
                    Voltar para lista de cultos
                </Link>
            </div>
        );
    }

    return (
        <div className="container mx-auto px-4 py-8">
            <Link
                to="/cultos"
                className="inline-flex items-center text-gray-600 hover:text-primary-600 mb-6 transition-colors"
            >
                <ArrowLeft className="w-4 h-4 mr-2" />
                Voltar para Cultos
            </Link>

            <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
                {/* Main Content - Video & Info */}
                <div className="lg:col-span-2 space-y-6">
                    {/* Video Player Placeholder */}
                    <div className="aspect-video bg-black rounded-xl overflow-hidden shadow-lg relative">
                        {culto.youtubeVideoId ? (
                            <iframe
                                width="100%"
                                height="100%"
                                src={`https://www.youtube.com/embed/${culto.youtubeVideoId}`}
                                title={culto.titulo}
                                frameBorder="0"
                                allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
                                allowFullScreen
                                className="absolute inset-0"
                            ></iframe>
                        ) : (
                            <div className="absolute inset-0 flex items-center justify-center text-white/50">
                                <p>Vídeo indisponível</p>
                            </div>
                        )}
                    </div>

                    {/* Header Info */}
                    <div>
                        <h1 className="text-3xl font-bold text-gray-900 mb-2 font-serif">{culto.titulo}</h1>
                        <div className="flex flex-wrap items-center gap-4 text-sm text-gray-600 mb-4">
                            <div className="flex items-center">
                                <Calendar className="w-4 h-4 mr-1.5 text-primary-500" />
                                {format(new Date(culto.data), "d 'de' MMMM, yyyy", { locale: ptBR })}
                            </div>
                            <div className="flex items-center">
                                <User className="w-4 h-4 mr-1.5 text-primary-500" />
                                {culto.pregador}
                            </div>
                        </div>
                    </div>

                    {/* Description */}
                    {culto.descricao && (
                        <div className="bg-white p-6 rounded-xl border border-gray-100 shadow-sm">
                            <h3 className="text-lg font-semibold text-gray-900 mb-3">Sobre a mensagem</h3>
                            <p className="text-gray-700 leading-relaxed">{culto.descricao}</p>
                        </div>
                    )}

                    {/* Share Button */}
                    <button className="inline-flex items-center px-4 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 rounded-lg transition-colors font-medium">
                        <Share2 className="w-4 h-4 mr-2" />
                        Compartilhar Culto
                    </button>
                </div>

                {/* Sidebar - Setlist */}
                <div className="lg:col-span-1">
                    <div className="bg-white rounded-xl shadow-md border border-gray-100 overflow-hidden sticky top-24">
                        <div className="bg-primary-900 p-4 text-white">
                            <h3 className="font-bold text-lg flex items-center">
                                <Music className="w-5 h-5 mr-2" />
                                Setlist do Culto
                            </h3>
                        </div>

                        <div className="divide-y divide-gray-100">
                            {culto.setlist && culto.setlist.length > 0 ? (
                                culto.setlist.map((item, index) => (
                                    <div key={index} className="p-4 hover:bg-gray-50 transition-colors flex items-start group">
                                        <div className="bg-primary-50 text-primary-700 w-8 h-8 rounded-full flex items-center justify-center text-sm font-bold mr-3 flex-shrink-0 group-hover:bg-primary-100 transition-colors">
                                            {index + 1}
                                        </div>
                                        <div>
                                            <p className="font-semibold text-gray-900">{item.musica.titulo}</p>
                                            <p className="text-sm text-gray-500">{item.musica.artista}</p>
                                            {item.minutoInicio && (
                                                <p className="text-xs text-gray-400 mt-1 font-mono bg-gray-100 inline-block px-1.5 py-0.5 rounded">
                                                    {item.minutoInicio}
                                                </p>
                                            )}
                                        </div>
                                    </div>
                                ))
                            ) : (
                                <div className="p-8 text-center text-gray-500">
                                    <p>Nenhuma música registrada para este culto.</p>
                                </div>
                            )}
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
};
