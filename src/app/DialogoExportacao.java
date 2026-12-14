package app;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public final class DialogoExportacao {
    private DialogoExportacao() {
    }

    public static Path mostrar(Component pai, GestorPessoas gestor) {
        JTextField pasta = new JTextField(Paths.get("output").toString(), 24);
        JTextField todos = new JTextField("todos.bin", 24);
        JTextField mulheres = new JTextField("mulheres.bin", 24);
        JTextField homens = new JTextField("homens.bin", 24);
        JPanel pastaDestino = criarSeletorPasta(pai, pasta);
        JPanel formulario = criarFormulario(pastaDestino, todos, mulheres, homens);

        while (true) {
            int opcao = JOptionPane.showConfirmDialog(
                    pai,
                    formulario,
                    "Exportar registos",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (opcao != JOptionPane.OK_OPTION) {
                return null;
            }

            try {
                Path pastaExportacao = obterPastaDestino(pasta);
                Path[] destinos = gestor.prepararDestinos(
                        pastaExportacao,
                        todos.getText(),
                        mulheres.getText(),
                        homens.getText());
                String existentes = listarFicheirosExistentes(destinos);
                if (!existentes.isEmpty()) {
                    int substituir = JOptionPane.showConfirmDialog(
                            pai,
                            "Estes ficheiros já existem. Queres substituí-los?\n" + existentes,
                            "Confirmar substituição",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE);
                    if (substituir != JOptionPane.YES_OPTION) {
                        return null;
                    }
                }

                gestor.exportar(destinos);
                return pastaExportacao;
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(
                        pai,
                        "Destino inválido: " + e.getMessage(),
                        "Não foi possível exportar",
                        JOptionPane.ERROR_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(
                        pai,
                        "A exportação não ficou completa. Alguns ficheiros podem já ter sido escritos.\n"
                                + e.getMessage(),
                        "Erro ao exportar",
                        JOptionPane.ERROR_MESSAGE);
                return null;
            }
        }
    }

    private static JPanel criarSeletorPasta(Component pai, JTextField pasta) {
        JPanel pastaDestino = new JPanel(new BorderLayout(8, 0));
        pastaDestino.add(pasta, BorderLayout.CENTER);

        JButton procurarPasta = new JButton("Procurar...");
        procurarPasta.addActionListener(evento -> escolherPasta(pai, pasta));
        pastaDestino.add(procurarPasta, BorderLayout.EAST);
        return pastaDestino;
    }

    private static JPanel criarFormulario(
            JPanel pastaDestino,
            JTextField todos,
            JTextField mulheres,
            JTextField homens) {
        JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 8));
        formulario.add(new JLabel("Pasta destino:"));
        formulario.add(pastaDestino);
        formulario.add(new JLabel("Ficheiro completo:"));
        formulario.add(todos);
        formulario.add(new JLabel("Ficheiro de mulheres:"));
        formulario.add(mulheres);
        formulario.add(new JLabel("Ficheiro de homens:"));
        formulario.add(homens);
        return formulario;
    }

    private static void escolherPasta(Component pai, JTextField campo) {
        JFileChooser seletor = new JFileChooser();
        seletor.setDialogTitle("Escolher pasta de exportação");
        seletor.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        File pastaAtual = new File(campo.getText());
        if (pastaAtual.isDirectory()) {
            seletor.setCurrentDirectory(pastaAtual);
        }
        if (seletor.showOpenDialog(pai) == JFileChooser.APPROVE_OPTION) {
            campo.setText(seletor.getSelectedFile().getAbsolutePath());
        }
    }

    private static Path obterPastaDestino(JTextField campo) {
        String caminho = campo.getText().trim();
        if (caminho.isEmpty()) {
            throw new IllegalArgumentException("Indica a pasta de destino.");
        }
        return Paths.get(caminho).toAbsolutePath().normalize();
    }

    private static String listarFicheirosExistentes(Path... destinos) {
        StringBuilder existentes = new StringBuilder();
        for (Path destino : destinos) {
            if (Files.exists(destino)) {
                existentes.append(destino).append(System.lineSeparator());
            }
        }
        return existentes.toString();
    }
}
