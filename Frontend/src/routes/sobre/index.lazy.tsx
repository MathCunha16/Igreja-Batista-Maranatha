import { createLazyFileRoute } from '@tanstack/react-router';
import { HeaderMenu } from '@/components/HeaderMenu';
import { Footer } from '@/components/Footer';
import { Container, Title, Text, Stack } from '@mantine/core';
import heroClasses from '@/components/PageHero.module.css';
import classes from './sobre.module.css';
import { useEffect, useRef, useState } from 'react';

import imgBeginnings from '@/assets/church_humble_beginnings_1.webp';
import imgGrowth from '@/assets/church_humble_beginnings_2.webp';
import imgEvents from '@/assets/about_us_event_photo.webp';
import imgSocial from '@/assets/about_us_social_assistence.webp';
import imgEnd from '@/assets/about_us_end.webp';

export const Route = createLazyFileRoute('/sobre/')({
  component: SobrePage,
});

interface TimelineEntry {
  year: string;
  title: string;
  text: string;
  image: string;
}

const timelineData: TimelineEntry[] = [
  { year: 'O Início', title: 'Nossas Raízes', text: 'A Igreja Batista Maranatha começou com passos humildes, mas com o coração cheio de fé. O amor e a confiança nas promessas de Deus eram os alicerces de uma pequena família espiritual que sonhava em impactar nossa cidade.', image: imgBeginnings },
  { year: 'A Expansão', title: 'Crescimento Constante', text: 'Graças às nossas células, a igreja foi crescendo e se fortalecendo. Cada reunião nos lares foi fundamental para multiplicar nosso amor, gerar intimidade e expandir a casa do Senhor de maneira saudável e consistente.', image: imgGrowth },
  { year: 'Momentos', title: 'Encontros que Marcam', text: 'Nossos eventos, como o Encontro Resgate, são marcos na jornada espiritual de muitos. São momentos de profunda conexão, cura e restauração que transformam vidas e renovam nosso propósito no Reino.', image: imgEvents },
  { year: 'Serviço', title: 'Amor em Ação', text: 'Acreditamos que a fé genuína se manifesta em obras. Por isso, estamos sempre de mãos estendidas para a nossa comunidade, levando não apenas a Palavra, mas alimento, apoio e amor prático aos que mais precisam.', image: imgSocial },
  { year: 'O Convite', title: 'Venha Fazer Parte', text: 'Você também tem um lugar especial aqui! Nossa família espiritual está de braços abertos para te receber. Queremos que você sinta o amor de Cristo, caminhe conosco e encontre aqui o seu verdadeiro lar.', image: imgEnd },
];

function useScrollVisible() {
  const ref = useRef<HTMLDivElement>(null);
  const [isVisible, setIsVisible] = useState(false);

  useEffect(() => {
    const el = ref.current;
    if (!el) return;
    const enterObs = new IntersectionObserver(
      ([entry]) => { if (entry.isIntersecting) setIsVisible(true); },
      { threshold: 0.05, rootMargin: '80px 0px -30px 0px' }
    );
    const exitObs = new IntersectionObserver(
      ([entry]) => { if (!entry.isIntersecting) setIsVisible(false); },
      { threshold: 0, rootMargin: '120px 0px 120px 0px' }
    );
    enterObs.observe(el);
    exitObs.observe(el);
    return () => { enterObs.disconnect(); exitObs.disconnect(); };
  }, []);

  return { ref, isVisible };
}

function TimelineItem({ item }: { item: TimelineEntry }) {
  const { ref, isVisible } = useScrollVisible();
  return (
    <div ref={ref} className={`${classes.timelineItem} ${isVisible ? classes.visible : ''}`}>
      <div className={classes.node} />
      <div className={classes.contentBlock}>
        <div className={classes.yearBadge}>{item.year}</div>
        <h2 className={classes.stepTitle}>{item.title}</h2>
        <p className={classes.stepText}>{item.text}</p>
      </div>
      <div className={classes.imageBlock}>
        <img src={item.image} alt={item.title} className={classes.timelineImage} />
      </div>
    </div>
  );
}

function SobrePage() {
  return (
    <>
      <HeaderMenu />
      <main style={{ minHeight: '100vh', backgroundColor: 'var(--mantine-color-dark-8)' }}>
        <div className={heroClasses.pageHero}>
          <div className={heroClasses.heroGlow} />
          <Container size="md" style={{ position: 'relative', zIndex: 1 }}>
            <Stack align="center" gap="md">
              <Title order={1} ta="center" className={heroClasses.title}>
                Nossa <span className={heroClasses.highlight}>História</span>
              </Title>
              <Text className={heroClasses.subtitle} ta="center">
                Conheça a jornada da Igreja Batista Maranatha. De um pequeno começo para uma grande família.
              </Text>
            </Stack>
          </Container>
          <div className={heroClasses.heroDivider} />
        </div>

        <section style={{ position: 'relative', overflow: 'hidden' }}>
          <div className={classes.timelineSection}>
            {timelineData.map((item, index) => (
              <TimelineItem key={index} item={item} />
            ))}
          </div>
        </section>
      </main>
      <Footer />
    </>
  );
}
