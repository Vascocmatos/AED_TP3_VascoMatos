import Pessoas.DataNascimento;
import Pessoas.Genero;
import Pessoas.ListaPessoas;
import Pessoas.Pessoa;
import R_W.Escrita;
import R_W.Leitura;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;

public class TP3App extends JFrame {
    private final JTextField caminhoFicheiro = new JTextField();
    private final JLabel estado = new JLabel("Seleciona um ficheiro binário do TP2.");
    private final TabelaPessoasModel modeloTabela = new TabelaPessoasModel();
    private final TabelaPessoasModel modeloMulheres = new TabelaPessoasModel();
    private final TabelaPessoasModel modeloHomens = new TabelaPessoasModel();
    private final TabelaPessoasModel modeloNaoClassificadas = new TabelaPessoasModel();
    private final TabelaPessoasModel modeloMaiores = new TabelaPessoasModel();
    private final TabelaPessoasModel modeloMenores = new TabelaPessoasModel();
    private final JTabbedPane vistas = new JTabbedPane();
    private final Leitura leitura = new Leitura();
    private boolean alteracoesNaoGuardadas;
    private Genero genero;
    private Path ficheiroCarregado;

    public TP3App() {
        super("TP3 - Gestão de registos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 600);
        setLocationRelativeTo(null);

        JButton escolherFicheiro = new JButton("Procurar...");
        escolherFicheiro.addActionListener(evento -> escolherFicheiro());

        JButton carregar = new JButton("Carregar");
        carregar.addActionListener(evento -> carregarFicheiro());

        JButton adicionar = new JButton("Adicionar pessoa");
        adicionar.addActionListener(evento -> adicionarPessoa());

        JButton ordenar = new JButton("Ordenar por nome");
        ordenar.addActionListener(evento -> ordenarPorNome());

        JButton ordenarData = new JButton("Ordenar por data de nascimento");
        ordenarData.addActionListener(evento -> ordenarPorDataNascimento());

        JButton separar = new JButton("Separar por género");
        separar.addActionListener(evento -> separarPorGenero());

        JButton exportar = new JButton("Exportar...");
        exportar.addActionListener(evento -> exportarDados());

        JPanel controlos = new JPanel(new BorderLayout(8, 8));
        controlos.add(new JLabel("Ficheiro de dados:"), BorderLayout.WEST);
        controlos.add(caminhoFicheiro, BorderLayout.CENTER);

        JPanel botoesFicheiro = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoesFicheiro.add(escolherFicheiro);
        botoesFicheiro.add(carregar);
        controlos.add(botoesFicheiro, BorderLayout.EAST);

        JPanel acoesLista = new JPanel();
        acoesLista.setLayout(new BoxLayout(acoesLista, BoxLayout.Y_AXIS));
        acoesLista.setBorder(BorderFactory.createTitledBorder("Ações"));
        prepararBotaoAcao(adicionar);
        prepararBotaoAcao(ordenar);
        prepararBotaoAcao(ordenarData);
        prepararBotaoAcao(separar);
        prepararBotaoAcao(exportar);
        acoesLista.add(adicionar);
        acoesLista.add(Box.createVerticalStrut(8));
        acoesLista.add(ordenar);
        acoesLista.add(Box.createVerticalStrut(8));
        acoesLista.add(ordenarData);
        acoesLista.add(Box.createVerticalStrut(8));
        acoesLista.add(separar);
        acoesLista.add(Box.createVerticalGlue());
        acoesLista.add(exportar);

        JTable tabelaTodos = new JTable(modeloTabela);
        JTable tabelaMulheres = new JTable(modeloMulheres);
        JTable tabelaHomens = new JTable(modeloHomens);
        JTable tabelaNaoClassificadas = new JTable(modeloNaoClassificadas);
        JTable tabelaMaiores = new JTable(modeloMaiores);
        JTable tabelaMenores = new JTable(modeloMenores);
        tabelaTodos.setFillsViewportHeight(true);
        tabelaMulheres.setFillsViewportHeight(true);
        tabelaHomens.setFillsViewportHeight(true);
        tabelaNaoClassificadas.setFillsViewportHeight(true);
        tabelaMaiores.setFillsViewportHeight(true);
        tabelaMenores.setFillsViewportHeight(true);

        JScrollPane vistaMulheres = new JScrollPane(tabelaMulheres);
        vistaMulheres.setBorder(BorderFactory.createTitledBorder("Mulheres"));
        JScrollPane vistaHomens = new JScrollPane(tabelaHomens);
        vistaHomens.setBorder(BorderFactory.createTitledBorder("Homens"));
        JSplitPane tabelasGenero = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT, vistaMulheres, vistaHomens);
        tabelasGenero.setResizeWeight(0.5);

        vistas.addTab("Todos", new JScrollPane(tabelaTodos));
        vistas.addTab("Mulheres e homens", tabelasGenero);
        vistas.addTab("Não classificados", new JScrollPane(tabelaNaoClassificadas));
        vistas.addTab("Maiores de 18 anos", new JScrollPane(tabelaMaiores));
        vistas.addTab("Menores de 18 anos", new JScrollPane(tabelaMenores));
        vistas.setEnabledAt(1, false);
        vistas.setEnabledAt(2, false);

        JPanel conteudo = new JPanel(new BorderLayout(8, 8));
        conteudo.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        conteudo.add(controlos, BorderLayout.NORTH);
        conteudo.add(vistas, BorderLayout.CENTER);
        conteudo.add(acoesLista, BorderLayout.EAST);
        conteudo.add(estado, BorderLayout.SOUTH);

        setContentPane(conteudo);
    }

