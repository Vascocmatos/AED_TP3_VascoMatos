package R_W;

import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Locale;

import Pessoas.ListaPessoas;
import Pessoas.Pessoa;
import Pessoas.DataNascimento;

public class Leitura {
    public ListaPessoas leitura(String nomeFicheiro) throws IOException {
        ListaPessoas lista = new ListaPessoas();
        try (DataInputStream in = new DataInputStream(new FileInputStream(nomeFicheiro))) {
            int numeroRegisto = 0;
            while (in.available() > 0) {
                numeroRegisto++;
                try {
                    String nomeCompleto = in.readUTF();
                    int dia = in.readUnsignedByte();
                    int mes = in.readUnsignedByte();
                    int ano = in.readUnsignedShort();
                    int numero = in.readInt();
                    String dataNascimento = String.format(
                            Locale.ROOT, "%02d/%02d/%04d", dia, mes, ano);

                    lista.adicionarPessoa(new Pessoa(nomeCompleto, dataNascimento,
                            String.valueOf(numero)));
                } catch (IllegalArgumentException e) {
                    throw new IOException(
                            "Dados inválidos no registo " + numeroRegisto + ": "
                                    + e.getMessage(),
                            e);
                } catch (IOException e) {
                    throw new IOException(
                            "Registo " + numeroRegisto + " incompleto ou inválido.",
                            e);
                }
            }
        }

        return lista;
    }
}
