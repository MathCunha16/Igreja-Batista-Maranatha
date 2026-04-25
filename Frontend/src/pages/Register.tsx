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
import { useNavigate } from "react-router-dom";
import { z } from "zod";
import { api } from "../api/client";
import classes from "./Register.module.css";
import axios from "axios";

const registerSchema = z.object({
  fullName: z.string().min(3, { message: "O nome completo deve ter pelo menos 3 caracteres" }),
  email: z.email({ message: "Digite um email válido" }),
  senha: z
    .string()
    .min(6, { message: "A senha deve ter pelo menos 6 caracteres" }),
});

export function Register() {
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
      const resposta = await api.post("/users", {
        fullName: valores.fullName,
        email: valores.email,
        password: valores.senha,
      });
      return resposta.data;
    },
    onSuccess: () => {
      navigate("/login");
    },
    onError: (erro) => {
      console.error("Falha no registro:", erro);

      if (axios.isAxiosError(erro) && erro.response?.data) {
        const mensagemErro = erro.response.data.message;
        const statusCode = erro.response.status;

        if (Array.isArray(mensagemErro)) {
          // Erros de validação do class-validator
          mensagemErro.forEach((msg: string) => {
            if (msg.toLowerCase().includes("email")) {
              form.setFieldError("email", msg);
            } else if (msg.toLowerCase().includes("password") || msg.toLowerCase().includes("senha")) {
              form.setFieldError("senha", msg);
            }
          });
        } else if (typeof mensagemErro === "string") {
          if (mensagemErro.toLowerCase().includes("email") || statusCode === 409) {
            form.setFieldError("email", "Email já está em uso ou é inválido");
          } else if (mensagemErro.toLowerCase().includes("password") || mensagemErro.toLowerCase().includes("senha")) {
            form.setFieldError("senha", "Senha inválida");
          } else {
            form.setFieldError("email", "Ocorreu um erro ao registrar.");
          }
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
          <Anchor onClick={() => navigate("/login")} fw={500} style={{ cursor: "pointer" }}>
            Faça login
          </Anchor>
        </Text>
      </Paper>
    </div>
  );
}
