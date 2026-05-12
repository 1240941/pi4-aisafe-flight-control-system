/**
 * Core Flight DSL - textual grammar aligned with Project Requirements V2a 3.4.2-3.4.3.
 * Lexer rules (tokens) and parser rules (structure) in one combined grammar (ANTLR 4).
 * No embedded semantic actions: structure only; meaning is implemented in Java (listener, visitor, validator).
 * Keywords are case-insensitive (ANTLR 4.13).
 */
grammar CoreFlightDSL;

// Whole-file entry rule: **flightPlan**. When using the ANTLR IDE plugin or TestRig, select rule
// **flightPlan** — not `leg` or `segment` — or the first token will be wrong (e.g. "expecting LEG").

options { caseInsensitive = true; }

flightPlan
    : FLIGHT flightId=IDENTIFIER flightType LBRACE leg+ RBRACE EOF
    ;

flightType
    : REGULAR
    | CHARTER
    ;

leg
    : LEG LBRACE
        DEPARTURE dep=airportCode
        ARRIVAL arr=airportCode
        ROUTE LBRACE FROM origin=airportCode TO destination=airportCode RBRACE
        segment+
        FUEL LBRACE fuelQty=NUMERIC fuelUnit=IDENTIFIER RBRACE
        (DEPARTURE_TIME depTime=STRING)?
      RBRACE
    ;

segment
    : SEGMENT LBRACE
        FROM signedNumber signedNumber signedNumber IDENTIFIER
        TO signedNumber signedNumber signedNumber IDENTIFIER
        WIDTH NUMERIC IDENTIFIER WIND NUMERIC NUMERIC IDENTIFIER
      RBRACE
    ;

signedNumber
    : MINUS? n=NUMERIC
    ;

airportCode
    : IDENTIFIER
    ;

// Lexer
FLIGHT      : 'FLIGHT' ;
LEG         : 'LEG' ;
DEPARTURE   : 'DEPARTURE' ;
ARRIVAL     : 'ARRIVAL' ;
ROUTE       : 'ROUTE' ;
FROM        : 'FROM' ;
TO          : 'TO' ;
SEGMENT     : 'SEGMENT' ;
FUEL        : 'FUEL' ;
WIDTH       : 'WIDTH' ;
WIND        : 'WIND' ;
REGULAR     : 'REGULAR' ;
CHARTER     : 'CHARTER' ;
DEPARTURE_TIME : 'DEPARTURE_TIME' ;

LBRACE : '{' ;
RBRACE : '}' ;
MINUS  : '-' ;

STRING : '"' (~["\r\n] | '\\"')* '"' ;

NUMERIC : [0-9]+ ('.' [0-9]+)? ;

IDENTIFIER
    : [A-Z_][A-Z0-9_]*
    ;

LINE_COMMENT : '//' ~[\r\n]* -> skip ;
WS           : [ \t\r\n]+ -> skip ;
