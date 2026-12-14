package app;

import javax.swing.table.AbstractTableModel;

import Pessoas.ListaPessoas;
import Pessoas.Pessoa;

public class TabelaPessoasModel extends AbstractTableModel {
    private final String[] colunas = {"Nome", "Data de nascimento", "Número"};
    private ListaPessoas pessoas = new ListaPessoas();

    public void setPessoas(ListaPessoas pessoas) {
        this.pessoas = pessoas;
        fireTableDataChanged();
    }

    public void atualizar() {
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
