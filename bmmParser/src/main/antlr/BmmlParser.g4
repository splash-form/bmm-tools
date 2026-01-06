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

bmmModuleImport: SYM_IMPORT bmmNamespaceId ';' ;

bmmNamespaceId: bmmNamespaceSegmentId ( '.' bmmNamespaceSegmentId )+ ;

bmmNamespaceSegmentId: LC_ID | UC_ID | WEB_ID ;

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

bmmFeatureGroup: bmmFeatureGroupDecl bmmFeatureDecl+ ;

bmmFeatureGroupDecl: SYM_FEATURE_GROUP '(' STRING ')' ;

bmmFeatureDecl: ( bmmInstantiableFeatureDecl | bmmRoutineDecl ) ';' ;

bmmInstantiableFeatureDecl: bmmStaticDecl | bmmPropertyDecl ;

bmmStaticDecl: constantDecl | bmmSingletonDecl ;

bmmSingletonDecl: bmmStaticId ':' typeSpecifier SYM_EQ statementBlock ;

bmmPropertyDecl: SYM_PROPERTY bmmVarId ( ':' | ':?' ) typeSpecifier ;


// ------------------------------ routines -----------------------------------

bmmRoutineDecl: SYM_ABSTRACT? ( bmmProcedureDecl | bmmFunctionDecl ) bmmPrecondBlock? bmmStatementBlock? bmmPostcondBlock? ;

bmmProcedureDecl: SYM_PROCEDURE bmmVarId bmmArgsDecl? ;

bmmFunctionDecl: SYM_FUNCTION bmmVarId bmmArgsDecl? ( ':' | ':?' ) typeSpecifier ;

// nullable args not allowed - use overloads
bmmArgsDecl: '(' bmmArgDecl ( ',' bmmArgDecl )* ')' ;
bmmArgDecl: bmmVarId ':' typeSpecifier ;

bmmPrecondBlock: SYM_PRECOND ( elBooleanExpr ';' )+ ;
bmmPostcondBlock: SYM_POSTCOND ( elBooleanExpr ';' )+ ;

bmmStatementBlock: SYM_DO statement+ ;

// ------------------------------ Identifiers ----------------------------------

bmmVarId: LC_ID ;
bmmStaticId: UC_ID ;

// ------------------------------ invariants -----------------------------------

bmmInvariantDecl: SYM_INVARIANT ( assertion ';' ) + ;

// ------------------------------ types -----------------------------------

typeSpecifier: ( containerTypeSpecifier | indexedContainerTypeSpecifier | modelTypeSpecifier  ) ;
modelTypeSpecifier: typeId bmmValueConstraint? ;
containerTypeSpecifier: containerType modelTypeSpecifier '>' ;
containerType: SYM_MULTIPLICITY_SET | SYM_MULTIPLICITY_ARRAY | SYM_MULTIPLICITY_LIST;
indexedContainerTypeSpecifier: SYM_MULTIPLICITY_MAP modelTypeSpecifier ',' modelTypeSpecifier '>' ;

bmmValueConstraint: SYM_LEFT_GUILLEMET bmmNamespaceId SYM_RIGHT_GUILLEMET ;

classNameDecl: simpleTypeName ( '<' classGenParmName ( ',' classGenParmName )* '>' )? ;
classGenParmName: simpleTypeName ( ':' typeId )? ;
