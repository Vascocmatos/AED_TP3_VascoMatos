package app;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.IOException;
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

import Pessoas.Genero;
import Pessoas.ListaPessoas;
import Pessoas.Pessoa;

public class TP3App extends JFrame {
    private final GestorPessoas gestor = new GestorPessoas();
    private final JTextField caminhoFicheiro = new JTextField();
    private final JLabel estado = new JLabel("Seleciona um ficheiro binário do TP2.");
    private final TabelaPessoasModel modeloTabela = new TabelaPessoasModel();
    private final TabelaPessoasModel modeloMulheres = new TabelaPessoasModel();
    private final TabelaPessoasModel modeloHomens = new TabelaPessoasModel();
    private final TabelaPessoasModel modeloNaoClassificadas = new TabelaPessoasModel();
    private final TabelaPessoasModel modeloMaiores = new TabelaPessoasModel();
    private final TabelaPessoasModel modeloMenores = new TabelaPessoasModel();
    private final JTabbedPane vistas = new JTabbedPane();

    public TP3App() {
        super("TP3 - Gestão de registos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 600);
        setLocationRelativeTo(null);
        construirInterface();
    }

    private void construirInterface() {
        JButton escolherFicheiro = criarBotao("Procurar...", this::escolherFicheiro);
        JButton carregar = criarBotao("Carregar", this::carregarFicheiro);
        JButton adicionar = criarBotao("Adicionar pessoa", this::adicionarPessoa);
        JButton ordenar = criarBotao("Ordenar por nome", this::ordenarPorNome);
        JButton ordenarData = criarBotao(
                "Ordenar por data de nascimento", this::ordenarPorDataNascimento);
        JButton separar = criarBotao("Separar por género", this::separarPorGenero);
        JButton exportar = criarBotao("Exportar...", this::exportarDados);

        JPanel controlos = new JPanel(new BorderLayout(8, 8));
        controlos.add(new JLabel("Ficheiro de dados:"), BorderLayout.WEST);
        controlos.add(caminhoFicheiro, BorderLayout.CENTER);

        JPanel botoesFicheiro = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoesFicheiro.add(escolherFicheiro);
        botoesFicheiro.add(carregar);
        controlos.add(botoesFicheiro, BorderLayout.EAST);

        JPanel acoesLista = criarPainelAcoes(
                adicionar, ordenar, ordenarData, separar, exportar);
        JTabbedPane tabelas = criarPainelTabelas();

        JPanel conteudo = new JPanel(new BorderLayout(8, 8));
        conteudo.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        conteudo.add(controlos, BorderLayout.NORTH);
        conteudo.add(tabelas, BorderLayout.CENTER);
        conteudo.add(acoesLista, BorderLayout.EAST);
        conteudo.add(estado, BorderLayout.SOUTH);
        setContentPane(conteudo);
    }

    private JPanel criarPainelAcoes(
            JButton adicionar,
            JButton ordenar,
            JButton ordenarData,
            JButton separar,
            JButton exportar) {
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
        return acoesLista;
    }

    private JTabbedPane criarPainelTabelas() {
        JTable tabelaTodos = criarTabela(modeloTabela);
        JTable tabelaMulheres = criarTabela(modeloMulheres);
        JTable tabelaHomens = criarTabela(modeloHomens);
        JTable tabelaNaoClassificadas = criarTabela(modeloNaoClassificadas);
        JTable tabelaMaiores = criarTabela(modeloMaiores);
        JTable tabelaMenores = criarTabela(modeloMenores);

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
        return vistas;
    }

    private JTable criarTabela(TabelaPessoasModel modelo) {
        JTable tabela = new JTable(modelo);
        tabela.setFillsViewportHeight(true);
        return tabela;
    }

    private JButton criarBotao(String texto, Runnable acao) {
        JButton botao = new JButton(texto);
        botao.addActionListener(evento -> acao.run());
        return botao;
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

        if (gestor.temAlteracoesNaoGuardadas()) {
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
            ListaPessoas carregadas = gestor.carregar(Paths.get(caminho));
            modeloTabela.setPessoas(carregadas);
            atualizarTabelasIdade();
            limparSeparacao();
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
        Pessoa pessoa = DialogoPessoa.mostrar(this);
        if (pessoa == null) {
            return;
        }
        gestor.adicionarPessoa(pessoa);
        modeloTabela.setPessoas(gestor.getPessoas());
        atualizarTabelasIdade();
        atualizarTabelasGenero();
        estado.setText("Pessoa adicionada (ainda não gravada). Total: "
                + modeloTabela.getRowCount() + "."
                + (gestor.temSeparacao() ? " Separação atualizada." : ""));
    }

    private void ordenarPorNome() {
        gestor.ordenarPorNome();
        atualizarTabelas();
        estado.setText("Lista ordenada por nome. Total: "
                + modeloTabela.getRowCount() + ".");
    }

    private void ordenarPorDataNascimento() {
        gestor.ordenarPorDataNascimento();
        atualizarTabelas();
        estado.setText("Lista ordenada por data de nascimento. Total: "
                + modeloTabela.getRowCount() + ".");
    }

    private void separarPorGenero() {
        try {
            Genero genero = gestor.separarPorGenero();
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
        if (!gestor.temSeparacao()) {
            separarPorGenero();
            if (!gestor.temSeparacao()) {
                return;
            }
        }
        Path pastaExportacao = DialogoExportacao.mostrar(this, gestor);
        if (pastaExportacao != null) {
            estado.setText("Exportação concluída para: " + pastaExportacao);
        }
    }

    private void atualizarTabelas() {
        modeloTabela.atualizar();
        atualizarTabelasIdade();
        atualizarSeparacao();
    }

    private void atualizarSeparacao() {
        if (gestor.temSeparacao()) {
            atualizarTabelasGenero();
        }
    }

    private void atualizarTabelasGenero() {
        Genero genero = gestor.getGenero();
        if (genero == null) {
            return;
        }
        modeloMulheres.setPessoas(genero.getMulheres());
        modeloHomens.setPessoas(genero.getHomens());
        modeloNaoClassificadas.setPessoas(genero.getNaoClassificadas());
    }

    private void atualizarTabelasIdade() {
        ListaPessoas maiores = gestor.maioresDeIdade();
        ListaPessoas menores = gestor.menoresDeIdade();
        modeloMaiores.setPessoas(maiores);
        modeloMenores.setPessoas(menores);
        vistas.setTitleAt(3, "Maiores de 18 anos (" + maiores.tamanho() + ")");
        vistas.setTitleAt(4, "Menores de 18 anos (" + menores.tamanho() + ")");
    }

    private void limparSeparacao() {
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
}
