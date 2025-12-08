import { ArrowRight, Play, Calendar, HeartHandshake } from 'lucide-react';
import { Link } from 'react-router-dom';
import heroBg from '@/assets/images/capa_culto2.jpg';
import pastorImg from '@/assets/images/pastor_1.jpeg';
import resgateImg from '@/assets/images/imagem_resgate.jpg';

export function Home() {
    return (
        <div className="flex flex-col min-h-screen">
            {/* Hero Section */}
            <section className="relative h-[600px] flex items-center justify-center text-center text-white">
                {/* Background Image with Overlay */}
                <div className="absolute inset-0 z-0">
                    <img
                        src={heroBg}
                        alt="Adoração na Igreja Batista Maranatha"
                        className="w-full h-full object-cover"
                    />
                    <div className="absolute inset-0 bg-slate-900/70"></div>
                </div>

                {/* Content */}
                <div className="relative z-10 container mx-auto px-4 space-y-6">
                    <h1 className="text-4xl md:text-6xl font-bold tracking-tight animate-fade-in-up">
                        Bem-vindo à <span className="text-amber-500">Igreja Batista Maranatha</span>
                    </h1>
                    <p className="text-lg md:text-xl text-slate-200 max-w-2xl mx-auto">
                        Uma família para pertencer. Um lugar para crescer em fé, esperança e amor.
                        Junte-se a nós nos cultos e eventos.
                    </p>
                    <div className="flex flex-col sm:flex-row gap-4 justify-center pt-4">
                        <Link
                            to="/cultos"
                            className="inline-flex items-center justify-center gap-2 bg-amber-500 text-slate-900 px-8 py-3 rounded-full font-bold hover:bg-amber-400 transition-all transform hover:scale-105"
                        >
                            <Play className="h-5 w-5 fill-current" />
                            Assista ao Último Culto
                        </Link>
                        <Link
                            to="/eventos"
                            className="inline-flex items-center justify-center gap-2 bg-transparent border-2 border-white text-white px-8 py-3 rounded-full font-bold hover:bg-white/10 transition-all"
                        >
                            <Calendar className="h-5 w-5" />
                            Próximos Eventos
                        </Link>
                    </div>
                </div>
            </section>

            {/* Ministrações Recentes */}
            <section className="py-20 bg-slate-50">
                <div className="container mx-auto px-4">
                    <div className="text-center mb-12">
                        <h2 className="text-3xl font-bold text-slate-900 mb-4">Palavra que Transforma</h2>
                        <p className="text-slate-600 max-w-2xl mx-auto">
                            Mergulhe em mensagens inspiradoras que edificam sua vida e fortalecem sua caminhada com Cristo.
                        </p>
                    </div>

                    <div className="grid md:grid-cols-2 gap-12 items-center">
                        <div className="relative group overflow-hidden rounded-2xl shadow-xl">
                            <img
                                src={pastorImg}
                                alt="Pastor pregando"
                                className="w-full h-[400px] object-cover object-top transition-transform duration-500 group-hover:scale-110"
                            />
                            <div className="absolute inset-0 bg-gradient-to-t from-slate-900/90 to-transparent flex flex-col justify-end p-8">
                                <span className="text-amber-500 font-bold text-sm uppercase tracking-wider mb-2">Última Mensagem</span>
                                <h3 className="text-white text-2xl font-bold mb-2">O Poder da Fé em Tempos Difíceis</h3>
                                <p className="text-slate-300 mb-4">Pr. João Silva</p>
                                <Link to="/cultos" className="text-white flex items-center gap-2 hover:text-amber-500 transition-colors font-medium">
                                    Assistir agora <ArrowRight className="h-4 w-4" />
                                </Link>
                            </div>
                        </div>

                        <div className="space-y-8">
                            <div className="bg-white p-6 rounded-xl shadow-sm border border-slate-100 hover:shadow-md transition-shadow">
                                <h3 className="text-xl font-bold text-slate-900 mb-2">Série Atual: Identidade</h3>
                                <p className="text-slate-600">
                                    Descubra quem você é em Cristo e o propósito que Ele tem para sua vida através desta série impactante.
                                </p>
                            </div>
                            <div className="bg-white p-6 rounded-xl shadow-sm border border-slate-100 hover:shadow-md transition-shadow">
                                <h3 className="text-xl font-bold text-slate-900 mb-2">Estudos Bíblicos</h3>
                                <p className="text-slate-600">
                                    Aprofunde-se nas Escrituras todas as quartas-feiras às 20h. Venha aprender mais da Palavra.
                                </p>
                            </div>
                            <Link to="/cultos" className="inline-flex items-center text-amber-600 font-bold hover:text-amber-700">
                                Ver todo o acervo de mensagens <ArrowRight className="h-5 w-5 ml-2" />
                            </Link>
                        </div>
                    </div>
                </div>
            </section>

            {/* Participe / Pedidos de Oração */}
            <section className="py-20 bg-slate-900 text-white">
                <div className="container mx-auto px-4">
                    <div className="grid md:grid-cols-2 gap-12 items-center">
                        <div className="order-2 md:order-1 space-y-6">
                            <div className="inline-block bg-amber-500/20 text-amber-500 px-4 py-1 rounded-full text-sm font-bold uppercase tracking-wide">
                                Comunidade
                            </div>
                            <h2 className="text-3xl md:text-4xl font-bold">Estamos aqui por você</h2>
                            <p className="text-slate-300 text-lg leading-relaxed">
                                Acreditamos no poder da oração e na importância de caminharmos juntos.
                                Se você precisa de ajuda, oração ou quer fazer parte de um de nossos ministérios,
                                entre em contato conosco.
                            </p>

                            <div className="grid sm:grid-cols-2 gap-4 pt-4">
                                <Link to="/contato" className="flex items-center gap-3 bg-slate-800 p-4 rounded-lg hover:bg-slate-700 transition-colors">
                                    <HeartHandshake className="h-8 w-8 text-amber-500" />
                                    <div>
                                        <span className="block font-bold">Pedido de Oração</span>
                                        <span className="text-sm text-slate-400">Compartilhe sua causa</span>
                                    </div>
                                </Link>
                                <Link to="/membros" className="flex items-center gap-3 bg-slate-800 p-4 rounded-lg hover:bg-slate-700 transition-colors">
                                    <Calendar className="h-8 w-8 text-amber-500" />
                                    <div>
                                        <span className="block font-bold">Agenda Semanal</span>
                                        <span className="text-sm text-slate-400">Confira a programação</span>
                                    </div>
                                </Link>
                            </div>
                        </div>

                        <div className="order-1 md:order-2 relative">
                            <div className="absolute -inset-4 bg-amber-500/20 rounded-2xl blur-xl"></div>
                            <img
                                src={resgateImg}
                                alt="Mãos escrevendo"
                                className="relative rounded-2xl shadow-2xl w-full object-cover transform rotate-2 hover:rotate-0 transition-transform duration-500"
                            />
                        </div>
                    </div>
                </div>
            </section>
        </div>
    );
}
