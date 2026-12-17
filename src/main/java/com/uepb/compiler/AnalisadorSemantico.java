package com.uepb.compiler;

import java.util.IdentityHashMap;
import java.util.Map;

import org.antlr.v4.runtime.Token;

import com.uepb.ast.Node;
import com.uepb.ast.Node.*;
import com.uepb.ast.Tipo;
import com.uepb.exceptions.SemanticException;


public class AnalisadorSemantico {
    private final TabelaSimbolos tabela = new TabelaSimbolos();
    private final Map<Node, Simbolo> simbolos = new IdentityHashMap<>();
    private final Map<Expr, Tipo> tipos = new IdentityHashMap<>();

    public Simbolo simboloDe(Node no) { return simbolos.get(no); }

    public Tipo tipoDe(Expr expr) { return tipos.get(expr); }

    public void analisar(Programa programa) {
        tabela.abrirEscopo();
        programa.comandos().forEach(this::comando);
        tabela.fecharEscopo();
    }

    private void comando(Comando comando) {
        switch (comando) {
            case Declaracao d -> {
                var valor = d.valor() == null ? null : expr(d.valor());
                var s = tabela.declarar(d.nome(), d.tipo());
                if (valor != null) exigirAtribuivel(s, valor, d.nome());
                simbolos.put(d, s);
            }
            case Atribuicao a -> {
                var s = tabela.buscar(a.nome());
                exigirAtribuivel(s, expr(a.valor()), a.nome());
                simbolos.put(a, s);
            }
            case Se se -> {
                condicao(se.condicao());
                comando(se.entao());
                if (se.senao() != null) comando(se.senao());
            }
            case Enquanto e -> {
                condicao(e.condicao());
                comando(e.corpo());
            }
            case Bloco b -> {
                tabela.abrirEscopo();
                b.comandos().forEach(this::comando);
                tabela.fecharEscopo();
            }
            case Narrar n -> {
                for (var v : n.valores()) {
                    if (expr(v) == Tipo.BOOL) {
                        throw new SemanticException("'narrar' não imprime valores lógicos", v.token());
                    }
                }
            }
            case Atacar a -> simbolos.put(a, vida("atacar", a.alvo(), a.dano()));
            case Curar c -> simbolos.put(c, vida("curar", c.alvo(), c.pontos()));
            case Perguntar p -> simbolos.put(p, tabela.buscar(p.alvo()));
        }
    }

    private Simbolo vida(String comando, Token alvo, Expr quantidade) {
        var s = tabela.buscar(alvo);
        var tipo = expr(quantidade);
        if (!s.tipo().numerico() || !tipo.numerico()) {
            throw new SemanticException(
                "'%s' exige valores numéricos, recebeu %s e %s".formatted(comando, s.tipo(), tipo), alvo);
        }
        exigirAtribuivel(s, tipo, alvo);
        return s;
    }

    private void exigirAtribuivel(Simbolo destino, Tipo origem, Token token) {
        boolean promocao = destino.tipo() == Tipo.FLOAT && origem == Tipo.INT;
        if (destino.tipo() != origem && !promocao) {
            throw new SemanticException("não é possível atribuir %s à variável '%s' do tipo %s"
                .formatted(origem, destino.nome(), destino.tipo()), token);
        }
    }

    private void condicao(Expr e) {
        var tipo = expr(e);
        if (tipo != Tipo.BOOL) {
            throw new SemanticException("a condição deve ser lógica, mas é " + tipo, e.token());
        }
    }

    private Tipo expr(Expr e) {
        Tipo tipo = switch (e) {
            case Literal l -> l.tipo();
            case Variavel v -> {
                var s = tabela.buscar(v.token());
                simbolos.put(v, s);
                yield s.tipo();
            }
            case Unaria u -> unaria(u);
            case Binaria b -> binaria(b);
        };
        tipos.put(e, tipo);
        return tipo;
    }

    private Tipo unaria(Unaria u) {
        var t = expr(u.operando());
        boolean negacao = u.token().getText().equals("nao");
        if (negacao ? t != Tipo.BOOL : !t.numerico()) {
            throw new SemanticException(
                "operador '%s' não se aplica a %s".formatted(u.token().getText(), t), u.token());
        }
        return t;
    }

    private Tipo binaria(Binaria b) {
        var a = expr(b.esquerda());
        var c = expr(b.direita());
        var op = b.token().getText();
        boolean numeros = a.numerico() && c.numerico();
        var comum = a == Tipo.FLOAT || c == Tipo.FLOAT ? Tipo.FLOAT : Tipo.INT;

        Tipo resultado = switch (op) {
            case "+" -> a == Tipo.STRING && c == Tipo.STRING ? Tipo.STRING : numeros ? comum : null;
            case "-", "*", "/" -> numeros ? comum : null;
            case "%" -> a == Tipo.INT && c == Tipo.INT ? Tipo.INT : null;
            case "<", "<=", ">", ">=" -> numeros ? Tipo.BOOL : null;
            case "==", "!=" -> numeros || (a == Tipo.STRING && c == Tipo.STRING) ? Tipo.BOOL : null;
            case "e", "ou" -> a == Tipo.BOOL && c == Tipo.BOOL ? Tipo.BOOL : null;
            default -> null;
        };
        if (resultado == null) {
            throw new SemanticException(
                "operador '%s' não se aplica a %s e %s".formatted(op, a, c), b.token());
        }
        return resultado;
    }
}
