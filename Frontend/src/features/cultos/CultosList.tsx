import { useState, useMemo } from 'react';
import { useQuery } from '@tanstack/react-query';
import { Link } from 'react-router-dom';
import { api } from '../../services/api.mock';
import { format } from 'date-fns';
import { ptBR } from 'date-fns/locale';
import { Search, Play, Calendar, User } from 'lucide-react';
import capaCulto1 from '../../assets/images/capa_culto1.jpg';

export const CultosList = () => {
    const [searchTerm, setSearchTerm] = useState('');

    const { data: cultos, isLoading } = useQuery({
        queryKey: ['cultos'],
        queryFn: api.cultos.list,
    });

    const filteredCultos = useMemo(() => {
        if (!cultos) return [];
        const lowerTerm = searchTerm.toLowerCase();
        return cultos.filter(
            (culto) =>
                culto.titulo.toLowerCase().includes(lowerTerm) ||
                culto.pregador.toLowerCase().includes(lowerTerm)
        );
    }, [cultos, searchTerm]);

    if (isLoading) {
        return (
            <div className="flex items-center justify-center min-h-[50vh]">
                <div className="animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-primary-600"></div>
            </div>
        );
    }

    return (
        <div className="container mx-auto px-4 py-8">
            <div className="mb-8 text-center">
                <h1 className="text-4xl font-bold text-primary-900 mb-4 font-serif">Nossos Cultos</h1>
                <p className="text-gray-600 max-w-2xl mx-auto">
                    Assista às mensagens e louvores dos nossos últimos cultos. Seja edificado pela Palavra de Deus onde estiver.
                </p>
            </div>

            {/* Search Bar */}
            <div className="max-w-md mx-auto mb-12 relative">
                <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                    <Search className="h-5 w-5 text-gray-400" />
                </div>
                <input
                    type="text"
                    className="block w-full pl-10 pr-3 py-3 border border-gray-300 rounded-full leading-5 bg-white placeholder-gray-500 focus:outline-none focus:placeholder-gray-400 focus:ring-2 focus:ring-primary-500 focus:border-primary-500 sm:text-sm shadow-sm transition-all duration-300"
                    placeholder="Buscar por título ou pregador..."
                    value={searchTerm}
                    onChange={(e) => setSearchTerm(e.target.value)}
                />
            </div>

            {/* Grid */}
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-8">
                {filteredCultos.map((culto) => (
                    <Link
                        key={culto.id}
                        to={`/cultos/${culto.id}`}
                        className="group bg-white rounded-xl shadow-md hover:shadow-xl transition-all duration-300 overflow-hidden border border-gray-100 flex flex-col h-full"
                    >
                        {/* Thumbnail */}
                        <div className="relative aspect-video overflow-hidden bg-gray-200">
                            <img
                                src={culto.thumbnailUrl || capaCulto1}
                                alt={culto.titulo}
                                className="w-full h-full object-cover transform group-hover:scale-105 transition-transform duration-500"
                                onError={(e) => {
                                    (e.target as HTMLImageElement).src = capaCulto1;
                                }}
                            />
                            <div className="absolute inset-0 bg-black/30 group-hover:bg-black/20 transition-colors flex items-center justify-center opacity-0 group-hover:opacity-100 duration-300">
                                <div className="bg-white/20 backdrop-blur-sm p-4 rounded-full border border-white/50">
                                    <Play className="w-8 h-8 text-white fill-current" />
                                </div>
                            </div>
                        </div>

                        {/* Content */}
                        <div className="p-6 flex flex-col flex-grow">
                            <div className="flex items-center text-sm text-primary-600 mb-3 space-x-4">
                                <div className="flex items-center">
                                    <Calendar className="w-4 h-4 mr-1.5" />
                                    <span>
                                        {format(new Date(culto.data), "d 'de' MMM, yyyy", { locale: ptBR })}
                                    </span>
                                </div>
                            </div>

                            <h3 className="text-xl font-bold text-gray-900 mb-3 group-hover:text-primary-700 transition-colors line-clamp-2 font-serif">
                                {culto.titulo}
                            </h3>

                            <div className="mt-auto pt-4 border-t border-gray-100 flex items-center text-gray-600">
                                <User className="w-4 h-4 mr-2 text-primary-500" />
                                <span className="text-sm font-medium">{culto.pregador}</span>
                            </div>
                        </div>
                    </Link>
                ))}
            </div>

            {filteredCultos.length === 0 && (
                <div className="text-center py-12">
                    <p className="text-gray-500 text-lg">Nenhum culto encontrado para sua busca.</p>
                </div>
            )}
        </div>
    );
};
