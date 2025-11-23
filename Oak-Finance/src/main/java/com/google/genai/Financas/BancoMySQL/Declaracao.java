package com.google.genai.Financas.BancoMySQL;

import com.mysql.cj.jdbc.exceptions.MysqlDataTruncation;

import java.sql.*;
import java.util.regex.Pattern;

public class Declaracao {

    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");

    public String CadastraUsuario(String nome, String email, String senha) {
        // Validação dos parâmetros
        if (nome == null || nome.trim().isEmpty()) {
            return "O nome não pode ser vazio!";
        }
        if (email == null || email.trim().isEmpty()) {
            return "O email não pode ser vazio!";
        }
        if (senha == null || senha.trim().isEmpty()) {
            return "A senha não pode ser vazia!";
        }

        // Limpeza dos dados
        nome = nome.trim().replaceAll("\\s+", " ");
        email = email.trim().toLowerCase();
        senha = senha.trim();

        // Validação de formato de email
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            return "Formato de email inválido!";
        }

        // Validação do tamanho do nome
        if (nome.length() > 50) {
            return "O nome excede o limite de 50 caracteres.";
        }

        // Validação de segurança da senha
        if (senha.length() < 6) {
            return "A senha deve ter pelo menos 6 caracteres.";
        }

        // Criptografa a senha antes de armazenar
        String senhaHash = SenhaUtil.hashSenha(senha, SenhaUtil.gerarSalt());

        String sql = "INSERT INTO usuario (nome, email, senha) VALUES (?, ?, ?)";

        try (Connection conexao = Conexao.ConectaBanco();
             PreparedStatement declaracao = conexao.prepareStatement(sql)) {

            declaracao.setString(1, nome);
            declaracao.setString(2, email);
            declaracao.setString(3, senhaHash);

            int rowsAffected = declaracao.executeUpdate();
            if (rowsAffected > 0) {
                return "Um novo usuário foi cadastrado";
            } else {
                return "Falha ao cadastrar o usuário";
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            return "O email já está cadastrado.";
        } catch (MysqlDataTruncation e) {
            return "Os dados excederam o limite permitido: " + e.getMessage();
        } catch (SQLException e) {
            return "Erro no banco de dados: " + e.getMessage();
        }
    }

    public String LogarUsuario(String email, String senha) {
        // Validação dos parâmetros
        if (email == null || email.trim().isEmpty()) {
            return "Email não pode ser vazio!";
        }
        if (senha == null || senha.trim().isEmpty()) {
            return "Senha não pode ser vazia!";
        }

        email = email.trim().toLowerCase();
        senha = senha.trim();

        // Validação de formato de email
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            return "Formato de email inválido!";
        }

        String sql = "SELECT nome, senha FROM usuario WHERE email = ?";

        try (Connection conexao = Conexao.ConectaBanco();
             PreparedStatement declaracao = conexao.prepareStatement(sql)) {

            declaracao.setString(1, email);

            try (ResultSet busca = declaracao.executeQuery()) {
                if (busca.next()) {
                    String senhaHashArmazenada = busca.getString("senha");

                    // Verifica a senha usando o hash armazenado
                    if (SenhaUtil.verificarSenha(senha, senhaHashArmazenada)) {
                        return "Seja bem-vindo";
                    } else {
                        return "Senha ou email incorretos!";
                    }
                } else {
                    return "Senha ou email incorretos!";
                }
            }
        } catch (SQLNonTransientConnectionException e) {
            return "Não foi possível conectar ao banco de dados.";
        } catch (SQLTimeoutException e) {
            return "O banco de dados demorou muito para responder.";
        } catch (SQLException e) {
            return "Tivemos algum problema com o banco de dados: " + e.getMessage();
        }
    }
}