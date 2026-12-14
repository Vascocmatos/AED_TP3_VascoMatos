# Manual Técnico — TP3 AED 2026/27

## 1. Objetivo e organização

O TP3 é uma aplicação Java Swing para gerir registos de pessoas. Reutiliza a
biblioteca do TP2, `lib/TP2-model.jar`, como suporte ao modelo de dados e à
leitura e escrita do formato binário. A aplicação permite carregar um ficheiro,
consultar e ordenar os registos, inserir pessoas, separá-las por género e
exportar o conjunto completo e os dois subconjuntos classificados.

Os ficheiros principais do projeto são:

- `src/app/TP3App.java`: janela Swing, ações do utilizador e atualização das
  vistas.
- `src/app/GestorPessoas.java`: estado da aplicação e operações de leitura,
  manipulação, separação e exportação.
- `src/app/TabelaPessoasModel.java`: adaptação de `ListaPessoas` às tabelas
  Swing.
- `src/app/DialogoPessoa.java` e `src/app/DialogoExportacao.java`: formulários
  e validação dos dados introduzidos na interface.
- `lib/TP2-model.jar`: classes `Pessoa`, `ListaPessoas`, `DataNascimento`,
  `Leitura`, `Escrita` e `Genero`, além das listas de nomes usadas na
  classificação.
- `examples/exemplo.bin`: exemplo sintético de um registo no formato de entrada.
- `docs/TP3_AED_2026-27.pdf`: enunciado do trabalho.

## 2. Classes e interface

`TP3App` constrói a janela Swing e liga os controlos ao gestor. Apresenta uma
tabela com todos os registos, tabelas separadas para mulheres e homens, uma
tabela para pessoas não classificadas e vistas filtradas por idade. O campo de
caminho e o seletor de ficheiros permitem escolher o ficheiro de entrada.
`DialogoPessoa` e `DialogoExportacao` tratam da apresentação dos formulários,
das confirmações e da validação de entrada específica de cada diálogo.

`GestorPessoas` concentra o estado corrente e coordena as operações da
biblioteca TP2. `TabelaPessoasModel`, baseada em `AbstractTableModel`, adapta
`ListaPessoas` às colunas nome, data de nascimento e número. As tabelas são
vistas da lista do TP2, não cópias independentes para edição. A interface
notifica os modelos de tabela após inserir ou ordenar registos.

As responsabilidades reutilizadas da biblioteca são:

- `Pessoa`: representa nome, data de nascimento e número; valida a data e
  disponibiliza a idade.
- `ListaPessoas`: mantém a coleção dinâmica, permite adicionar, consultar,
  ordenar e filtrar os registos.
- `Leitura` e `Escrita`: interpretam e produzem registos no formato binário.
- `Genero`: classifica os registos com os recursos de nomes incluídos no JAR e
  mantém as listas de mulheres, homens e não classificados.

## 3. Lógica de funcionamento

Ao carregar, a aplicação chama `Leitura.leitura` e coloca o resultado numa
`ListaPessoas`. Erros de acesso ou de formato são apresentados ao utilizador.
Se existirem alterações ainda não exportadas, a aplicação pede confirmação
antes de descartar os dados ao carregar outro ficheiro.

Para inserir, a interface recolhe nome completo, data no formato
`DD/MM/AAAA` e número. Valida os campos e cria um objeto `Pessoa`; se a
separação por género já tiver sido feita, volta a atualizar essa separação.
A ordenação por nome não distingue maiúsculas de minúsculas. Existe também
ordenação por data de nascimento. As vistas de maiores e menores de 18 anos são
atualizadas após alterações à lista.

Ao separar, `Genero` percorre todos os registos e atualiza as tabelas de
mulheres, homens e não classificados. A classificação usa os nomes guardados
na biblioteca e, como regra complementar, os sufixos `o` e `a`; nomes que não
encaixam nestas regras ficam como não classificados.

Na exportação, podem ser escolhidos a pasta e três nomes de ficheiro:
conjunto completo, mulheres e homens. A aplicação avisa antes de substituir
ficheiros existentes e impede que os três destinos sejam iguais ou que um
destino substitua o ficheiro de entrada. A escrita é delegada a `Escrita`.

## 4. Formato dos ficheiros

O formato binário não tem cabeçalho: os registos são escritos sequencialmente
com `DataOutputStream` e lidos com `DataInputStream`. Cada registo contém:

| Campo | Codificação |
|---|---|
| Nome completo | `writeUTF` / `readUTF` |
| Dia de nascimento | byte sem sinal |
| Mês de nascimento | byte sem sinal |
| Ano de nascimento | inteiro sem sinal de 2 bytes |
| Número | inteiro de 4 bytes |

Os valores numéricos seguem a ordem de bytes usada pelos fluxos de dados Java
(byte mais significativo primeiro). A data é apresentada na interface como
`DD/MM/AAAA`. Um registo incompleto ou com valores inválidos resulta num erro
de leitura/escrita, em vez de ser tratado como uma operação bem-sucedida.

O ficheiro `examples/exemplo.bin` contém um registo sintético: nome `Ana Silva`,
data `02/03/2000` e número `123456`. O nome é guardado com `writeUTF`, seguido
dos componentes numéricos da data e do número, respeitando a ordem acima.

## 5. Compilação e execução

Na raiz do projeto, num terminal PowerShell:

```powershell
New-Item -ItemType Directory -Force build\app | Out-Null
javac --release 8 -encoding UTF-8 -cp lib\TP2-model.jar -sourcepath src -d build\app src\app\TP3App.java
java -cp "lib\TP2-model.jar;build\app" app.TP3App
```

O JAR deve estar no classpath tanto durante a compilação como durante a
execução. As classes compiladas ficam em `build/`, que é gerado localmente e
não é necessário incluir na entrega.
