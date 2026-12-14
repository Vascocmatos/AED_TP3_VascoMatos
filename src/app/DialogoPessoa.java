package app;

import java.awt.Component;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import Pessoas.DataNascimento;
import Pessoas.Pessoa;

public final class DialogoPessoa {
    private DialogoPessoa() {
    }

    public static Pessoa mostrar(Component pai) {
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
                    pai,
                    formulario,
                    "Adicionar pessoa",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (opcao != JOptionPane.OK_OPTION) {
                return null;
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
                return new Pessoa(nomeCompleto, data, identificador);
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(
                        pai,
                        "Não foi possível adicionar a pessoa: " + e.getMessage(),
                        "Dados inválidos",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
