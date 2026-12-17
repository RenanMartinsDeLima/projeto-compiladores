package com.uepb.compiler;

import java.util.List;

import com.uepb.MasmorraBaseVisitor;
import com.uepb.MasmorraParser;
import com.uepb.ast.Node;
import com.uepb.ast.Node.*;
import com.uepb.ast.Tipo;

public class AstBuilder extends MasmorraBaseVisitor<Node> {

    public Programa construir(MasmorraParser.ProgramaContext ctx) {
        return new Programa(comandos(ctx.comando()));
    }

    private List<Comando> comandos(List<MasmorraParser.ComandoContext> lista) {
        return lista.stream().map(c -> (Comando) visit(c)).toList();
    }

    private Expr expr(MasmorraParser.ExprContext ctx) {
        return (Expr) visit(ctx);
    }

    @Override public Node visitComando(MasmorraParser.ComandoContext c) {
        return visit(c.getChild(0));
    }
    @Override public Node visitDeclaracao(MasmorraParser.DeclaracaoContext c) {
        var tipo = Tipo.valueOf(c.tipo().getText().toUpperCase());
        return new Declaracao(c.ID().getSymbol(), tipo, c.expr() == null ? null : expr(c.expr()));
    }
    @Override public Node visitAtribuicao(MasmorraParser.AtribuicaoContext c) {
        return new Atribuicao(c.ID().getSymbol(), expr(c.expr()));
    }
    @Override public Node visitCondicional(MasmorraParser.CondicionalContext c) {
        Comando senao = null;
        if (c.condicional() != null) senao = (Comando) visit(c.condicional());
        else if (c.bloco().size() > 1) senao = (Comando) visit(c.bloco(1));
        return new Se(expr(c.expr()), (Bloco) visit(c.bloco(0)), senao);
    }
    @Override public Node visitLaco(MasmorraParser.LacoContext c) {
        return new Enquanto(expr(c.expr()), (Bloco) visit(c.bloco()));
    }
    @Override public Node visitBloco(MasmorraParser.BlocoContext c) {
        return new Bloco(comandos(c.comando()));
    }
    @Override public Node visitNarrar(MasmorraParser.NarrarContext c) {
        return new Narrar(c.expr().stream().map(this::expr).toList());
    }
    @Override public Node visitAtacar(MasmorraParser.AtacarContext c) {
        return new Atacar(c.ID().getSymbol(), expr(c.expr()));
    }
    @Override public Node visitCurar(MasmorraParser.CurarContext c) {
        return new Curar(c.ID().getSymbol(), expr(c.expr()));
    }
    @Override public Node visitPerguntar(MasmorraParser.PerguntarContext c) {
        return new Perguntar(c.ID().getSymbol());
    }

    @Override public Node visitParenteses(MasmorraParser.ParentesesContext c) {
        return visit(c.expr());
    }
    @Override public Node visitUnario(MasmorraParser.UnarioContext c) {
        return new Unaria(c.op, expr(c.expr()));
    }
    @Override public Node visitBinaria(MasmorraParser.BinariaContext c) {
        return new Binaria(c.op, expr(c.expr(0)), expr(c.expr(1)));
    }
    @Override public Node visitInteiro(MasmorraParser.InteiroContext c) {
        return new Literal(c.getStart(), Tipo.INT);
    }
    @Override public Node visitDecimal(MasmorraParser.DecimalContext c) {
        return new Literal(c.getStart(), Tipo.FLOAT);
    }
    @Override public Node visitTexto(MasmorraParser.TextoContext c) {
        return new Literal(c.getStart(), Tipo.STRING);
    }
    @Override public Node visitVariavel(MasmorraParser.VariavelContext c) {
        return new Variavel(c.getStart());
    }
}
