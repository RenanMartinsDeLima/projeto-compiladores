package com.uepb.ast;

import java.util.List;

import org.antlr.v4.runtime.Token;

public sealed interface Node {

    sealed interface Comando extends Node {}
    sealed interface Expr extends Node { Token token(); }

    record Programa(List<Comando> comandos) implements Node {}

    record Declaracao(Token nome, Tipo tipo, Expr valor) implements Comando {}
    record Atribuicao(Token nome, Expr valor) implements Comando {}
    record Se(Expr condicao, Bloco entao, Comando senao) implements Comando {}
    record Enquanto(Expr condicao, Bloco corpo) implements Comando {}
    record Bloco(List<Comando> comandos) implements Comando {}
    record Narrar(List<Expr> valores) implements Comando {}
    record Atacar(Token alvo, Expr dano) implements Comando {}
    record Curar(Token alvo, Expr pontos) implements Comando {}
    record Perguntar(Token alvo) implements Comando {}

    record Literal(Token token, Tipo tipo) implements Expr {}
    record Variavel(Token token) implements Expr {}
    record Unaria(Token token, Expr operando) implements Expr {}
    record Binaria(Token token, Expr esquerda, Expr direita) implements Expr {}
}