    private void escolherFicheiro() {
        JFileChooser seletor = new JFileChooser();
        if (seletor.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            caminhoFicheiro.setText(seletor.getSelectedFile().getAbsolutePath());
        }
    }

    private void carregarFicheiro() {
        String caminho = caminhoFicheiro.getText().trim();
        if (caminho.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Indica ou procura um ficheiro.",
                    "Ficheiro em falta",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (alteracoesNaoGuardadas) {
            int substituir = JOptionPane.showConfirmDialog(
                    this,
                    "Carregar outro ficheiro vai descartar as pessoas adicionadas. Continuar?",
                    "Alterações por guardar",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (substituir != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {
            ListaPessoas carregadas = leitura.leitura(caminho);
            modeloTabela.setPessoas(carregadas);
            atualizarTabelasIdade();
            limparSeparacao();
            ficheiroCarregado = Paths.get(caminho).toAbsolutePath().normalize();
            alteracoesNaoGuardadas = false;
            estado.setText(carregadas.tamanho() + " registo(s) carregado(s).");
        } catch (IOException e) {
            estado.setText("Não foi possível carregar o ficheiro.");
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Erro ao carregar",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void adicionarPessoa() {
        JTextField nome = new JTextField();
        JTextField dataNascimento = new JTextField();
        JTextField numero = new JTextField();

        JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 8));
        formulario.add(new JLabel("Nome completo:"));
        formulario.add(nome);
        formulario.add(new JLabel("Data de nascimento (DD/MM/AAAA):"));
        formulario.add(dataNascimento);
        formulario.add(new JLabel("Número:"));
        formulario.add(numero);

        while (true) {
            int opcao = JOptionPane.showConfirmDialog(
                    this,
                    formulario,
                    "Adicionar pessoa",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (opcao != JOptionPane.OK_OPTION) {
                return;
            }

            try {
                String nomeCompleto = nome.getText().trim();
                if (nomeCompleto.isEmpty()) {
                    throw new IllegalArgumentException("O nome não pode estar vazio.");
                }

                String data = dataNascimento.getText().trim();
                DataNascimento.converter(data);

                String identificador = numero.getText().trim();
                Integer.parseInt(identificador);

                Pessoa pessoa = new Pessoa(nomeCompleto, data, identificador);
                if (genero != null) {
                    genero.adicionarPessoa(pessoa);
                }
                modeloTabela.adicionarPessoa(pessoa);
                atualizarTabelasIdade();
                atualizarTabelasGenero();
                alteracoesNaoGuardadas = true;
                estado.setText("Pessoa adicionada (ainda não gravada). Total: "
                        + modeloTabela.getRowCount() + "."
                        + (genero == null ? "" : " Separação atualizada."));
                return;
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(
                        this,
                        "Não foi possível adicionar a pessoa: " + e.getMessage(),
                        "Dados inválidos",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void ordenarPorNome() {
        modeloTabela.ordenarPorNome();
        atualizarTabelasIdade();
        atualizarSeparacao();
        if (modeloTabela.getRowCount() > 1) {
            alteracoesNaoGuardadas = true;
        }
        estado.setText("Lista ordenada por nome. Total: "
                + modeloTabela.getRowCount() + ".");
    }

    private void ordenarPorDataNascimento() {
        modeloTabela.ordenarPorDataNascimento();
        atualizarTabelasIdade();
        atualizarSeparacao();
        if (modeloTabela.getRowCount() > 1) {
            alteracoesNaoGuardadas = true;
        }
        estado.setText("Lista ordenada por data de nascimento. Total: "
                + modeloTabela.getRowCount() + ".");
    }

    private void separarPorGenero() {
        try {
            Genero separacao = new Genero();
            separacao.organizar(modeloTabela.getPessoas());
            genero = separacao;
            atualizarTabelasGenero();
            vistas.setEnabledAt(1, true);
            vistas.setEnabledAt(2, true);
            vistas.setSelectedIndex(1);
            estado.setText("Separação concluída: "
                    + genero.getMulheres().tamanho() + " mulheres, "
                    + genero.getHomens().tamanho() + " homens e "
                    + genero.getNaoClassificadas().tamanho()
                    + " não classificados.");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Erro ao separar registos",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportarDados() {
        if (genero == null) {
            separarPorGenero();
            if (genero == null) {
                return;
            }
        }

        JTextField pasta = new JTextField(Paths.get("output").toString(), 24);
        JTextField todos = new JTextField("todos.bin", 24);
        JTextField mulheres = new JTextField("mulheres.bin", 24);
        JTextField homens = new JTextField("homens.bin", 24);

        JPanel pastaDestino = new JPanel(new BorderLayout(8, 0));
        pastaDestino.add(pasta, BorderLayout.CENTER);
        JButton procurarPasta = new JButton("Procurar...");
        procurarPasta.addActionListener(evento -> escolherPasta(pasta));
        pastaDestino.add(procurarPasta, BorderLayout.EAST);

        JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 8));
        formulario.add(new JLabel("Pasta destino:"));
        formulario.add(pastaDestino);
        formulario.add(new JLabel("Ficheiro completo:"));
        formulario.add(todos);
        formulario.add(new JLabel("Ficheiro de mulheres:"));
        formulario.add(mulheres);
        formulario.add(new JLabel("Ficheiro de homens:"));
        formulario.add(homens);

        while (true) {
            int opcao = JOptionPane.showConfirmDialog(
                    this,
                    formulario,
                    "Exportar registos",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (opcao != JOptionPane.OK_OPTION) {
                return;
            }

            try {
                Path pastaExportacao = obterPastaDestino(pasta);
                Path destinoTodos = pastaExportacao.resolve(obterNomeFicheiro(todos));
                Path destinoMulheres = pastaExportacao.resolve(obterNomeFicheiro(mulheres));
                Path destinoHomens = pastaExportacao.resolve(obterNomeFicheiro(homens));
                validarDestinos(destinoTodos, destinoMulheres, destinoHomens);

                String existentes = listarFicheirosExistentes(
                        destinoTodos, destinoMulheres, destinoHomens);
                if (!existentes.isEmpty()) {
                    int substituir = JOptionPane.showConfirmDialog(
                            this,
                            "Estes ficheiros já existem. Queres substituí-los?\n" + existentes,
                            "Confirmar substituição",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE);
                    if (substituir != JOptionPane.YES_OPTION) {
                        return;
                    }
                }

                Files.createDirectories(pastaExportacao);
                Escrita escrita = new Escrita();
                escrita.escrever(modeloTabela.getPessoas(), destinoTodos);
                escrita.escrever(genero.getMulheres(), destinoMulheres);
                escrita.escrever(genero.getHomens(), destinoHomens);
                alteracoesNaoGuardadas = false;
                estado.setText("Exportação concluída para: " + pastaExportacao);
                return;
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(
                        this,
                        "Destino inválido: " + e.getMessage(),
                        "Não foi possível exportar",
                        JOptionPane.ERROR_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(
                        this,
                        "A exportação não ficou completa. Alguns ficheiros podem já ter sido escritos.\n"
                                + e.getMessage(),
                        "Erro ao exportar",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
    }

    private void escolherPasta(JTextField campo) {
        JFileChooser seletor = new JFileChooser();
        seletor.setDialogTitle("Escolher pasta de exportação");
        seletor.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        File pastaAtual = new File(campo.getText());
        if (pastaAtual.isDirectory()) {
            seletor.setCurrentDirectory(pastaAtual);
        }
        if (seletor.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            campo.setText(seletor.getSelectedFile().getAbsolutePath());
        }
    }

    private Path obterPastaDestino(JTextField campo) {
        String caminho = campo.getText().trim();
        if (caminho.isEmpty()) {
            throw new IllegalArgumentException("Indica a pasta de destino.");
        }
        return Paths.get(caminho).toAbsolutePath().normalize();
    }

    private String obterNomeFicheiro(JTextField campo) {
        String nome = campo.getText().trim();
        if (nome.isEmpty()) {
            throw new IllegalArgumentException("Indica um nome para cada ficheiro.");
        }
        Path caminho = Paths.get(nome);
        if (caminho.isAbsolute() || caminho.getNameCount() != 1
                || ".".equals(nome) || "..".equals(nome)) {
            throw new IllegalArgumentException(
                    "Indica apenas o nome do ficheiro, sem pastas.");
        }
        return nome;
    }

    private void validarDestinos(Path todos, Path mulheres, Path homens) {
        if (mesmoFicheiro(todos, mulheres)
                || mesmoFicheiro(todos, homens)
                || mesmoFicheiro(mulheres, homens)) {
            throw new IllegalArgumentException(
                    "Cada conjunto tem de ser guardado num ficheiro diferente.");
        }
        if (ficheiroCarregado != null
                && (mesmoFicheiro(todos, ficheiroCarregado)
                || mesmoFicheiro(mulheres, ficheiroCarregado)
                || mesmoFicheiro(homens, ficheiroCarregado))) {
            throw new IllegalArgumentException(
                    "Não podes substituir o ficheiro de entrada durante a exportação.");
        }
    }

    private boolean mesmoFicheiro(Path primeiro, Path segundo) {
        return primeiro.toString().equalsIgnoreCase(segundo.toString());
    }

    private String listarFicheirosExistentes(Path... destinos) {
        StringBuilder existentes = new StringBuilder();
        for (Path destino : destinos) {
            if (Files.exists(destino)) {
                existentes.append(destino).append(System.lineSeparator());
            }
        }
        return existentes.toString();
    }

    private void atualizarSeparacao() {
        if (genero != null) {
            genero.organizar(modeloTabela.getPessoas());
            atualizarTabelasGenero();
        }
    }

    private void atualizarTabelasGenero() {
        if (genero == null) {
            return;
        }
        modeloMulheres.setPessoas(genero.getMulheres());
        modeloHomens.setPessoas(genero.getHomens());
        modeloNaoClassificadas.setPessoas(genero.getNaoClassificadas());
    }

    private void atualizarTabelasIdade() {
        ListaPessoas pessoas = modeloTabela.getPessoas();
        ListaPessoas maiores = pessoas.maioresDeIdade();
        ListaPessoas menores = pessoas.menoresDeIdade();
        modeloMaiores.setPessoas(maiores);
        modeloMenores.setPessoas(menores);
        vistas.setTitleAt(3, "Maiores de 18 anos (" + maiores.tamanho() + ")");
        vistas.setTitleAt(4, "Menores de 18 anos (" + menores.tamanho() + ")");
    }

    private void limparSeparacao() {
        genero = null;
        modeloMulheres.setPessoas(new ListaPessoas());
        modeloHomens.setPessoas(new ListaPessoas());
        modeloNaoClassificadas.setPessoas(new ListaPessoas());
        vistas.setEnabledAt(1, false);
        vistas.setEnabledAt(2, false);
        vistas.setSelectedIndex(0);
    }

    private void prepararBotaoAcao(JButton botao) {
        botao.setAlignmentX(Component.LEFT_ALIGNMENT);
        botao.setMaximumSize(new Dimension(220, botao.getPreferredSize().height));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TP3App().setVisible(true));
    }

    private static class TabelaPessoasModel extends AbstractTableModel {
        private final String[] colunas = {"Nome", "Data de nascimento", "Número"};
        private ListaPessoas pessoas = new ListaPessoas();

        public void setPessoas(ListaPessoas pessoas) {
            this.pessoas = pessoas;
            fireTableDataChanged();
        }

        public ListaPessoas getPessoas() {
            return pessoas;
        }

        public void adicionarPessoa(Pessoa pessoa) {
            int linha = pessoas.tamanho();
            pessoas.adicionarPessoa(pessoa);
            fireTableRowsInserted(linha, linha);
        }

        public void ordenarPorNome() {
            pessoas.ordenarPorNome();
            fireTableDataChanged();
        }

        public void ordenarPorDataNascimento() {
            pessoas.ordenarPorDataNascimento();
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return pessoas.tamanho();
        }

        @Override
        public int getColumnCount() {
            return colunas.length;
        }

        @Override
        public String getColumnName(int coluna) {
            return colunas[coluna];
        }

        @Override
        public Object getValueAt(int linha, int coluna) {
            Pessoa pessoa = pessoas.getPessoa(linha);
            switch (coluna) {
                case 0:
                    return pessoa.getNome();
                case 1:
                    return pessoa.getDataNascimento();
                case 2:
                    return pessoa.getNumero();
                default:
                    throw new IndexOutOfBoundsException("Coluna inválida: " + coluna);
            }
        }
    }
}
