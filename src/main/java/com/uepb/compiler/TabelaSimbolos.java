package com.uepb.compiler;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

import org.antlr.v4.runtime.Token;

import com.uepb.ast.Tipo;
import com.uepb.exceptions.SemanticException;

public class TabelaSimbolos {
    private final Deque<Map<String, Simbolo>> escopos = new ArrayDeque<>();
    private int proximoEndereco = 0;

    public void abrirEscopo() { escopos.push(new HashMap<>()); }

    public void fecharEscopo() { escopos.pop(); }

    public Simbolo declarar(Token nome, Tipo tipo) {
        var atual = escopos.peek();
        if (atual.containsKey(nome.getText())) {
            throw new SemanticException(
                "variável '%s' já declarada neste escopo".formatted(nome.getText()), nome);
        }
        var simbolo = new Simbolo(nome.getText(), tipo, proximoEndereco++);
        atual.put(simbolo.nome(), simbolo);
        return simbolo;
    }

    public Simbolo buscar(Token nome) {
        for (var escopo : escopos) {            
            var simbolo = escopo.get(nome.getText());
            if (simbolo != null) return simbolo;
        }
        throw new SemanticException("variável '%s' não declarada".formatted(nome.getText()), nome);
    }
}
