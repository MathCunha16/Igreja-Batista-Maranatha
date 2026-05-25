import { Anchor, Button, Paper, Text, TextInput, Title } from "@mantine/core";
import { useForm } from "@mantine/form";
import { useMutation } from "@tanstack/react-query";
import { useNavigate } from "@tanstack/react-router";
import { z } from "zod";
import { authApi } from "../api/authApi";
import classes from "./Login.module.css";
import { ApiError } from "@/api/client";
import { notifications } from "@mantine/notifications";

const forgotPasswordSchema = z.object({
  email: z.email({ message: "Digite um email válido" }),
});

export function ForgotPasswordForm() {
  const navigate = useNavigate();

  const form = useForm({
    initialValues: {
      email: "",
    },
    validate: (values) => {
      const resultado = forgotPasswordSchema.safeParse(values);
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

  const mutation = useMutation({
    mutationFn: async (valores: typeof form.values) => {
      return await authApi.forgotPassword(valores.email);
    },
    onSuccess: () => {
      notifications.show({
        title: "Sucesso",
        message: "E-mail de recuperação enviado com sucesso!",
        color: "green",
      });
      navigate({ to: "/login" });
    },
    onError: (erro) => {
      console.error("Falha ao recuperar senha:", erro);
      if (erro instanceof ApiError) {
        form.setFieldError("email", erro.message);
      } else {
        form.setFieldError(
          "email",
          "Ocorreu um erro ao tentar recuperar a senha.",
        );
      }
    },
  });

  const handleSubmit = (valores: typeof form.values) => {
    mutation.mutate(valores);
  };

  return (
    <div className={classes.wrapper}>
      <Paper className={classes.form}>
        <Title order={2} className={classes.title}>
          Recuperar Senha
        </Title>
        <Text ta="center" mt="md" mb="xl" c="dimmed">
          Digite seu e-mail para receber um link de recuperação.
        </Text>

        <form onSubmit={form.onSubmit(handleSubmit)}>
          <TextInput
            label="Email"
            placeholder="seuemail@email.com"
            size="md"
            radius="md"
            {...form.getInputProps("email")}
          />

          <Button
            type="submit"
            fullWidth
            mt="xl"
            size="md"
            radius="md"
            loading={mutation.isPending}
          >
            Enviar Link
          </Button>
        </form>

        <Text ta="center" mt="md">
          Lembrou a senha?{" "}
          <Anchor
            component="button"
            type="button"
            onClick={() => navigate({ to: "/login" })}
            fw={500}
          >
            Fazer login
          </Anchor>
        </Text>
      </Paper>
    </div>
  );
}
