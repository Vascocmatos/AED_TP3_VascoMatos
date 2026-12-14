# TP3 AED 2026/27

Aplicação Java Swing para carregar, consultar, ordenar, separar e exportar
registos de pessoas. O modelo e as operações binárias são fornecidos pela
biblioteca `lib/TP2-model.jar`.

## Estrutura

- `src/app/TP3App.java`: interface gráfica Swing.
- `src/app/GestorPessoas.java`: estado e operações sobre os registos.
- `src/app/TabelaPessoasModel.java`: ligação entre as listas e as tabelas.
- `src/app/DialogoPessoa.java` e `src/app/DialogoExportacao.java`: formulários
  de inserção e exportação.
- `lib/TP2-model.jar`: biblioteca reutilizada do TP2.
- `docs/TP3_AED_2026-27.pdf`: enunciado.
- `examples/exemplo.bin`: pequeno ficheiro de demonstração em formato binário.
- `Manual_Tecnico_TP3.md`: arquitetura, funcionamento e formato dos ficheiros.
- `build/`: ficheiros compilados, gerados localmente.

## Compilar e executar

Executar os comandos seguintes na raiz do projeto, num terminal PowerShell:

```powershell
New-Item -ItemType Directory -Force build\app | Out-Null
javac --release 8 -encoding UTF-8 -cp lib\TP2-model.jar -sourcepath src -d build\app src\app\TP3App.java
java -cp "lib\TP2-model.jar;build\app" app.TP3App
```

Na janela, escolhe um ficheiro binário no formato do TP2 e carrega em
**Carregar**. O ficheiro `examples\exemplo.bin` pode ser usado para testar a
aplicação. As exportações permitem escolher a pasta e os nomes dos ficheiros de
saída.
