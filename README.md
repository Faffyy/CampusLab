# CampusLab - TP2

**Autor:** <seu nome completo> | **Disciplina:** <código da disciplina> | **Trilha:** Java 21

Sistema de empréstimo de equipamentos de laboratório. No TP2, o modelo de classes
derivado dos casos de uso do TP1 foi implementado como um programa standalone
orientado a objetos (console).

## Estrutura

```
docs/
  diagramas/   diagramas UML (fonte .mmd/.dot e imagem .png)
    01-classes-dominio        diagrama de classes: domínio e serviço
    02-classes-excecoes       diagrama de classes: hierarquia de exceções
    03 a 05-sequencia-*       diagramas de sequência de UC02, UC11 e UC13
    06 a 08-comunicacao-*     diagramas de comunicação dos mesmos cenários
  testes/      roteiro de entradas e saída da execução dos cenários
src/
  campuslab/
    Main.java
    dominio/   Usuario, Solicitante, Responsavel, Equipamento, Solicitacao, enums
    servico/   CampusLab (fachada) e RelogioSistema
    excecao/   CampusLabException e subclasses
    ui/        MenuConsole e DadosDemonstracao
```

## Como executar

- **IntelliJ IDEA:** marque `src` como *Sources Root* e execute `campuslab.Main`.
- **Linha de comando (JDK 21):**

```
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out campuslab.Main
```

Matrículas de demonstração: `R001` (Responsável), `S001`, `S002` (Solicitantes ativos)
e `S003` (Solicitante inativo). Para repetir o roteiro de testes:

```
java -cp out campuslab.Main < docs/testes/roteiro-entradas.txt
```

## Diagramas

Os arquivos `.mmd` são Mermaid e os `.dot` são Graphviz. As imagens `.png` foram geradas
a partir deles e estão no PDF de entrega junto com o relatório de rastreabilidade.

## Uso de IA

Trabalho desenvolvido com apoio da inteligência artificial da Anthropic, por meio do
agente Claude (modelo Claude Sonnet 5.5). O conteúdo foi revisado pelo autor, que
responde por ele.
