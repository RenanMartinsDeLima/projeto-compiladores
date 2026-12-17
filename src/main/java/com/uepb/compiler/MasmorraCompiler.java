package com.uepb.compiler;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

import com.uepb.MasmorraLexer;
import com.uepb.MasmorraParser;
import com.uepb.gui.GuiVizualizerTask;
import com.uepb.interfaces.CompilerEngine;

public class MasmorraCompiler implements CompilerEngine {

    @Override
    public void execute(File input, File output, boolean verbose) throws IOException {
        var lexer = new MasmorraLexer(CharStreams.fromPath(input.toPath()));
        lexer.removeErrorListeners();
        lexer.addErrorListener(erro("Léxico"));
        var tokens = new CommonTokenStream(lexer);
        tokens.fill();

        var parser = new MasmorraParser(tokens);
        parser.removeErrorListeners();
        parser.addErrorListener(erro("Sintático"));
        var arvore = parser.programa();
        var ast = new AstBuilder().construir(arvore);

        var semantico = new AnalisadorSemantico();
        semantico.analisar(ast);

        var codigo = new GeradorPCode(semantico).gerar(ast);
        Files.writeString(output.toPath(), codigo, StandardCharsets.UTF_8);
        System.out.println("Compilado com sucesso: " + output.getPath());

        if (verbose) {
            ImpressoraAst.imprimir(ast, "");
            new GuiVizualizerTask(parser, arvore).run();
        }
    }

    private static BaseErrorListener erro(String fase) {
        return new BaseErrorListener() {
            @Override
            public void syntaxError(Recognizer<?, ?> r, Object simbolo, int linha, int coluna,
                    String mensagem, RecognitionException e) {
                throw new IllegalArgumentException(
                    "Erro %s[%d, %d]: %s".formatted(fase, linha, coluna,
                        mensagem.replace("token recognition error at:", "símbolo inválido:")), e);
            }
        };
    }
}
