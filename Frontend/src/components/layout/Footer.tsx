import { Church, Facebook, Instagram, Youtube } from 'lucide-react';
import { Link } from 'react-router-dom';

export function Footer() {
    return (
        <footer className="bg-muted/30 border-t border-border mt-auto">
            <div className="container mx-auto px-4 py-12">
                <div className="grid grid-cols-1 md:grid-cols-4 gap-8">
                    {/* Brand */}
                    <div className="space-y-4">
                        <div className="flex items-center gap-2 text-primary font-bold text-xl">
                            <Church className="h-6 w-6" />
                            <span>Igreja Batista Maranatha</span>
                        </div>
                        <p className="text-muted-foreground text-sm">
                            Uma igreja família, vivendo o amor de Cristo e transformando vidas através da Palavra.
                        </p>
                    </div>

                    {/* Links Rápidos */}
                    <div>
                        <h3 className="font-semibold mb-4">Links Rápidos</h3>
                        <ul className="space-y-2 text-sm text-muted-foreground">
                            <li><Link to="/cultos" className="hover:text-primary">Cultos Gravados</Link></li>
                            <li><Link to="/eventos" className="hover:text-primary">Próximos Eventos</Link></li>
                            <li><Link to="/ministerios" className="hover:text-primary">Ministérios</Link></li>
                            <li><Link to="/sobre" className="hover:text-primary">Sobre Nós</Link></li>
                        </ul>
                    </div>

                    {/* Contato */}
                    <div>
                        <h3 className="font-semibold mb-4">Contato</h3>
                        <ul className="space-y-2 text-sm text-muted-foreground">
                            <li>Rua das Flores, 123 - Centro</li>
                            <li>(11) 99999-9999</li>
                            <li>contato@ibmaranatha.com.br</li>
                        </ul>
                    </div>

                    {/* Redes Sociais */}
                    <div>
                        <h3 className="font-semibold mb-4">Siga-nos</h3>
                        <div className="flex gap-4">
                            <a href="#" className="text-muted-foreground hover:text-primary transition-colors">
                                <Instagram className="h-5 w-5" />
                            </a>
                            <a href="#" className="text-muted-foreground hover:text-primary transition-colors">
                                <Facebook className="h-5 w-5" />
                            </a>
                            <a href="#" className="text-muted-foreground hover:text-primary transition-colors">
                                <Youtube className="h-5 w-5" />
                            </a>
                        </div>
                    </div>
                </div>

                <div className="border-t border-border mt-12 pt-8 text-center text-sm text-muted-foreground">
                    &copy; {new Date().getFullYear()} Igreja Batista Maranatha. Todos os direitos reservados.
                </div>
            </div>
        </footer>
    );
}
