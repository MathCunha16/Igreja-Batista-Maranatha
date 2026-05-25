import {
  Anchor,
  Button,
  Checkbox,
  Group,
  Paper,
  PasswordInput,
  Text,
  TextInput,
  Title,
} from "@mantine/core";
import { useForm } from "@mantine/form";
import { useMutation } from "@tanstack/react-query";
import { useNavigate } from "@tanstack/react-router";
import { z } from "zod";
import { authApi } from "../api/authApi";
import { useAuthStore } from "@/store/useAuthStore";
import classes from "./Login.module.css";
import { ApiError } from "@/api/client";

const loginSchema = z.object({
  email: z.email({ message: "Digite um email válido" }),
  senha: z
    .string()
    .min(6, { message: "A senha deve ter pelo menos 6 caracteres" }),
  lembrarMe: z.boolean().default(false),
});

export function LoginForm() {
  const navigate = useNavigate();
  const setAuthData = useAuthStore((state) => state.setAuthData);

  const form = useForm({
    initialValues: {
      email: "",
      senha: "",
      lembrarMe: false,
    },
    validate: (values) => {
      const resultado = loginSchema.safeParse(values);
      if (resultado.success) {
        return {};
      }

      const errosFormatados: Record<string, string> = {};
      resultado.error.issues.forEach((issue) => {
        const nomeDoCampo = String(issue.path[0]);
        if (!errosFormatados[nomeDoCampo]) {
          errosFormatados[nomeDoCampo] = issue.message;
        }
      });
      return errosFormatados;
    },
  });

  const loginMutation = useMutation({
    mutationFn: async (valores: typeof form.values) => {
      return await authApi.login({ email: valores.email, senha: valores.senha });
    },
    onSuccess: (dados) => {
      setAuthData(dados.accessToken, dados.refreshToken, dados.expiresIn);
      navigate({ to: "/" });
    },
    onError: (erro) => {
      console.error("Falha no login:", erro);
      if (erro instanceof ApiError) {
         form.setFieldError("email", erro.message);
      } else {
         form.setFieldError("email", "E-mail ou senha incorretos");
         form.setFieldError("senha", "E-mail ou senha incorretos");
      }
    },
  });

  const handleLogin = (valores: typeof form.values) => {
    loginMutation.mutate(valores);
  };

  return (
    <div className={classes.wrapper}>
      <Paper className={classes.form}>
        <Title order={2} className={classes.title}>
          Bem vindo de volta!
        </Title>

        <form onSubmit={form.onSubmit(handleLogin)}>
          <TextInput
            label="Email"
            placeholder="seuemail@email.com"
            size="md"
            radius="md"
            {...form.getInputProps("email")}
          />
          <PasswordInput
            label="Senha"
            placeholder="Sua senha"
            mt="md"
            size="md"
            radius="md"
            {...form.getInputProps("senha")}
          />
          <Group justify="space-between" mt="xl">
            <Checkbox
              label="Lembrar-me"
              size="md"
              {...form.getInputProps("lembrarMe", { type: "checkbox" })}
            />
            <Anchor component="button" type="button" onClick={() => navigate({ to: "/recuperar-senha" })} size="sm" fw={500}>
              Esqueceu a senha?
            </Anchor>
          </Group>

          <Button
            type="submit"
            fullWidth
            mt="xl"
            size="md"
            radius="md"
            loading={loginMutation.isPending}
          >
            Entrar
          </Button>
        </form>

        <Text ta="center" mt="md">
          Não tem uma conta?{" "}
          <Anchor onClick={() => navigate({ to: "/register" })} fw={500} style={{ cursor: "pointer" }}>
            Crie uma conta
          </Anchor>
        </Text>
      </Paper>
    </div>
  );
}
