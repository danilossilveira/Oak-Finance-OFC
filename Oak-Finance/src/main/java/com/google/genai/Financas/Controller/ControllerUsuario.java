package com.google.genai.Financas.Controller;

import com.google.genai.Financas.BancoMySQL.Declaracao;
import com.google.genai.Financas.Modelos.Usuario;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin("*")
@RequestMapping("/usuarios")
public class ControllerUsuario {
    private final Declaracao declaracao = new Declaracao();

    @PostMapping("/cadastrar")
    public ResponseEntity<String> cadastrar(@RequestBody Usuario usuario) {
        String resposta = declaracao.CadastraUsuario(usuario.nome(), usuario.email(), usuario.senha());
        return ResponseEntity.ok(resposta);
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody Usuario usuario) {
        String resposta = declaracao.LogarUsuario(usuario.email(), usuario.senha());
        return ResponseEntity.ok(resposta);
    }

    @GetMapping("/{email}")
    public ResponseEntity<Map<String, Object>> getUsuario(@PathVariable String email) {
        try {
            // Consulta direta no banco para obter informações do usuário
            String sql = "SELECT nome, email FROM usuario WHERE email = ?";

            try (Connection conexao = com.google.genai.Financas.BancoMySQL.Conexao.ConectaBanco();
                 PreparedStatement stmt = conexao.prepareStatement(sql)) {

                stmt.setString(1, email);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        Map<String, Object> usuario = new HashMap<>();
                        usuario.put("nome", rs.getString("nome"));
                        usuario.put("email", rs.getString("email"));

                        return ResponseEntity.ok(usuario);
                    } else {
                        return ResponseEntity.notFound().build();
                    }
                }
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout() {
        // Em uma aplicação real com sessão, aqui seria onde invalidaríamos a sessão
        // No nosso caso, apenas retornamos uma confirmação
        return ResponseEntity.ok("Logout realizado com sucesso");
    }
}
