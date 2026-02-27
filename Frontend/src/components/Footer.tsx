import { IconBrandInstagram, IconBrandYoutube } from "@tabler/icons-react";
import { ActionIcon, Container, Group, Text } from "@mantine/core";
import logoMaranatha from "../assets/logo_maranatha_footer.png";
import classes from "./Footer.module.css";

const data = [
  {
    title: "Horários",
    links: [
      { label: "Domingo", link: "#" },
      { label: "Quarta-feira", link: "#" },
      { label: "Sábado (Jovens)", link: "#" },
    ],
  },

  {
    title: "Canais",
    links: [
      { label: "Instagram", link: "#" },
      { label: "YouTube", link: "#" },
      { label: "Whatsapp", link: "#" },
    ],
  },

  {
    title: "Contato",
    links: [
      { label: "Localização", link: "#" },
      { label: "(62) 99999-9999", link: "#" },
      { label: "contato@maranatha.com", link: "#" },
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
        onClick={(event) => event.preventDefault()}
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
        <div className={classes.logoWrapper}>
          <img
            src={logoMaranatha}
            alt="Logo Igreja Batista Maranatha"
            className={classes.logo}
          />
        </div>
        <div className={classes.groups}>{groups}</div>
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
          >
            <IconBrandYoutube size={18} stroke={1.5} />
          </ActionIcon>
          <ActionIcon
            size="lg"
            color="gray"
            variant="subtle"
            aria-label="Instagram"
          >
            <IconBrandInstagram size={18} stroke={1.5} />
          </ActionIcon>
        </Group>
      </Container>
    </footer>
  );
}
