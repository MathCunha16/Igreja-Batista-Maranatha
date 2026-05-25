import {
  Button,
  Paper,
  PasswordInput,
  Text,
  Title,
} from "@mantine/core";
import { useForm } from "@mantine/form";
import { useMutation } from "@tanstack/react-query";
import { useNavigate } from "@tanstack/react-router";
import { z } from "zod";
import { authApi } from "../api/authApi";
import classes from "./Login.module.css";
import { ApiError } from "@/api/client";
import { notifications } from "@mantine/notifications";

const resetPasswordSchema = z.object({
  novaSenha: z
    .string()
    .min(6, { message: "A senha deve ter pelo menos 6 caracteres" }),
  confirmarSenha: z.string(),
}).refine((data) => data.novaSenha === data.confirmarSenha, {
  message: "As senhas não coincidem",
  path: ["confirmarSenha"],
});

export function ResetPasswordForm({ token }: { token: string }) {
  const navigate = useNavigate();

  const form = useForm({
    initialValues: {
      novaSenha: "",
      confirmarSenha: "",
    },
    validate: (values) => {
      const resultado = resetPasswordSchema.safeParse(values);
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
      return await authApi.resetPassword({ token, newPassword: valores.novaSenha });
    },
    onSuccess: () => {
      notifications.show({
        title: "Sucesso",
        message: "Senha redefinida com sucesso!",
        color: "green",
      });
      navigate({ to: "/login" });
    },
    onError: (erro) => {
      console.error("Falha ao redefinir senha:", erro);
      if (erro instanceof ApiError) {
        form.setFieldError("novaSenha", erro.message);
      } else {
        form.setFieldError("novaSenha", "Ocorreu um erro ao tentar redefinir a senha.");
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
          Redefinir Senha
        </Title>
        <Text ta="center" mt="md" mb="xl" c="dimmed">
          Crie uma nova senha para sua conta.
        </Text>

        <form onSubmit={form.onSubmit(handleSubmit)}>
          <PasswordInput
            label="Nova Senha"
            placeholder="Sua nova senha"
            size="md"
            radius="md"
            {...form.getInputProps("novaSenha")}
          />
          <PasswordInput
            label="Confirmar Nova Senha"
            placeholder="Confirme sua nova senha"
            mt="md"
            size="md"
            radius="md"
            {...form.getInputProps("confirmarSenha")}
          />

          <Button
            type="submit"
            fullWidth
            mt="xl"
            size="md"
            radius="md"
            loading={mutation.isPending}
          >
            Redefinir Senha
          </Button>
        </form>
      </Paper>
    </div>
  );
}
