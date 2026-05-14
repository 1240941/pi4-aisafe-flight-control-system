/**
 * Core Flight DSL — textual form aligned with the flight-plan JSON (ID, Type, Route,
 * DepartureTime, Leg with Departure/Arrival/Fuel/Flight Profile/Segments).
 * Structure only; semantics in Java (visitor, validator).
 */
grammar CoreFlightDSL;

@header {
package gen;
}

options { caseInsensitive = true; }

/** Root rule: one plan = one JSON-shaped document. */
flightPlan
    : PLAN LBRACE
        ID id=NUMERIC
        TYPE flightType
        ROUTE route=STRING
        DEPARTURE_TIME depTime=STRING
        leg+
      RBRACE EOF
    ;

flightType
    : REGULAR
    | CHARTER
    ;

leg
    : LEG LBRACE
        DEPARTURE dep=IDENTIFIER
        ARRIVAL arr=IDENTIFIER
        FUEL LBRACE QUANTITY fuelQty=NUMERIC UNIT fuelUnit=IDENTIFIER RBRACE
        FLIGHT_PROFILE LBRACE flightProfile RBRACE
        SEGMENTS LBRACE segmentEntry+ RBRACE
      RBRACE
    ;

flightProfile
    : CLIMB LBRACE climbRow+ RBRACE
      DESCEND LBRACE descendRow+ RBRACE
      CRUISE LBRACE SPEED cruiseSpeedDim RBRACE
    ;

climbRow
    : LBRACE
        ALTITUDE altDim=dimBlock
        SPEED spdDim=dimBlock
        RATE_CLIMB rateDim=dimBlock
      RBRACE
    ;

descendRow
    : LBRACE
        ALTITUDE altDim=dimBlock
        SPEED spdDim=dimBlock
        RATE_DESCENT rateDim=dimBlock
      RBRACE
    ;

dimBlock
    : LBRACE dimValue RBRACE
    ;

dimValue
    : VALUE v=NUMERIC UNIT u=IDENTIFIER
    | QUANTITY v=NUMERIC UNIT u=IDENTIFIER
    ;

cruiseSpeedDim
    : LBRACE dimValue RBRACE
    ;

segmentEntry
    : LBRACE
        MODE segmentMode=IDENTIFIER
        START startWp=waypointBlock
        END endWp=waypointBlock
      RBRACE
    ;

waypointBlock
    : LBRACE
        LATITUDE lat=signedNumber
        LONGITUDE lon=signedNumber
        ALTITUDE LBRACE QUANTITY altQty=NUMERIC UNIT altUnit=IDENTIFIER RBRACE
      RBRACE
    ;

signedNumber
    : MINUS? n=NUMERIC
    ;

// --- Lexer (longer / compound keywords before shorter ones) ---
DEPARTURE_TIME : 'DEPARTURE_TIME' ;
FLIGHT_PROFILE : 'FLIGHT_PROFILE' ;
RATE_DESCENT   : 'RATE_DESCENT' ;
RATE_CLIMB     : 'RATE_CLIMB' ;
SEGMENTS       : 'SEGMENTS' ;
LONGITUDE      : 'LONGITUDE' ;
LATITUDE       : 'LATITUDE' ;
ALTITUDE       : 'ALTITUDE' ;
QUANTITY       : 'QUANTITY' ;
DEPARTURE      : 'DEPARTURE' ;
ARRIVAL        : 'ARRIVAL' ;
DESCEND        : 'DESCEND' ;
CHARTER        : 'CHARTER' ;
REGULAR        : 'REGULAR' ;
CRUISE         : 'CRUISE' ;
SPEED          : 'SPEED' ;
ROUTE          : 'ROUTE' ;
START          : 'START' ;
MODE           : 'MODE' ;
TYPE           : 'TYPE' ;
UNIT           : 'UNIT' ;
VALUE          : 'VALUE' ;
CLIMB          : 'CLIMB' ;
LEG            : 'LEG' ;
END            : 'END' ;
FUEL           : 'FUEL' ;
PLAN           : 'PLAN' ;
ID             : 'ID' ;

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
