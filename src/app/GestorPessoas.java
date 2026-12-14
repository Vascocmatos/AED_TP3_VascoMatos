package app;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import Pessoas.Genero;
import Pessoas.ListaPessoas;
import Pessoas.Pessoa;
import R_W.Escrita;
import R_W.Leitura;

public class GestorPessoas {
    private final Leitura leitura = new Leitura();
    private final Escrita escrita = new Escrita();
    private ListaPessoas pessoas = new ListaPessoas();
    private Genero genero;
    private Path ficheiroCarregado;
    private boolean alteracoesNaoGuardadas;

    public ListaPessoas carregar(Path ficheiro) throws IOException {
        ListaPessoas carregadas = leitura.leitura(ficheiro.toString());
        pessoas = carregadas;
        ficheiroCarregado = ficheiro.toAbsolutePath().normalize();
        genero = null;
        alteracoesNaoGuardadas = false;
        return pessoas;
    }

    public void adicionarPessoa(Pessoa pessoa) {
        if (genero != null) {
            genero.adicionarPessoa(pessoa);
        }
        pessoas.adicionarPessoa(pessoa);
        alteracoesNaoGuardadas = true;
    }

    public void ordenarPorNome() {
        pessoas.ordenarPorNome();
        atualizarSeparacao();
        marcarAlteracoesSeExistiremRegistos();
    }

    public void ordenarPorDataNascimento() {
        pessoas.ordenarPorDataNascimento();
        atualizarSeparacao();
        marcarAlteracoesSeExistiremRegistos();
    }

    public Genero separarPorGenero() throws IOException {
        Genero novaSeparacao = new Genero();
        novaSeparacao.organizar(pessoas);
        genero = novaSeparacao;
        return genero;
    }

    public Path[] prepararDestinos(Path pasta, String... nomesFicheiros) {
        if (nomesFicheiros == null || nomesFicheiros.length != 3) {
            throw new IllegalArgumentException(
                    "Indica os nomes dos três ficheiros de exportação.");
        }

        Path[] destinos = new Path[nomesFicheiros.length];
        for (int i = 0; i < nomesFicheiros.length; i++) {
            String nome = nomesFicheiros[i] == null
                    ? "" : nomesFicheiros[i].trim();
            if (nome.isEmpty()) {
                throw new IllegalArgumentException(
                        "Indica um nome para cada ficheiro.");
            }

            Path caminho = Paths.get(nome);
            if (caminho.isAbsolute() || caminho.getNameCount() != 1
                    || ".".equals(nome) || "..".equals(nome)) {
                throw new IllegalArgumentException(
                        "Indica apenas o nome do ficheiro, sem pastas.");
            }
            destinos[i] = pasta.resolve(caminho).toAbsolutePath().normalize();
        }

        validarDestinos(destinos);
        return destinos;
    }

    public void exportar(Path[] destinos) throws IOException {
        if (genero == null) {
            throw new IllegalStateException(
                    "É necessário separar os registos antes da exportação.");
        }
        validarDestinos(destinos);
        Files.createDirectories(destinos[0].getParent());
        escrita.escrever(pessoas, destinos[0]);
        escrita.escrever(genero.getMulheres(), destinos[1]);
        escrita.escrever(genero.getHomens(), destinos[2]);
        alteracoesNaoGuardadas = false;
    }

    public ListaPessoas getPessoas() {
        return pessoas;
    }

    public Genero getGenero() {
        return genero;
    }

    public ListaPessoas maioresDeIdade() {
        return pessoas.maioresDeIdade();
    }

    public ListaPessoas menoresDeIdade() {
        return pessoas.menoresDeIdade();
    }

    public boolean temSeparacao() {
        return genero != null;
    }

    public boolean temAlteracoesNaoGuardadas() {
        return alteracoesNaoGuardadas;
    }

    private void marcarAlteracoesSeExistiremRegistos() {
        if (pessoas.tamanho() > 1) {
            alteracoesNaoGuardadas = true;
        }
    }

    private void atualizarSeparacao() {
        if (genero != null) {
            genero.organizar(pessoas);
        }
    }

    private void validarDestinos(Path[] destinos) {
        if (destinos == null || destinos.length != 3) {
            throw new IllegalArgumentException(
                    "A exportação requer três ficheiros de destino.");
        }
        for (int i = 0; i < destinos.length; i++) {
            if (destinos[i] == null) {
                throw new IllegalArgumentException(
                        "O destino de exportação não pode estar vazio.");
            }
            for (int j = i + 1; j < destinos.length; j++) {
                if (mesmoFicheiro(destinos[i], destinos[j])) {
                    throw new IllegalArgumentException(
                            "Cada conjunto tem de ser guardado num ficheiro diferente.");
                }
            }
        }

        if (ficheiroCarregado != null) {
            for (Path destino : destinos) {
                if (mesmoFicheiro(destino, ficheiroCarregado)) {
                    throw new IllegalArgumentException(
                            "Não podes substituir o ficheiro de entrada durante a exportação.");
                }
            }
        }
    }

    private boolean mesmoFicheiro(Path primeiro, Path segundo) {
        Path caminhoPrimeiro = primeiro.toAbsolutePath().normalize();
        Path caminhoSegundo = segundo.toAbsolutePath().normalize();
        return caminhoPrimeiro.toString().equalsIgnoreCase(caminhoSegundo.toString());
    }
}
