package com.google.genai.Financas.BancoMySQL;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public class SenhaUtil {
    
    private static final String ALGORITHM = "SHA-256";
    private static final int SALT_LENGTH = 16; // 16 bytes = 128 bits
    
    /**
     * Gera um salt aleatório para a senha
     */
    public static byte[] gerarSalt() {
        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);
        return salt;
    }
    
    /**
     * Gera hash da senha combinada com salt
     */
    public static String hashSenha(String senha, byte[] salt) {
        try {
            MessageDigest md = MessageDigest.getInstance(ALGORITHM);
            md.update(salt);
            byte[] hashedSenha = md.digest(senha.getBytes());
            
            // Combina salt e hash para armazenamento
            byte[] saltedHash = new byte[SALT_LENGTH + hashedSenha.length];
            System.arraycopy(salt, 0, saltedHash, 0, SALT_LENGTH);
            System.arraycopy(hashedSenha, 0, saltedHash, SALT_LENGTH, hashedSenha.length);
            
            return Base64.getEncoder().encodeToString(saltedHash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Erro ao gerar hash da senha", e);
        }
    }
    
    /**
     * Verifica se a senha fornecida corresponde ao hash armazenado
     */
    public static boolean verificarSenha(String senha, String hashArmazenado) {
        try {
            byte[] saltedHash = Base64.getDecoder().decode(hashArmazenado);
            
            // Extrai o salt do início do hash armazenado
            byte[] salt = new byte[SALT_LENGTH];
            System.arraycopy(saltedHash, 0, salt, 0, SALT_LENGTH);
            
            // Gera o hash para comparação
            String hashParaComparar = hashSenha(senha, salt);
            
            return hashArmazenado.equals(hashParaComparar);
        } catch (IllegalArgumentException e) {
            // Caso o hash armazenado esteja em formato inválido
            return false;
        }
    }
}