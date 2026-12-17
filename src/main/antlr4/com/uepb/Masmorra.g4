grammar Masmorra;

programa    : comando* EOF ;

comando     : declaracao
            | atribuicao
            | condicional
            | laco
            | narrar
            | atacar
            | curar
            | perguntar
            | bloco
            ;

declaracao  : tipo ID ('=' expr)? ';' ;
tipo        : 'int' | 'float' | 'string' ;
atribuicao  : ID '=' expr ';' ;

condicional : 'se' '(' expr ')' bloco ('senao' (bloco | condicional))? ;
laco        : 'enquanto' '(' expr ')' bloco ;
bloco       : '{' comando* '}' ;

narrar      : 'narrar' expr (',' expr)* ';' ;
atacar      : 'atacar' ID ',' expr ';' ;
curar       : 'curar' ID ',' expr ';' ;
perguntar   : 'perguntar' ID ';' ;

expr        : '(' expr ')'                              # Parenteses
            | op=('-' | 'nao') expr                     # Unario
            | expr op=('*' | '/' | '%') expr            # Binaria
            | expr op=('+' | '-') expr                  # Binaria
            | expr op=('<' | '<=' | '>' | '>=') expr    # Binaria
            | expr op=('==' | '!=') expr                # Binaria
            | expr op='e' expr                          # Binaria
            | expr op='ou' expr                         # Binaria
            | INT                                       # Inteiro
            | FLOAT                                     # Decimal
            | STRING                                    # Texto
            | ID                                        # Variavel
            ;

INT         : [0-9]+ ;
FLOAT       : [0-9]+ '.' [0-9]+ ;
STRING      : '"' ( '\\' ["n] | ~["\\\r\n] )* '"' ;
ID          : [a-zA-Z_] [a-zA-Z_0-9]* ;
COMENTARIO  : '//' ~[\r\n]* -> skip ;
ESPACO      : [ \t\r\n]+ -> skip ;
