import {
  Anchor,
  Button,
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
import { ApiError } from "@/api/client";
import classes from "./Register.module.css";

const registerSchema = z.object({
  fullName: z.string().min(3, { message: "O nome completo deve ter pelo menos 3 caracteres" }),
  email: z.email({ message: "Digite um email válido" }),
  senha: z
    .string()
    .min(6, { message: "A senha deve ter pelo menos 6 caracteres" }),
});

export function RegisterForm() {
  const navigate = useNavigate();

  const form = useForm({
    initialValues: {
      fullName: "",
      email: "",
      senha: "",
    },
    validate: (values) => {
      const resultado = registerSchema.safeParse(values);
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

  const registerMutation = useMutation({
    mutationFn: async (valores: typeof form.values) => {
      return await authApi.register(valores);
    },
    onSuccess: () => {
      navigate({ to: "/login" });
    },
    onError: (erro) => {
      console.error("Falha no registro:", erro);
      if (erro instanceof ApiError) {
        const mensagemErro = erro.message.toLowerCase();
        if (mensagemErro.includes("email") || erro.status === 409) {
          form.setFieldError("email", "Email já está em uso ou é inválido");
        } else if (mensagemErro.includes("password") || mensagemErro.includes("senha")) {
          form.setFieldError("senha", erro.message);
        } else {
          form.setFieldError("email", erro.message);
        }
      } else {
         form.setFieldError("email", "Erro de conexão ao servidor");
      }
    },
  });

  const handleRegister = (valores: typeof form.values) => {
    registerMutation.mutate(valores);
  };

  return (
    <div className={classes.wrapper}>
      <Paper className={classes.form}>
        <Title order={2} className={classes.title}>
          Crie sua conta
        </Title>

        <form onSubmit={form.onSubmit(handleRegister)}>
          <TextInput
            label="Nome Completo"
            placeholder="Seu nome completo"
            size="md"
            radius="md"
            {...form.getInputProps("fullName")}
            onChange={(event) => {
              const cleanValue = event.currentTarget.value.replace(/[^A-Za-zÀ-ÿ\s'-]/g, "");
              form.setFieldValue("fullName", cleanValue);
            }}
          />
          <TextInput
            label="Email"
            placeholder="seuemail@email.com"
            size="md"
            radius="md"
            mt="md"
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

          <Button
            type="submit"
            fullWidth
            mt="xl"
            size="md"
            radius="md"
            loading={registerMutation.isPending}
          >
            Registrar-se
          </Button>
        </form>

        <Text ta="center" mt="md">
          Já tem uma conta?{" "}
          <Anchor onClick={() => navigate({ to: "/login" })} fw={500} style={{ cursor: "pointer" }}>
            Faça login
          </Anchor>
        </Text>
      </Paper>
    </div>
  );
}
