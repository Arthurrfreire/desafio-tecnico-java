package br.com.iniflex;

import br.com.iniflex.model.Funcionario;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Collator;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.Month;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class Principal {

    private static final Locale LOCALE_BR = new Locale("pt", "BR");
    private static final DateTimeFormatter FORMATADOR_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DecimalFormat FORMATADOR_VALOR =
            new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(LOCALE_BR));
    private static final Collator ORDENACAO_ALFABETICA = Collator.getInstance(LOCALE_BR);
    private static final BigDecimal PERCENTUAL_AUMENTO = new BigDecimal("0.10");
    private static final BigDecimal SALARIO_MINIMO = new BigDecimal("1212.00");

    static {
        ORDENACAO_ALFABETICA.setStrength(Collator.PRIMARY);
        FORMATADOR_VALOR.setRoundingMode(RoundingMode.HALF_UP);
    }

    public static void main(String[] args) {
        List<Funcionario> funcionarios = new ArrayList<>(criarFuncionarios());

        removerFuncionario(funcionarios, "João");
        imprimirFuncionarios("3.3 - Funcionários após remoção de João", funcionarios);

        aplicarAumento(funcionarios, PERCENTUAL_AUMENTO);
        imprimirFuncionarios("3.4 - Funcionários com 10% de aumento", funcionarios);

        Map<String, List<Funcionario>> funcionariosPorFuncao = agruparPorFuncao(funcionarios);
        imprimirAgrupadosPorFuncao(funcionariosPorFuncao);

        imprimirAniversariantes(funcionarios, List.of(Month.OCTOBER, Month.DECEMBER));
        imprimirFuncionarioMaisVelho(funcionarios);
        imprimirEmOrdemAlfabetica(funcionarios);
        imprimirTotalSalarios(funcionarios);
        imprimirSalariosMinimos(funcionarios);
    }

    private static List<Funcionario> criarFuncionarios() {
        return List.of(
                new Funcionario("Maria", LocalDate.of(2000, 10, 18), new BigDecimal("2009.44"), "Operador"),
                new Funcionario("João", LocalDate.of(1990, 5, 12), new BigDecimal("2284.38"), "Operador"),
                new Funcionario("Caio", LocalDate.of(1961, 5, 2), new BigDecimal("9836.14"), "Coordenador"),
                new Funcionario("Miguel", LocalDate.of(1988, 10, 14), new BigDecimal("19119.88"), "Diretor"),
                new Funcionario("Alice", LocalDate.of(1995, 1, 5), new BigDecimal("2234.68"), "Recepcionista"),
                new Funcionario("Heitor", LocalDate.of(1999, 11, 19), new BigDecimal("1582.72"), "Operador"),
                new Funcionario("Arthur", LocalDate.of(1993, 3, 31), new BigDecimal("4071.84"), "Contador"),
                new Funcionario("Laura", LocalDate.of(1994, 7, 8), new BigDecimal("3017.45"), "Gerente"),
                new Funcionario("Heloísa", LocalDate.of(2003, 5, 24), new BigDecimal("1606.85"), "Eletricista"),
                new Funcionario("Helena", LocalDate.of(1996, 9, 2), new BigDecimal("2799.93"), "Gerente")
        );
    }

    private static void removerFuncionario(List<Funcionario> funcionarios, String nome) {
        funcionarios.removeIf(funcionario -> funcionario.getNome().equalsIgnoreCase(nome));
    }

    private static void aplicarAumento(List<Funcionario> funcionarios, BigDecimal percentual) {
        BigDecimal fator = BigDecimal.ONE.add(percentual);
        funcionarios.forEach(funcionario ->
                funcionario.setSalario(funcionario.getSalario().multiply(fator).setScale(2, RoundingMode.HALF_UP)));
    }

    private static Map<String, List<Funcionario>> agruparPorFuncao(List<Funcionario> funcionarios) {
        return funcionarios.stream()
                .collect(Collectors.groupingBy(Funcionario::getFuncao, LinkedHashMap::new, Collectors.toList()));
    }

    private static void imprimirFuncionarios(String titulo, List<Funcionario> funcionarios) {
        System.out.println();
        System.out.println(titulo);
        funcionarios.forEach(Principal::imprimirFuncionario);
    }

    private static void imprimirAgrupadosPorFuncao(Map<String, List<Funcionario>> funcionariosPorFuncao) {
        System.out.println();
        System.out.println("3.6 - Funcionários agrupados por função");
        funcionariosPorFuncao.forEach((funcao, funcionarios) -> {
            System.out.println("Função: " + funcao);
            funcionarios.forEach(Principal::imprimirFuncionario);
        });
    }

    private static void imprimirAniversariantes(List<Funcionario> funcionarios, List<Month> meses) {
        System.out.println();
        System.out.println("3.8 - Aniversariantes dos meses 10 e 12");
        funcionarios.stream()
                .filter(funcionario -> meses.contains(funcionario.getDataNascimento().getMonth()))
                .forEach(Principal::imprimirFuncionario);
    }

    private static void imprimirFuncionarioMaisVelho(List<Funcionario> funcionarios) {
        System.out.println();
        System.out.println("3.9 - Funcionário com maior idade");
        funcionarios.stream()
                .min(Comparator.comparing(Funcionario::getDataNascimento))
                .ifPresent(funcionario -> {
                    int idade = Period.between(funcionario.getDataNascimento(), LocalDate.now()).getYears();
                    System.out.printf("Nome: %s | Idade: %d%n", funcionario.getNome(), idade);
                });
    }

    private static void imprimirEmOrdemAlfabetica(List<Funcionario> funcionarios) {
        System.out.println();
        System.out.println("3.10 - Funcionários em ordem alfabética");
        funcionarios.stream()
                .sorted(Comparator.comparing(Funcionario::getNome, ORDENACAO_ALFABETICA))
                .forEach(Principal::imprimirFuncionario);
    }

    private static void imprimirTotalSalarios(List<Funcionario> funcionarios) {
        BigDecimal totalSalarios = funcionarios.stream()
                .map(Funcionario::getSalario)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        System.out.println();
        System.out.println("3.11 - Total dos salários");
        System.out.println("Total: R$ " + formatarValor(totalSalarios));
    }

    private static void imprimirSalariosMinimos(List<Funcionario> funcionarios) {
        System.out.println();
        System.out.println("3.12 - Quantidade de salários mínimos por funcionário");
        funcionarios.forEach(funcionario -> {
            BigDecimal salariosMinimos = funcionario.getSalario().divide(SALARIO_MINIMO, 2, RoundingMode.HALF_UP);
            System.out.printf("%s: %s salários mínimos%n",
                    funcionario.getNome(),
                    formatarValor(salariosMinimos));
        });
    }

    private static void imprimirFuncionario(Funcionario funcionario) {
        System.out.printf(
                "Nome: %s | Data de nascimento: %s | Salário: R$ %s | Função: %s%n",
                funcionario.getNome(),
                funcionario.getDataNascimento().format(FORMATADOR_DATA),
                formatarValor(funcionario.getSalario()),
                funcionario.getFuncao()
        );
    }

    private static String formatarValor(BigDecimal valor) {
        return FORMATADOR_VALOR.format(valor);
    }
}
