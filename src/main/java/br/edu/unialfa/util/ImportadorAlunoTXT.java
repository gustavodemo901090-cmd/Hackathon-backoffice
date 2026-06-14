package br.edu.unialfa.util;

import br.edu.unialfa.model.Aluno;
import br.edu.unialfa.service.AlunoService;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class ImportadorAlunoTXT {

    private final AlunoService alunoService;

    public ImportadorAlunoTXT(AlunoService alunoService) {
        this.alunoService = alunoService;
    }

    public record ResultadoImportacao(
            int totalLinhas,
            int importados,
            int falhas,
            List<String> erros
    ) {}

    public ResultadoImportacao importar(File arquivo) throws IOException {
        List<String> erros = new ArrayList<>();
        int importados = 0;
        int falhas = 0;
        int totalLinhas = 0;

        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new FileInputStream(arquivo), StandardCharsets.UTF_8))) {

            String linha;
            boolean primeiraLinha = true;

            while ((linha = br.readLine()) != null) {
                linha = linha.trim();

                // Ignora linhas vazias
                if (linha.isBlank()) continue;

                // Detecta e pula o cabeçalho (linha que começa com "nome" sem diferenciar maiúsculas)
                if (primeiraLinha) {
                    primeiraLinha = false;
                    if (linha.toLowerCase().startsWith("nome")) continue;
                }

                totalLinhas++;
                try {
                    alunoService.salvar(parsearLinha(linha));
                    importados++;
                } catch (Exception e) {
                    falhas++;
                    erros.add("Linha " + totalLinhas + ": " + e.getMessage());
                }
            }
        }

        if (totalLinhas == 0 && importados == 0 && falhas == 0) {
            erros.add("O arquivo nao continha dados para importar.");
        }

        return new ResultadoImportacao(totalLinhas, importados, falhas, erros);
    }

    private Aluno parsearLinha(String linha) throws Exception {
        String[] campos = linha.split(";", -1);
        if (campos.length != 5) {
            throw new Exception("Formato invalido. Esperado: nome;email;telefone;curso;periodo");
        }

        String nome        = campos[0].trim();
        String email       = campos[1].trim();
        String telefone    = TelefoneUtil.apenasDigitos(campos[2].trim());
        String curso       = campos[3].trim();
        String periodoTexto = campos[4].trim();

        if (nome.isBlank())  throw new Exception("Nome em branco.");
        if (email.isBlank()) throw new Exception("E-mail em branco.");
        if (curso.isBlank()) throw new Exception("Curso em branco.");

        int periodo;
        try {
            periodo = Integer.parseInt(periodoTexto);
        } catch (NumberFormatException e) {
            throw new Exception("Periodo invalido: '" + periodoTexto + "'. Use um numero inteiro.");
        }

        Aluno aluno = new Aluno();
        aluno.setNome(nome);
        aluno.setEmail(email);
        aluno.setTelefone(telefone);
        aluno.setCurso(curso);
        aluno.setPeriodo(periodo);
        aluno.setAptoEstagio(false);
        return aluno;
    }
}
