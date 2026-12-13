# TP3 AED 2026/27

Aplicação Java com interface gráfica Swing para carregar e visualizar registos
de pessoas. O modelo e a leitura do formato binário são reutilizados da
biblioteca do TP2, distribuída em `lib/TP2-model.jar`.

## Estrutura

- `src/`: aplicação TP3 e interface Swing.
- `lib/TP2-model.jar`: biblioteca de suporte reutilizada do TP2.
- `library-src/`: fontes das classes incluídas no JAR, para referência e
  reconstrução da biblioteca.
- `docs/`: enunciado do trabalho.
- `Manual_Tecnico_TP3.md`: documentação técnica da implementação atual.
- `build/`: ficheiros compilados, gerados localmente e não incluídos na entrega.

## Compilar e executar

Executar os comandos seguintes na raiz do projeto, num terminal PowerShell:

```powershell
New-Item -ItemType Directory -Force build\app | Out-Null
javac --release 8 -cp lib\TP2-model.jar -d build\app src\TP3App.java
java -cp "lib\TP2-model.jar;build\app" TP3App
```

Na janela, escolhe um ficheiro binário no formato do TP2 e carrega em
**Carregar**. A tabela mostra o nome, a data de nascimento e o número.

## Reconstruir a biblioteca

Se alterares os fontes em `library-src/`, recompila a biblioteca e depois a
aplicação:

```powershell
New-Item -ItemType Directory -Force build\library | Out-Null
javac --release 8 -d build\library library-src\Pessoas\DataNascimento.java library-src\Pessoas\Pessoa.java library-src\Pessoas\ListaPessoas.java library-src\R_W\Leitura.java
& 'C:\Program Files\Java\jdk-27\bin\jar.exe' --create --file lib\TP2-model.jar -C build\library .
javac --release 8 -cp lib\TP2-model.jar -d build\app src\TP3App.java
```

O caminho para `jar.exe` pode ser ajustado se o JDK estiver instalado noutro
local.
