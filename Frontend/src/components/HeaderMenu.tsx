import { useState, useEffect } from "react";
import { NavLink as RouterNavLink, useLocation } from "react-router-dom";
import {
  IconSun,
  IconMoonStars,
  IconLogout,
  IconSettings,
  IconUser,
  IconChevronDown,
} from "@tabler/icons-react";
import cx from "clsx";
import {
  Avatar,
  Burger,
  Container,
  Drawer,
  Group,
  Menu,
  Text,
  UnstyledButton,
  useMantineColorScheme,
  ActionIcon,
} from "@mantine/core";
import { useDisclosure } from "@mantine/hooks";
import classes from "./HeaderMenu.module.css";
import logoMaranatha from "../assets/logo_maranatha_header.png";
import { useAuthStore } from "../store/useAuthStore";
import { useUserProfile } from "../api/useUserProfile";

const links = [
  { link: "/", label: "Home" },
  { link: "/cultos", label: "Cultos" },
  { link: "/ministerios", label: "Ministérios" },
  { link: "/eventos", label: "Eventos" },
  { link: "/pedidos-oracao", label: "Pedidos de Oração" },
  { link: "/avisos", label: "Avisos" },
  { link: "/galeria", label: "Galeria" },
  { link: "/sobre", label: "Sobre" },
];

export function HeaderMenu() {
  const [opened, { toggle, close }] = useDisclosure(false);
  const [userMenuOpened, setUserMenuOpened] = useState(false);
  const { colorScheme, toggleColorScheme } = useMantineColorScheme();
  const location = useLocation();
  const authStore = useAuthStore();
  const { data: userData, isLoading} = useUserProfile();
  const isAuthenticated = !!authStore.accessToken;
  const userName = userData?.fullName || "Visitante";
  const userRole = userData?.role === 'ADMIN' ? 'Administrador' : 'Membro';
  const avatarUrl = userData?.profileImageKey 
    ? `http://localhost:8080/api/v1/files/${userData.profileImageKey}` 
    : undefined;


  useEffect(() => {
    close();
  }, [location.pathname, close]);

  const items = links.map((link) => (
    <RouterNavLink
      key={link.label}
      to={link.link}
      className={({ isActive }) =>
        cx(classes.link, { [classes.linkActive]: isActive })
      }
    >
      {link.label}
    </RouterNavLink>
  ));

  const mobileItems = links.map((link) => (
    <RouterNavLink
      key={link.label}
      to={link.link}
      className={({ isActive }) =>
        cx(classes.mobileLink, { [classes.mobileLinkActive]: isActive })
      }
    >
      {link.label}
    </RouterNavLink>
  ));

  const isAuthenticated = !!authStore.accessToken;
  const userName = isAuthenticated ? "Usuário" : "Visitante";
  const userEmail = isAuthenticated
    ? "Membro da Igreja"
    : "Entrar ou Cadastrar";

  return (
    <header className={classes.header}>
      <Container size="xl" className={classes.inner}>
        <Group>
          <Burger
            opened={opened}
            onClick={toggle}
            className={classes.burger}
            size="sm"
          />
          <RouterNavLink to="/" className={classes.logoWrapper}>
            <img
              src={logoMaranatha}
              alt="Logo Igreja Batista Maranatha"
              className={classes.logo}
            />
          </RouterNavLink>
        </Group>

        <Group gap={5} className={classes.links}>
          {items}
        </Group>

        <Group>
          <ActionIcon
            variant="default"
            size="lg"
            radius="md"
            aria-label="Toggle color scheme"
            onClick={() => toggleColorScheme()}
            className={classes.hiddenMobile}
          >
            {colorScheme === "dark" ? (
              <IconSun size={18} stroke={1.5} />
            ) : (
              <IconMoonStars size={18} stroke={1.5} />
            )}
          </ActionIcon>

          <Menu
            width={260}
            position="bottom-end"
            transitionProps={{ transition: "pop-top-right" }}
            onClose={() => setUserMenuOpened(false)}
            onOpen={() => setUserMenuOpened(true)}
            withinPortal
          >
            <Menu.Target>
              <UnstyledButton
                className={cx(classes.user, {
                  [classes.userActive]: userMenuOpened,
                })}
              >
                <Group gap={10}>
                  <Avatar
                    alt={userName}
                    radius="xl"
                    size={32}
                    color="vibe-purple"
                  />
                  <div style={{ flex: 1 }} className={classes.hiddenMobile}>
                    <Text size="sm" fw={600} lh={1} mr={3}>
                      {userName}
                    </Text>
                    <Text className={classes.userEmail} mt={3}>
                      {userEmail}
                    </Text>
                  </div>
                  <IconChevronDown
                    size={14}
                    stroke={1.5}
                    className={cx(classes.hiddenMobile, classes.userMenuIcon)}
                  />
                </Group>
              </UnstyledButton>
            </Menu.Target>
            <Menu.Dropdown>
              {isAuthenticated ? (
                <>
                  <Menu.Label>Conta</Menu.Label>
                  <Menu.Item leftSection={<IconUser size={16} stroke={1.5} />}>
                    Meu Perfil
                  </Menu.Item>
                  <Menu.Item
                    leftSection={<IconSettings size={16} stroke={1.5} />}
                  >
                    Configurações
                  </Menu.Item>
                  <Menu.Divider />
                  <Menu.Item
                    color="red"
                    leftSection={<IconLogout size={16} stroke={1.5} />}
                    onClick={() => authStore.logout()}
                  >
                    Sair
                  </Menu.Item>
                </>
              ) : (
                <>
                  <Menu.Label>Acesso</Menu.Label>
                  <Menu.Item
                    component={RouterNavLink}
                    to="/login"
                    leftSection={<IconUser size={16} stroke={1.5} />}
                  >
                    Fazer Login
                  </Menu.Item>
                </>
              )}
            </Menu.Dropdown>
          </Menu>
        </Group>
      </Container>

      <Drawer
        opened={opened}
        onClose={close}
        size="100%"
        padding="md"
        title="Menu de Navegação"
        hiddenFrom="sm"
        zIndex={1000000}
        classNames={{
          header: classes.drawerHeader,
          body: classes.drawerBody,
        }}
      >
        {mobileItems}

        <Group
          justify="space-between"
          mt="xl"
          pt="md"
          style={{
            borderTop:
              "1px solid light-dark(var(--mantine-color-gray-2), var(--mantine-color-dark-6))",
          }}
        >
          <Text size="sm" fw={600}>
            Tema Visual
          </Text>
          <ActionIcon
            variant="default"
            size="lg"
            radius="md"
            aria-label="Toggle color scheme"
            onClick={() => toggleColorScheme()}
          >
            {colorScheme === "dark" ? (
              <IconSun size={18} stroke={1.5} />
            ) : (
              <IconMoonStars size={18} stroke={1.5} />
            )}
          </ActionIcon>
        </Group>
      </Drawer>
    </header>
  );
}
