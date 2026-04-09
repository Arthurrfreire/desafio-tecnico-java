# Desafio Técnico - Iniflex

Projeto Java com a resolução dos requisitos do teste prático da Iniflex.

## Estrutura

- `Pessoa`: possui `nome` e `dataNascimento`.
- `Funcionario`: herda de `Pessoa` e adiciona `salario` e `funcao`.
- `Principal`: cadastra os funcionários e executa todas as regras pedidas no enunciado.

## Como executar

Requisitos:

- Java 17+
- Maven 3.9+

Comandos:

```bash
mvn compile
mvn exec:java
```

Se preferir, basta importar o projeto em uma IDE como IntelliJ IDEA, Eclipse ou NetBeans e executar a classe `br.com.iniflex.Principal`.
