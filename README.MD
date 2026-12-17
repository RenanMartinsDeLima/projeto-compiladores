# MasmorraScript

DSL para escrever pequenas aventuras e combates de RPG em texto. O compilador (Java + ANTLR4)
gera código para a P-Code Machine (`pcode.jar`).

## Como rodar

Windows (PowerShell). As aspas nos argumentos do `pcode.jar` são necessárias:

```powershell
.\mvnw.cmd clean package && 
java -jar target\compiler.jar -i tests\validos\batalha.rpg -o out.pcode && 
java -jar pcode.jar "-Input=out.pcode" "-Debug=false"
```

Linux/macOS: `./mvnw clean package` e os mesmos comandos com `/`.

- `-v true` imprime a AST e abre a árvore de derivação.
- `perguntar` em variável `string` exige digitar o texto **entre aspas** (`"Ana"`), pois a
  P-Code Machine lê a entrada como JSON.
- Se os acentos aparecerem errados no Windows, rode `chcp 65001` e use
  `java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -jar ...`.

## Linguagem

| Recurso | Sintaxe |
|---|---|
| Tipos | `int`, `float`, `string` |
| Declaração / atribuição | `int vida = 10;` `vida = vida - 1;` |
| Condicional | `se (c) { } senao se (c) { } senao { }` |
| Laço | `enquanto (c) { }` |
| Comentário | `// ...` |

Comandos do domínio:

| Comando | Efeito |
|---|---|
| `narrar a, b, c;` | imprime os valores e pula linha |
| `atacar alvo, dano;` | subtrai o dano (mínimo 0) e avisa se o alvo foi derrotado |
| `curar alvo, pontos;` | soma pontos de vida |
| `perguntar var;` | lê um valor do jogador |

### Operadores, do mais forte ao mais fraco

`-` e `nao` (unários); `* / %`; `+ -`; `< <= > >=`; `== !=`; `e`; `ou`.

### Regras semânticas

- Variáveis precisam ser declaradas antes do uso. Cada bloco `{ }` é um escopo; é permitido
  sombrear uma variável externa, mas não redeclarar no mesmo escopo.
- `int` é promovido para `float`; o contrário é erro.
- `+` soma números ou concatena duas strings (misturar é erro). `%` só aceita `int`.
- `/` entre inteiros trunca o resultado.
- Condições precisam ser lógicas (comparações ou `e`, `ou`, `nao`).
- `e` e `ou` avaliam sempre os dois lados (sem curto-circuito).
- `se`, `e`, `ou`, `nao` e os nomes dos comandos são palavras reservadas.

A gramática completa está em `src/main/antlr4/com/uepb/Masmorra.g4`. Strings aceitam `\n` e `\"`.

## Fases

1. Léxica e sintática: ANTLR4 (`Masmorra.g4`)
2. AST: `AstBuilder` e `ast/Node.java`
3. Semântica: `AnalisadorSemantico` e `TabelaSimbolos`
4. Geração de P-code: `GeradorPCode`

## Testes

`tests/validos/` funciona de ponta a ponta. Em `tests/invalidos/`, o prefixo do nome indica o
tipo de erro esperado (`lexico_`, `sintatico_`, `semantico_`).
