/**
 * US083 — Core Flight DSL (block-oriented textual grammar).
 * Keywords case-insensitive; identifiers and airport codes preserve case.
 */
grammar FlightDSL;

@header {
package gen;
}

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
        FUEL LBRACE fuelQty=NUMERIC unit=fuelUnit RBRACE
        (DEPARTURE_TIME depTime=dateTime)?
      RBRACE
    ;

segment
    : SEGMENT LBRACE
        FROM signedNumber signedNumber signedNumber segmentUnit
        TO signedNumber signedNumber signedNumber segmentUnit
        WIDTH NUMERIC segmentUnit WIND NUMERIC NUMERIC segmentUnit
      RBRACE
    ;

fuelUnit
    : UNIT
    ;

segmentUnit
    : IDENTIFIER
    ;

dateTime
    : STRING
    | DATETIME
    ;

signedNumber
    : MINUS? n=NUMERIC
    ;

airportCode
    : AIRPORT_CODE
    ;

FLIGHT         : 'flight' ;
LEG            : 'leg' ;
DEPARTURE      : 'departure' ;
ARRIVAL        : 'arrival' ;
ROUTE          : 'route' ;
FROM           : 'from' ;
TO             : 'to' ;
SEGMENT        : 'segment' ;
FUEL           : 'fuel' ;
WIDTH          : 'width' ;
WIND           : 'wind' ;
REGULAR        : 'regular' ;
CHARTER        : 'charter' ;
DEPARTURE_TIME : 'departure_time' ;

LBRACE    : '{' ;
RBRACE    : '}' ;
LPAREN    : '(' ;
RPAREN    : ')' ;
LBRACK    : '[' ;
RBRACK    : ']' ;
COMMA     : ',' ;
COLON     : ':' ;
SEMICOLON : ';' ;
MINUS     : '-' ;

STRING : '"' (~["\r\n] | '\\"')* '"' ;

DATETIME
    : [0-9][0-9][0-9][0-9] '-' [0-9][0-9] '-' [0-9][0-9] 'T'
      [0-9][0-9] ':' [0-9][0-9] (':' [0-9][0-9])?
    ;

NUMERIC : [0-9]+ ('.' [0-9]+)? ;

UNIT : 'kg' | 'l' | 'm' | 'm/s' ;

fragment LETTER : [a-zA-Z] ;
AIRPORT_CODE : LETTER LETTER LETTER (LETTER)? ;

IDENTIFIER : [a-zA-Z_] [a-zA-Z0-9_]* ;

LINE_COMMENT : '//' ~[\r\n]* -> skip ;
WS           : [ \t\r\n]+ -> skip ;
