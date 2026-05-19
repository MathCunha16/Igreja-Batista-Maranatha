import { IconBrandInstagram, IconBrandYoutube } from "@tabler/icons-react";
import { ActionIcon, Container, Group, Text } from "@mantine/core";

import classes from "./Footer.module.css";

const data = [
  {
    title: "Horários",
    links: [
      { label: "Domingo", link: "/#mapa-localizacao" },
      { label: "Sábado (Jovens)", link: "/#mapa-localizacao" },
    ],
  },

  {
    title: "Canais",
    links: [
      { label: "Instagram", link: "https://www.instagram.com/igreja.maranatha" },
      { label: "YouTube", link: "https://www.youtube.com/@Igrejamaranathaoficial" },
      { label: "Grupo Whatsapp", link: "https://chat.whatsapp.com/JaUppzmCwCZ4oUthHoh5Nb" },
    ],
  },

  {
    title: "Contato",
    links: [
      { label: "Localização", link: "https://maps.google.com/maps?q=Igreja%20Batista%20Maranatha,%20Rua%20Presidente%20Tyler,%20R.%20L-14,%20QD%2079%20-%20St.%20Garavelo,%20Goi%C3%A2nia%20-%20GO" },
      { label: "(62) 9 8599-0199", link: "#" },
      { label: "igrejamaranathaa@gmail.com ", link: "#" },
    ],
  },
];

export function Footer() {
  const groups = data.map((group) => {
    const links = group.links.map((link, index) => (
      <Text<"a">
        key={index}
        className={classes.link}
        component="a"
        href={link.link}
        target={link.link.startsWith("http") ? "_blank" : undefined}
        rel={link.link.startsWith("http") ? "noopener noreferrer" : undefined}
        onClick={(event) => {
          if (link.link === "#") {
            event.preventDefault();
          }
        }}
      >
        {link.label}
      </Text>
    ));

    return (
      <div className={classes.wrapper} key={group.title}>
        <Text className={classes.title}>{group.title}</Text>
        {links}
      </div>
    );
  });

  return (
    <footer className={classes.footer}>
      <Container className={classes.inner}>
        <div className={classes.logoWrapper} aria-label="Logo Igreja Batista Maranatha">
          <div className={classes.logo} />
        </div>
        <div className={classes.groupsContainer}>{groups}</div>
      </Container>
      <Container className={classes.afterFooter}>
        <Text c="dimmed" size="sm">
          © 2026 Igreja Batista Maranatha. Todos os direitos reservados.
        </Text>

        <Group
          gap={0}
          className={classes.social}
          justify="flex-end"
          wrap="nowrap"
        >
          <ActionIcon
            size="lg"
            color="gray"
            variant="subtle"
            aria-label="Youtube"
            component="a"
            href="https://www.youtube.com/@Igrejamaranathaoficial"
            target="_blank"
          >
            <IconBrandYoutube size={18} stroke={1.5} />
          </ActionIcon>
          <ActionIcon
            size="lg"
            color="gray"
            variant="subtle"
            aria-label="Instagram"
            component="a"
            href="https://www.instagram.com/igreja.maranatha"
            target="_blank"
          >
            <IconBrandInstagram size={18} stroke={1.5} />
          </ActionIcon>
        </Group>
      </Container>
    </footer>
  );
}
