package com.uepb.compiler;

import java.util.List;

import org.antlr.v4.runtime.Token;

public final class ImpressoraAst {
    private ImpressoraAst() {}

    public static void imprimir(Object no, String recuo) {
        if (no instanceof List<?> lista) {
            lista.forEach(item -> imprimir(item, recuo));
            return;
        }
        if (no == null || !no.getClass().isRecord()) return;

        var linha = new StringBuilder(recuo).append(no.getClass().getSimpleName());
        var componentes = no.getClass().getRecordComponents();
        for (var c : componentes) {
            if (valor(no, c) instanceof Token t) linha.append(' ').append(t.getText());
        }
        System.out.println(linha);
        for (var c : componentes) imprimir(valor(no, c), recuo + "  ");
    }

    private static Object valor(Object no, java.lang.reflect.RecordComponent c) {
        try {
            return c.getAccessor().invoke(no);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
