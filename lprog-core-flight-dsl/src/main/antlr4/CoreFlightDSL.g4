/**
 * US120 — Core Flight DSL (formal ANTLR grammar).
 * US121 imports files that conform to this language only.
 * Keywords case-insensitive; identifiers and airport codes preserve case.
 */
grammar CoreFlightDSL;

@header {
package gen;
}

options { caseInsensitive = true; }

flightPlan
    : FLIGHT flightId=flightIdentifier flightType LBRACE leg+ RBRACE EOF
    ;

flightIdentifier
    : FLIGHT_ID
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
    : SEGMENT_UNIT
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
MINUS     : '-' ;

STRING : '"' (~["\r\n] | '\\"')* '"' ;

DATETIME
    : [0-9][0-9][0-9][0-9] '-' [0-9][0-9] '-' [0-9][0-9] 'T'
      [0-9][0-9] ':' [0-9][0-9] (':' [0-9][0-9])?
    ;

NUMERIC : [0-9]+ ('.' [0-9]+)? ;

UNIT : 'kg' | 'l' ;

SEGMENT_UNIT : 'ft' | 'nm' | 'kt' | 'm' | 'm/s' ;

fragment LETTER : [a-z] ;
AIRPORT_CODE : LETTER LETTER LETTER (LETTER)? ;

FLIGHT_ID : LETTER LETTER [0-9] [0-9] [0-9] [0-9]? ;

IDENTIFIER : [a-z_] [a-z0-9_]* ;

LINE_COMMENT : '//' ~[\r\n]* -> skip ;
WS           : [ \t\r\n]+ -> skip ;
