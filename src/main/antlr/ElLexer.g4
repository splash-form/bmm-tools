//
//  description: Antlr4 grammar for openEHR Expression Language baed on BMM meta-model.
//  author:      Thomas Beale <thomas.beale@openehr.org>
//  contributors:Pieter Bos <pieter.bos@nedap.com>
//  support:     openEHR Specifications PR tracker <https://openehr.atlassian.net/projects/SPECPR/issues>
//  copyright:   Copyright (c) 2016- openEHR Foundation <http://www.openEHR.org>
//  license:     Apache 2.0 License <http://www.apache.org/licenses/LICENSE-2.0.html>
//

lexer grammar ElLexer;
import Cadl2Lexer, SymbolsLexer, GeneralIdsLexer;

// The COMMENT channel receives all regular comments; the NOTCE channel
// receives only header comments at the top of a file, usually containing
// meta-data items like author, license, support URL etc.
channels {
    COMMENT, NOTICE
}

// ------------------ lines and comments ------------------

//
// Block comment line containing header comments at the top of a file, usually containing
// meta-data items like author, license, support URL etc, looks like this.
//
// +------------------ (at least 4 dashes)
// |
// |
// +------------------
//
// Note that we soak up the whitespace to keep the indent if there is one
//
NOTICE_CMT_START : '+----------' '-'* WS* EOL -> channel(NOTICE), pushMode(IN_NOTICE) ;

// BMM style comments using vertical bars
// Any empty comment line consumes the EOL, otherwise we can't recognise it.
BLOCK_CMT_LINE_EMPTY : WS* '|' WS* EOL -> channel(COMMENT) ;

// Block comment line containing content; assumed to be Asciidoc / markdown
// We detect it by looking for a newline to the left, i.e. the bar character
// has to be the first non-white space char on the line
BLOCK_CMT_LINE : { _input.LA(-1) == '\n'.code }? WS* '|' [ \t] ~[\r\n]+ EOL -> channel(COMMENT) ;

// TODO: probably get rid of this style of comment
CMT_LINE : '--' ~[\r\n]* -> channel(COMMENT) ;

// These are used in decision tables, but are really comments
BLOCK_DELIM : '====' '='* EOL ;

EOL      : '\r'? '\n'   -> channel(HIDDEN) ;
WS       : [ \t\r]+     -> channel(HIDDEN) ;

// --------- keywords ----------

SYM_RESULT  : 'Result' ;
SYM_SELF    : 'Self' ;
SYM_IN      : 'in' ;
SYM_CHOICE  : 'choice' ;
SYM_CASE    : 'case' ;

// --------- symbols ----------
SYM_ASSIGNMENT: ':=' ;
SYM_INTERROGATION: '?' ;
SYM_LEFT_GUILLEMET: '«' ;
SYM_RIGHT_GUILLEMET: '»' ;

SYM_BROKEN_BAR: '¦' ;

SYM_DOUBLE_MINUS: '--' ;
SYM_DOUBLE_PLUS: '++' ;

SYM_THEN     : 'then' | 'THEN' ;
SYM_AND      : 'and' | 'AND' | '∧' ;
SYM_OR       : 'or' | 'OR' | '∨' ;
SYM_XOR      : 'xor' | 'XOR' ;
SYM_NOT      : 'not' | 'NOT' | '!' | '~' | '¬' ;
SYM_IMPLIES  : 'implies' | '⇒' | '→' ;
SYM_IFF      : '⇔' | '↔' ;
SYM_FOR_ALL  : 'for_all' | '∀' ;
SYM_THERE_EXISTS: 'there_exists' | '∃' ;
SYM_MATCHES  : 'matches' | 'is_in' | '∈' ;
SYM_ASSERT   : 'assert' ;

BOUND_VARIABLE_ID: '$' LC_ID ;

// ---------- local code that are not ADL codes -------
// e.g. [heart_rate]
LOCAL_TERM_CODE_REF: '[' ALPHANUM_US_CHAR+ ']' ;


// ----------------- MODE: IN_NOTICE --------------------
mode IN_NOTICE ;
NOTICE_CMT_END : '+----------' '-'* EOL_2 -> channel(NOTICE), popMode ;
NOTICE_CMT_LINE : '|' [ \t] ~[\r\n]* EOL_2 -> channel(NOTICE) ;
EOL_2    : '\r'? '\n'   -> channel(NOTICE) ;
WS_2     : [ \t\r]+     -> channel(NOTICE) ;
