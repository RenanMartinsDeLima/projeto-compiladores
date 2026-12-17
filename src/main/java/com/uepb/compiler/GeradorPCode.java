package com.uepb.compiler;

import com.uepb.ast.Node.*;
import com.uepb.ast.Tipo;

public class GeradorPCode {
    private final AnalisadorSemantico info;
    private final StringBuilder codigo = new StringBuilder();
    private int rotulos = 0;

    public GeradorPCode(AnalisadorSemantico info) { this.info = info; }

    public String gerar(Programa programa) {
        programa.comandos().forEach(this::comando);
        emitir("hlt");
        return codigo.toString();
    }

    private void emitir(String instrucao) { codigo.append(instrucao).append('\n'); }

    private String novoRotulo() { return "L" + (++rotulos); }

    private void endereco(Simbolo s) { emitir("push $" + s.endereco()); }

    private void carregar(Simbolo s) {
        endereco(s);
        emitir("lod");
    }

    private void escrever(String texto) {
        emitir("push \"" + texto + "\"");
        emitir("out");
    }

    private void comando(Comando comando) {
        switch (comando) {
            case Declaracao d -> {
                var s = info.simboloDe(d);
                endereco(s);
                if (d.valor() != null) convertido(d.valor(), s.tipo());
                else emitir("push " + switch (s.tipo()) {   
                    case INT -> "0";
                    case FLOAT -> "0.0";
                    default -> "\"\"";
                });
                emitir("sto");
            }
            case Atribuicao a -> {
                var s = info.simboloDe(a);
                endereco(s);
                convertido(a.valor(), s.tipo());
                emitir("sto");
            }
            case Se se -> {
                String senao = novoRotulo(), fim = novoRotulo();
                expr(se.condicao());
                emitir("fjp " + senao);
                comando(se.entao());
                emitir("ujp " + fim);
                emitir(senao + ":");
                if (se.senao() != null) comando(se.senao());
                emitir(fim + ":");
            }
            case Enquanto e -> {
                String inicio = novoRotulo(), fim = novoRotulo();
                emitir(inicio + ":");
                expr(e.condicao());
                emitir("fjp " + fim);
                comando(e.corpo());
                emitir("ujp " + inicio);
                emitir(fim + ":");
            }
            case Bloco b -> b.comandos().forEach(this::comando);
            case Narrar n -> {
                for (var v : n.valores()) {
                    expr(v);
                    emitir("out");
                }
                escrever("\\n");
            }
            case Atacar a -> atacar(info.simboloDe(a), a.dano());
            case Curar c -> curar(info.simboloDe(c), c.pontos());
            case Perguntar p -> {
                var s = info.simboloDe(p);
                endereco(s);
                emitir("in");
                if (s.tipo().numerico()) emitir("to " + s.tipo());
                emitir("sto");
            }
        }
    }

    private void atacar(Simbolo alvo, Expr dano) {
        var fim = novoRotulo();
        endereco(alvo);
        carregar(alvo);
        convertido(dano, alvo.tipo());
        emitir("sub");
        emitir("sto");

        var vivo = novoRotulo();
        carregar(alvo);
        emitir("push 0");
        emitir("let");                 
        emitir("fjp " + vivo);
        endereco(alvo);
        emitir(alvo.tipo() == Tipo.FLOAT ? "push 0.0" : "push 0");
        emitir("sto");
        emitir(vivo + ":");

        escrever("[ataque] " + alvo.nome() + " = ");
        carregar(alvo);
        emitir("out");
        escrever("\\n");

        carregar(alvo);
        emitir("push 0");
        emitir("equ");
        emitir("fjp " + fim);
        escrever(alvo.nome() + " foi derrotado!\\n");
        emitir(fim + ":");
    }

    private void curar(Simbolo alvo, Expr pontos) {
        endereco(alvo);
        carregar(alvo);
        convertido(pontos, alvo.tipo());
        emitir("add");
        emitir("sto");
        escrever("[cura] " + alvo.nome() + " = ");
        carregar(alvo);
        emitir("out");
        escrever("\\n");
    }

    private void convertido(Expr e, Tipo destino) {
        expr(e);
        if (destino == Tipo.FLOAT && info.tipoDe(e) == Tipo.INT) emitir("to float");
    }

    private void expr(Expr e) {
        switch (e) {
            case Literal l -> emitir("push " + l.token().getText());
            case Variavel v -> carregar(info.simboloDe(v));
            case Unaria u -> {
                if (u.token().getText().equals("nao")) {
                    expr(u.operando());
                    emitir("not");
                } else {                          
                    emitir("push 0");
                    expr(u.operando());
                    emitir("sub");
                }
            }
            case Binaria b -> {
                expr(b.esquerda());
                expr(b.direita());
                var op = b.token().getText();
                emitir(switch (op) {
                    case "+" -> info.tipoDe(b) == Tipo.STRING ? "sct" : "add";
                    case "-" -> "sub";
                    case "*" -> "mul";
                    case "/" -> "div";
                    case "%" -> "mod";
                    case ">" -> "grt";
                    case "<" -> "let";
                    case ">=" -> "gte";
                    case "<=" -> "lte";
                    case "==" -> "equ";
                    case "!=" -> "neq";
                    case "e" -> "and";
                    case "ou" -> "or";
                    default -> throw new IllegalStateException(op);
                });
                if (op.equals("/") && info.tipoDe(b) == Tipo.INT) emitir("to int");
            }
        }
    }
}
