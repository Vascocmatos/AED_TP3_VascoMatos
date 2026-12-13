# Manual Técnico - TP3 AED 2026/27

## 1. Objetivo e estado da implementação

O TP3 é uma aplicação Java com interface gráfica Swing para manipular registos
de pessoas. A aplicação reutiliza o modelo e a leitura binária desenvolvidos
no TP2 através de `lib/TP2-model.jar`.

Nesta versão inicial, a interface permite escolher um ficheiro binário do TP2,
carregá-lo e apresentar os registos numa tabela. Funcionalidades adicionais
pedidas no enunciado, como inserir, ordenar, separar e gravar registos, devem
ser documentadas quando forem implementadas.

## 2. Organização do projeto

- `src/TP3App.java`: janela, seleção de ficheiro, apresentação da tabela e
  mensagens de erro.
- `lib/TP2-model.jar`: biblioteca utilizada pela aplicação.
- `library-src/`: fontes das classes incluídas na biblioteca, para referência
  e reconstrução do JAR.
- `docs/TP3_AED_2026-27.pdf`: enunciado.
- `build/`: diretório local para classes compiladas; é gerado durante a
  compilação.

## 3. Arquitetura e funcionamento

`TP3App` constrói a janela Swing e apresenta os controlos de seleção e
carregamento. Quando o utilizador escolhe **Carregar**, a aplicação chama
`R_W.Leitura.leitura`, disponibilizada pelo JAR. A classe `Leitura` interpreta
o formato binário e cria objetos `Pessoa`, guardados numa `ListaPessoas`.

A interface não interpreta os bytes do ficheiro. O `TabelaPessoasModel`,
baseado em `AbstractTableModel`, adapta a lista a três colunas: nome, data de
nascimento e número. Se a leitura falhar, a aplicação apresenta a mensagem de
erro numa janela de diálogo.

## 4. Formato binário de entrada

Cada registo é lido sequencialmente nesta ordem:

| Campo | Formato Java | Representação |
|---|---|---|
| Nome completo | `readUTF` | Texto UTF com comprimento incluído |
| Dia | `readUnsignedByte` | Inteiro sem sinal de 1 byte |
| Mês | `readUnsignedByte` | Inteiro sem sinal de 1 byte |
| Ano | `readUnsignedShort` | Inteiro sem sinal de 2 bytes |
| Número | `readInt` | Inteiro de 4 bytes |

A data é convertida para `DD/MM/AAAA` e validada ao construir o objeto
`Pessoa`. Um registo incompleto ou com dados inválidos causa um erro de leitura,
que é comunicado ao utilizador.

## 5. Compilação e execução

Na raiz do projeto, num terminal PowerShell:

```powershell
New-Item -ItemType Directory -Force build\app | Out-Null
javac --release 8 -cp lib\TP2-model.jar -d build\app src\TP3App.java
java -cp "lib\TP2-model.jar;build\app" TP3App
```

O JAR deve estar no classpath tanto durante a compilação como durante a
execução. Os ficheiros compilados ficam em `build/` e não são necessários na
entrega.
