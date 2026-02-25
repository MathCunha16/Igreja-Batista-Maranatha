import {
  Anchor,
  Button,
  Checkbox,
  Paper,
  PasswordInput,
  Text,
  TextInput,
  Title,
} from '@mantine/core';
import { useForm } from '@mantine/form';
import { useMutation } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import { z } from 'zod';
import { api } from '../api/client';
import { useAuthStore } from '../store/useAuthStore';
import classes from './Login.module.css';

const loginSchema = z.object({
  email: z
    .string()
    .min(1, { message: 'O e-mail é obrigatório' })
    .email({ message: 'Digite um email válido' }),
  senha: z
    .string()
    .min(6, { message: 'A senha deve ter pelo menos 6 caracteres' }),
  lembrarMe: z.boolean().default(false),
});

export function Login() {
  const navigate = useNavigate();
  const setAuthData = useAuthStore((state) => state.setAuthData);

  const form = useForm({
    initialValues: {
      email: '',
      senha: '',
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
      const resposta = await api.post('/auth/login', {
        email: valores.email,
        password: valores.senha,
      });
      return resposta.data;
    },
    onSuccess: (dados) => {
      setAuthData(dados.accessToken, dados.refreshToken, dados.expiresIn);
      navigate('/'); 
    },
    onError: (erro) => {
      console.error('Falha no login:', erro);
      form.setFieldError('email', 'E-mail ou senha incorretos');
      form.setFieldError('senha', 'E-mail ou senha incorretos');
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
            {...form.getInputProps('email')}
          />
          <PasswordInput
            label="Senha"
            placeholder="Sua senha"
            mt="md"
            size="md"
            radius="md"
            {...form.getInputProps('senha')}
          />
          <Checkbox
            label="Lembrar-me"
            mt="xl"
            size="md"
            {...form.getInputProps('lembrarMe', { type: 'checkbox' })}
          />
          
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
          Não tem uma conta?{' '}
          <Anchor href="#" fw={500} onClick={(event) => event.preventDefault()}>
            Crie uma conta
          </Anchor>
        </Text>
      </Paper>
    </div>
  );
}