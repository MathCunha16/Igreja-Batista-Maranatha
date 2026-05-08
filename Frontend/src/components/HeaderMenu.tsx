import React, { useState, useEffect } from "react";
import { Link as RouterNavLink, useLocation } from "@tanstack/react-router";
import {
  IconLogout,
  IconSettings,
  IconUser,
  IconChevronDown,
  IconUserPlus,
  IconLayoutDashboard,
  IconBuildingChurch,
  IconTicket,
  IconQrcode,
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
} from "@mantine/core";
import { useDisclosure } from "@mantine/hooks";
import classes from "./HeaderMenu.module.css";

import { useAuthStore } from "../store/useAuthStore";
import { useUserProfile } from "@/features/users/hooks/useUserProfile";
import { useQueryClient } from "@tanstack/react-query";

const links = [
  { link: "/", label: "Início" },
  { link: "/cultos", label: "Cultos" },
  { link: "/ministerios", label: "Ministérios" },
  { link: "/eventos", label: "Eventos" },
  { link: "/oracao", label: "Pedidos de Oração" },
  { link: "/avisos", label: "Avisos" },
  { link: "/galeria", label: "Galeria" },
  { link: "/sobre", label: "Sobre" },
];

export function HeaderMenu() {
  const [opened, { toggle, close }] = useDisclosure(false);
  const [userMenuOpened, setUserMenuOpened] = useState(false);
  const [scrolled, setScrolled] = useState(false);
  const location = useLocation();
  const queryClient = useQueryClient();
  
  const authStore = useAuthStore();
  
  const { data: userProfile } = useUserProfile();
  
  const isAuthenticated = !!authStore.accessToken;
  const userName = userProfile?.fullName || "Visitante";
  const userRoleText = userProfile?.role === 'ADMIN' ? 'Administrador' : 'Membro da Igreja';

  useEffect(() => {
    close();
  }, [location.pathname, close]);

  useEffect(() => {
    const handleScroll = () => {
      setScrolled(window.scrollY > 50);
    };
    window.addEventListener("scroll", handleScroll);
    handleScroll();
    return () => window.removeEventListener("scroll", handleScroll);
  }, []);

  const items = links.map((link) => (
    <RouterNavLink
      key={link.label}
      to={link.link as "/"}
      className={classes.link}
      activeProps={{ className: classes.linkActive }}
    >
      {link.label}
    </RouterNavLink>
  ));

  const mobileItems = links.map((link) => (
    <RouterNavLink
      key={link.label}
      to={link.link as "/"}
      className={classes.mobileLink}
      activeProps={{ className: classes.mobileLinkActive }}
    >
      {link.label}
    </RouterNavLink>
  ));

  const isHome = location.pathname === "/";
  const isTransparent = isHome && !scrolled && !opened;

  return (
    <header className={cx(classes.header, { [classes.transparent]: isTransparent })}>
      <Container size="xl" className={classes.inner}>
        <div className={classes.logoContainer}>
          <Burger
            opened={opened}
            onClick={toggle}
            className={classes.burger}
            size="sm"
          />
          <RouterNavLink to="/" className={classes.logoWrapper} aria-label="Home">
            <div className={classes.logo} />
          </RouterNavLink>
        </div>

        <Group gap={5} className={classes.links}>
          {items}
        </Group>

        <Group>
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
                    src={userProfile?.profileImageUrl} 
                    alt={userName} 
                    radius="xl" 
                    size={42} 
                    color="vibe-purple" 
                  />
                  
                  <div style={{ flex: 1 }} className={classes.hiddenMobile}>
                    <Text size="sm" fw={600} lh={1} mr={3}>
                      {userName}
                    </Text>
                    <Text className={classes.userEmail} mt={3}>
                      {isAuthenticated ? userRoleText : "Entrar ou Cadastrar"}
                    </Text>
                  </div>
                  <IconChevronDown size={14} stroke={1.5} className={cx(classes.hiddenMobile, classes.userMenuIcon)} />
                </Group>
              </UnstyledButton>
            </Menu.Target>
            <Menu.Dropdown>
              {isAuthenticated ? (
                <>
                  <Menu.Label>Conta</Menu.Label>
                  <Menu.Item
                    component={RouterNavLink as React.ElementType}
                    to="/perfil"
                    leftSection={<IconUser size={16} stroke={1.5} />}
                  >
                    Meu Perfil
                  </Menu.Item>
                  <Menu.Item
                    component={RouterNavLink as React.ElementType}
                    to="/perfil/ministerios"
                    leftSection={<IconBuildingChurch size={16} stroke={1.5} />}
                  >
                    Meus Ministérios
                  </Menu.Item>
                  <Menu.Item
                    component={RouterNavLink as React.ElementType}
                    to="/perfil/meus-ingressos"
                    leftSection={<IconTicket size={16} stroke={1.5} />}
                  >
                    Meus Ingressos
                  </Menu.Item>
                  {userProfile?.role === 'ADMIN' && (
                    <>
                      <Menu.Item
                        component={RouterNavLink as React.ElementType}
                        to="/admin"
                        leftSection={<IconLayoutDashboard size={16} stroke={1.5} />}
                        color="vibe-purple"
                      >
                        Painel Admin
                      </Menu.Item>
                      <Menu.Item
                        component={RouterNavLink as React.ElementType}
                        to="/admin/scanner"
                        leftSection={<IconQrcode size={16} stroke={1.5} />}
                        color="vibe-purple"
                      >
                        Check-in Scanner
                      </Menu.Item>
                    </>
                  )}
                  <Menu.Item
                    leftSection={<IconSettings size={16} stroke={1.5} />}
                  >
                    Configurações
                  </Menu.Item>
                  <Menu.Divider />
                  <Menu.Item
                    color="red"
                    leftSection={<IconLogout size={16} stroke={1.5} />}
                    onClick={() => {
                      authStore.logout();
                      queryClient.clear();
                    }}
                  >
                    Sair
                  </Menu.Item>
                </>
              ) : (
                <>
                  <Menu.Label>Acesso</Menu.Label>
                  <Menu.Item
                    component={RouterNavLink as React.ElementType}
                    to="/login"
                    leftSection={<IconUser size={16} stroke={1.5} />}
                  >
                    Fazer Login
                  </Menu.Item>
                  <Menu.Item
                    component={RouterNavLink as React.ElementType}
                    to="/register"
                    leftSection={<IconUserPlus size={16} stroke={1.5} />}
                  >
                    Cadastrar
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

      </Drawer>
    </header>
  );
}