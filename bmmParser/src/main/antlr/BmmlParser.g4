//
//  description: Antlr4 grammar for openEHR BMM Language based on BMM meta-model.
//  author:      Thomas Beale <thomas.beale@openehr.org>
//  support:     openEHR Specifications PR tracker <https://openehr.atlassian.net/projects/SPECPR/issues>
//  copyright:   Copyright (c) 2016- openEHR Foundation <http://www.openEHR.org>
//  license:     Apache 2.0 License <http://www.apache.org/licenses/LICENSE-2.0.html>
//

parser grammar BmmlParser;
options { tokenVocab=BmmlLexer; }
import ElParser;


// ========================== BMML Classes ==========================

bmmModuleDef: bmmModuleImport* bmmModuleDecl SYM_END EOF ;

bmmModuleImport: SYM_IMPORT bmmModuleImportId ';' ;

bmmModuleImportId: namespaceId ':' bmmModelComponent ;

bmmModelComponent: LC_ID ;

bmmModuleDecl: bmmClassDecl | bmmEnumDecl ;

bmmClassDecl: SYM_ABSTRACT? SYM_BUILTIN? SYM_CLASS classNameDecl bmmClassInheritDecl? bmmFeatureGroup* bmmInvariantDecl? ;

bmmClassInheritDecl: SYM_INHERIT typeId ( ',' typeId )* ;

bmmEnumDecl: SYM_ENUMERATION classNameDecl bmmEnumBaseDecl bmmEnumFeatureGroup ;

bmmEnumBaseDecl: SYM_BASE_TYPE simpleTypeId ;

// -------------------- enumerations -----------------------

bmmEnumFeatureGroup: bmmFeatureGroupDecl bmmEnumFeatureDecl+ ;

bmmEnumFeatureDecl: ( bmmIntegerEnumDecl | bmmStringEnumDecl ) ';' ;

bmmIntegerEnumDecl: bmmVarId '(' INTEGER ')' ;

bmmStringEnumDecl: bmmVarId '(' STRING ')' ;

// -------------------- constants, singletons, properties -------------------

bmmFeatureGroup: bmmFeatureGroupDecl ( bmmFeatureDecl ';' )+ ;

bmmFeatureGroupDecl: SYM_FEATURE_GROUP '(' STRING ')' ;

bmmFeatureDecl: constantDecl | bmmSingletonDecl | bmmPropertyDecl | bmmRoutineDecl ;

bmmSingletonDecl: bmmStaticId ':' typeId SYM_EQ statementBlock ;

bmmPropertyDecl: SYM_PROPERTY bmmVarId ( ':' | ':?' ) typeId ( SYM_ASSIGNMENT elExpression )? ;


// ------------------------------ routines -----------------------------------

bmmRoutineDecl: SYM_ABSTRACT? ( bmmProcedureDecl | bmmFunctionDecl ) bmmPrecondBlock? bmmStatementBlock? bmmPostcondBlock? ;

bmmProcedureDecl: SYM_PROCEDURE bmmFeatureName bmmArgsDecl? ;

bmmFunctionDecl: SYM_FUNCTION bmmFeatureName bmmArgsDecl? ( ':' | ':?' ) typeId bmmAliasBlock? ;

// A bit ugly, but we need to allow certain keywords as routine names
bmmFeatureName: LC_ID | SYM_FOR_ALL | SYM_THERE_EXISTS | SYM_MATCHES | SYM_ASSERT ;

// nullable args not allowed - use overloads
bmmArgsDecl: '(' bmmArgDecl ( ',' bmmArgDecl )* ')' ;
bmmArgDecl: bmmVarId ':' typeId ;

bmmAliasBlock: SYM_ALIAS bmmAliasId ( ',' bmmAliasId )* ';' ;
bmmAliasId: STRING ;
bmmPrecondBlock: SYM_PRECOND assertion+ ;
bmmPostcondBlock: SYM_POSTCOND assertion+ ;

bmmStatementBlock: SYM_DO statement+ ;

// ------------------------------ Identifiers ----------------------------------

bmmVarId: LC_ID ;
bmmStaticId: UC_ID ;

classNameDecl: simpleTypeId ( '<' classGenParmName ( ',' classGenParmName )* '>' )? ;
classGenParmName: simpleTypeId ( ':' typeId )? ;

// ------------------------------ invariants -----------------------------------

bmmInvariantDecl: SYM_INVARIANT assertion+ ;


