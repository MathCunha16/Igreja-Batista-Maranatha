import { useState } from 'react';
import { Link } from 'react-router-dom';
import { Menu, X } from 'lucide-react';
import logoImg from '@/assets/images/logo_igreja.jpg';

export function Header() {
    const [isMenuOpen, setIsMenuOpen] = useState(false);

    const toggleMenu = () => setIsMenuOpen(!isMenuOpen);

    const navItems = [
        { label: 'Home', path: '/' },
        { label: 'Cultos', path: '/cultos' },
        { label: 'Eventos', path: '/eventos' },
        { label: 'Membros', path: '/membros' },
        { label: 'Contato', path: '/contato' },
    ];

    return (
        <header className="bg-slate-900 border-b border-slate-800 sticky top-0 z-50">
            <div className="container mx-auto px-4 h-20 flex items-center justify-between">
                {/* Logo */}
                <Link to="/" className="flex items-center gap-3">
                    <img
                        src={logoImg}
                        alt="Igreja Batista Maranatha"
                        className="h-12 w-auto rounded-full border-2 border-slate-700"
                    />
                    <span className="text-white font-bold text-xl hidden sm:block">Igreja Batista Maranatha</span>
                </Link>

                {/* Desktop Nav */}
                <nav className="hidden md:flex items-center gap-8">
                    {navItems.map((item) => (
                        <Link
                            key={item.path}
                            to={item.path}
                            className="text-slate-300 hover:text-amber-500 transition-colors font-medium text-sm uppercase tracking-wide"
                        >
                            {item.label}
                        </Link>
                    ))}
                    <Link
                        to="/login"
                        className="bg-amber-500 text-slate-900 px-6 py-2.5 rounded-full font-bold hover:bg-amber-400 transition-colors text-sm"
                    >
                        Área do Membro
                    </Link>
                </nav>

                {/* Mobile Menu Button */}
                <button
                    className="md:hidden p-2 text-slate-300 hover:text-white"
                    onClick={toggleMenu}
                    aria-label="Menu"
                >
                    {isMenuOpen ? <X className="h-8 w-8" /> : <Menu className="h-8 w-8" />}
                </button>
            </div>

            {/* Mobile Nav */}
            {isMenuOpen && (
                <div className="md:hidden bg-slate-900 border-t border-slate-800 absolute w-full left-0 shadow-xl">
                    <nav className="flex flex-col p-6 gap-4">
                        {navItems.map((item) => (
                            <Link
                                key={item.path}
                                to={item.path}
                                className="text-slate-300 hover:text-amber-500 font-medium text-lg py-2 border-b border-slate-800"
                                onClick={() => setIsMenuOpen(false)}
                            >
                                {item.label}
                            </Link>
                        ))}
                        <Link
                            to="/login"
                            className="bg-amber-500 text-slate-900 px-4 py-3 rounded-md font-bold text-center hover:bg-amber-400 transition-colors mt-4"
                            onClick={() => setIsMenuOpen(false)}
                        >
                            Área do Membro
                        </Link>
                    </nav>
                </div>
            )}
        </header>
    );
}
