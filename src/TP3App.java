import Pessoas.ListaPessoas;
import Pessoas.Pessoa;
import R_W.Leitura;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;

public class TP3App extends JFrame {
    private final JTextField caminhoFicheiro = new JTextField();
    private final JLabel estado = new JLabel("Seleciona um ficheiro binário do TP2.");
    private final TabelaPessoasModel modeloTabela = new TabelaPessoasModel();
    private final Leitura leitura = new Leitura();

    public TP3App() {
        super("TP3 - Gestão de registos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 500);
        setLocationRelativeTo(null);

        JButton escolherFicheiro = new JButton("Procurar...");
        escolherFicheiro.addActionListener(evento -> escolherFicheiro());

        JButton carregar = new JButton("Carregar");
        carregar.addActionListener(evento -> carregarFicheiro());

        JPanel controlos = new JPanel(new BorderLayout(8, 8));
        controlos.add(new JLabel("Ficheiro de dados:"), BorderLayout.WEST);
        controlos.add(caminhoFicheiro, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.add(escolherFicheiro);
        botoes.add(carregar);
        controlos.add(botoes, BorderLayout.EAST);

        JTable tabela = new JTable(modeloTabela);
        tabela.setFillsViewportHeight(true);

        JPanel conteudo = new JPanel(new BorderLayout(8, 8));
        conteudo.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        conteudo.add(controlos, BorderLayout.NORTH);
        conteudo.add(new JScrollPane(tabela), BorderLayout.CENTER);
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

        try {
            ListaPessoas carregadas = leitura.leitura(caminho);
            modeloTabela.setPessoas(carregadas);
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
