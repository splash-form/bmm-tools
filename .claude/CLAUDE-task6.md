# Objective

Validate the assertions of BMM classes: the invariants of classes, and the pre- and
post-conditions of routines. Validation may be done in stages: names first (does each reference
resolve in the flat form of the class, etc.), then operators, then types.

## Starting point

`BmmModelValidator.validateAssertions` (added by hand) walks the invariants and the pre- and
post-conditions of each class, calling an empty `validateExpression`.

How expressions are built today:

* `BmmClassBuilderVisitor` builds the EL expressions in pass 1, class by class, before the model
  is built (`bmmModel.finalise()`), so neither the flat forms of classes nor the types of
  features are available yet.
* Every reference is built by name only: `ElPropertyRef.definition`, `ElVariableRef.definition`,
  `ElAgent.definition` and `ElOperator.call` are `lateinit` and never set, so `evalType()` throws on
  almost every node, and an operator is only its symbol (`BmmOperator(listOf(">="))`).
* The builder guesses the kind of each reference: in an invariant, every lower-case name becomes an
  `ElPropertyRef`, including functions of no arguments written without brackets (`is_integral`),
  constants (`pk_percent`) and the variables of `∀`/`∃` (`e` in `∀e:events ¦ e.offset…`).
* A bad expression can abort the build of a class (`visitElExprParen` calls `require`).

The test models: openehr-bmm has 102 classes with invariants (of 429), splashlang-bmm 36; there are
138 pre- or post-condition lines between them. They use chained references, constants, a type
scoper (`BMM_DEFINITIONS.create_schema_id(…)`), `self`, `∀`/`∃`, `∃x`, container functions
(`items.is_empty()`), and operators in symbol and ASCII forms (`⇒`, `⊻`, `¬`, `>=`).

## Strategy: build the expressions in a second pass

Pass 1 builds only the structure (classes, features, types), as it does now, but no expressions.
After `bmmModel.finalise()`, a second visitor pass over the same parse trees (kept in
`bmmModelBuildContext.bmmClassAsts` and `bmmEnumAsts`) builds all the expressions and statements,
with all classes, ancestors and flat forms available, so that names and types can be resolved as the
expressions are built:

* each node is built as the right kind, once, with its definition set: no guessing, no rewriting
  of trees afterwards;
* the visitor builds bottom-up (scopers before the features they scope, operands before their
  operator), so the type of each sub-expression is known when the next is built, and an operator can
  be bound to its aliased function when built;
* errors can give the line and column of each name or mismatch, from the parse tree;
* statements are covered too: local declarations (in scope in declaration order), assignments,
  procedure calls, `assert`, constant values and property defaults;
* pass 1 becomes purely structural: a bad expression no longer breaks the structure of a class.

### What has to change

1. Split the visitor: the expression part of `BmmClassBuilderVisitor` (the `elExpr*` visitors, the
   assertions and the statements) moves to a new `BmmExpressionBuilderVisitor`; pass 1 no longer
   visits expressions. Both need `typeId` → `BmmType` building (for type scopers and local
   declarations): a shared base class or helper.
2. Pass 2 needs, for each parse-tree node, the model object it belongs to (routine, constant,
   property, tagged expression): pass 1 records these in identity maps.
3. Pass 1 still creates the containers, and pass 2 fills them in: `finalise()` already computes flat
   forms, and `BmmClassFlattener` makes shallow clones, which share the features and the
   `BmmTaggedExpression`s, so an `expression` set later is seen through them (but an invariant added
   later would be missing from a clone's `invariants`). So pass 1 creates and adds the
   `BmmTaggedExpression`s (name, line, source text), and pass 2 sets their `expression`. Likewise
   `BmmConstant` needs a settable `generator` (`BmmGenericType.propertiesSubstituted` copies
   constants with their generator, so only after pass 2), and property defaults.
4. Add the pass to the builder (e.g. `buildExpressions()`, between built and validated);
   `BmmModelValidator.validateAssertions` then only reports what the builder recorded, or goes.

### Resolution rules

* Scope: the flat class; for a pre- or post-condition, the routine's parameters and locals, and
  `Result` (post-condition of a function only); the variables of `∀`/`∃`, stacked.
* Unscoped name: a `∀`/`∃` variable, then a parameter or local, then a flat feature of the class (a
  property, or a function of no parameters, by uniform access, as `validateConformance` allows).
* Scoped `a.b.c`: the scoper first, then the name in the flat features of the scoper's type; an
  `ElTypeRef` scoper looks in that class's flat features.
* Function call: a `BmmFunction` of the flat features, with the right number of arguments.
* `ElStaticRef`: a constant of the flat features; lower-case constants and enumeration literals
  (`pk_percent`) need a rule of their own.
* `∀`/`∃`: the scoper must be a container; its item type is bound to the variable in the body.
* Generic substitution through chains: in `items.first.name`, `first : V` must become `ELEMENT`
  (`substituted()`, `propertiesSubstituted`).
* Containers: `BmmContainerType.flatFeatures` returns the item type's features, but expressions need
  those of the container class (with `V` substituted), e.g. `contacts.is_empty()`: a lookup of
  its own for expressions, leaving `flatFeatures` (used by property paths) as is.

### Operators

* An operator is bound to the function of the left operand's type (the only operand for a prefix
  operator) whose `operatorDefinition` has the symbol (an index of symbol → function per class).
* Spellings: the builder keeps the token text, and a token has several spellings (`SYM_AND`:
  `and`/`AND`/`∧`; `SYM_IMPLIES`: `implies`/`⇒`/`→`; `SYM_NE`: `/=`/`!=`/`≠`), of which the aliases
  list only some: record the token type, or match all the spellings of a token.
* Infix or prefix (unary versus binary `-`): by the function's number of parameters
  (`BmmOperatorPosition` is never set by the builder).
* Built-ins: `∃x` (void test) is not a model function, and openEHR's `Any` has no `=` alias
  (splashlang's has): `=`, `≠` and `∃` need built-in definitions (Boolean).
* Literals: `ElLiteral` types are the `BmmBuiltins` placeholders (featureless classes not in the
  model), so they must be mapped to the model's `Boolean`, `Integer`, `String` etc.

### Types

* Each assertion is Boolean; arguments conform to their parameters (with the scoper's generic
  parameters substituted: `has(v: V)` on `List<ELEMENT>`); operands likewise (an operator is a
  call); `∀`/`∃` bodies are Boolean; `=`/`≠` operands conform one way or the other (`typeConforms`).
* To avoid false errors: Integer to Real promotion (`accuracy = 0`, `accuracy : Real`; Integer does
  not inherit from Real in openEHR), enumerated types against literals, function-typed parameters
  (`for_all(test: (V) -> Boolean)`), formal generic parameters (checked against their constraints).

### Reporting

Warnings to begin with: `validateModel` sets `CS_VALIDATED` only if there are no errors, so errors
would stop RMs that validate today from validating in both workbenches and awb. Raise them to errors
once a sweep over openehr-bmm and splashlang-bmm is clean.

## Steps

1. The refactoring, with no change in behaviour: split the visitor, build the expressions in pass 2
   as unresolved trees exactly as today; the existing tests pass, and the models built (e.g.
   their BMML or Antora output) are the same.
2. Resolution of names while building: the right node kinds, definitions set, container lookups,
   warnings for names not resolved; a sweep test over both model sets.
   Done as follows:
   * The EL grammar's chains are recursive: `elScopedFeatureRef: elScopedFeatureRef '.' elBareRef
     | elScoper '.' elBareRef ; elScoper: elBareRef | typeId ;` (rule names kept, so amm-tools'
     pass-through visitors still compile). Pass 2 builds a chain recursively: the scoper first,
     then the name in the features of the scoper's type.
   * A simple type name heading a chain parses as a constant id: resolved as a constant, else as
     a class (`ElTypeRef`).
   * `self` (lower case, not a token) is taken as `Self`, with a warning ("did you mean 'Self'?"); `super (…)` in a function is a call of its
     precursor, bound to the function itself; an abstract property is an `ElPropertyRef`
     (`ElPropertyRef.definition` is now a `BmmFeature`).
   * Definitions of features found through a generic type are the substituted copies, so that
     `evalType()` gives the substituted type.
   * `ElValueGenerator.isResolved` tells whether the definition is set. An unresolved name is
     warned once; the rest of its chain is built unresolved, silently.
   * Not resolved yet: `$` data-source variables, `∀`/`∃` over a container class without
     `for_all`/`there_exists`, locals (pass 1 builds none), operators.
   * Sweep (`BmmAssertionSweepTest`): 257 warnings in openehr-bmm, 107 in splashlang-bmm, all
     names missing from the models as far as checked (e.g. `String.is_equal`, `List.i_th`,
     `terminology()`/`code_set()`, `Iso8601_date_time` using `Iso8601_time`'s functions).
     Unit tests: `BmmExpressionResolutionTest`, on the test class `EXPR_REFS`.
3. Operators bound to their aliased functions, with the built-in fallbacks.
   Done as follows:
   * An operator is bound, when built, to the function of the type of its left operand (the only
     one of a prefix operator) whose `alias` has any spelling of its token
     (`ElDefinitions.OPERATOR_SPELLINGS`: `AND` binds `alias "and", "∧"`; `%` binds `mod`), with as
     many parameters as it has other operands (which tells unary from binary `-`): an index of
     (alias, number of parameters) → function per type. `ElOperator.call` is the call of that
     function, with the other operands as its arguments (the left operand, its target, held by
     the operator); `ElOperator.isResolved` tells whether it is set. `BmmOperator.position` is now
     set by pass 1 (prefix if no parameters).
   * Built-ins (`BmmBuiltinOperators`, of the model's `Boolean` and `Any`): `=` (`equal`), `≠`
     (`not_equal`) and the prefix `∃` (`is_attached`), used if the type has no function of that
     alias, and whatever the type of the operand (also if not known).
   * Literals are typed by the model's classes (`Integer`, `String`; `Decimal` → `Real`, `Date` →
     `Iso8601_date` etc. in openEHR), not the `BmmBuiltins` placeholders.
   * `x matches {…}` (`∈`) is built as an `ElMatches` of `x`, typed as the model's `Boolean` (it
     was not built, which left the operand stack wrong); its constraint is not built yet.
   * An operator not bound is warned ("no infix operator '<' in type CAR") only if the type of
     its target is known; unbound silently if not (an unresolved operand, already warned).
   * Fixed: the copy of a function made by generic substitution (`BmmGenericType`) lost its
     parameters and alias. `ElExpressionIterator` no longer visits `ElOperator.call` (its
     arguments are the operands, visited already).
   * Sweep: openehr-bmm 550 operators in 309 assertions, 515 bound, 1 warned (`time - width`:
     `DV_DATE_TIME.subtract` has no `alias "-"`), 34 with an unresolved operand; splashlang-bmm
     235, 229 bound, 6 with an unresolved operand. Unit tests: `BmmOperatorBindingTest`, on
     the test class `EXPR_OPS`.
   * Not yet: `ElMatches.evalType()` and `ElPredicate` still give the placeholder `Boolean`;
     unary `-` has no syntax in expressions; the ternary `?:` is not built.
4. Type checks.
   Done as follows, in `BmmModelValidator.validateAssertions`/`validateExpression`, on the
   expressions as built (names and operators resolved), as warnings:
   * Each assertion is a `Boolean`, and so is the body of each `∀`/`∃`.
   * The arguments of each call, and the right operand of each infix operator, conform to the
     parameters of the function, with the generic parameters of the type of the target
     substituted: those of its class and of its ancestors (`has (v: V)`, of `Container<V>`, on a
     `List<CAR>` takes a `CAR`). Parameters of function type (agents: `for_all`) are not checked.
   * The operands of `=`/`≠` conform one way or the other.
   * Besides `typeConforms`: `Integer` promotes to `Integer64`, `Real`, `Double`, `Decimal`, and
     `Real` to `Double`; an enumeration conforms to its underlying type, and back.
   * Only what is resolved, of known type, is checked (`knownType()`, shared with the builder).
   * Fixed: character literals were typed `String` (`BmmCharacterValue`).
   * Sweep (with the openehr-bmm models as edited on 2026-11-21): openehr-bmm 8 type warnings,
     all real: `String.is_equal` declared as returning `String` (4), `PARTY_REF` compared with
     `PARTY`, `languages_available.has (original_language)` (a `Terminology_code` in a
     `List<String>`), `cardinality_conforms_to`/`existence_conforms_to` called with an
     `ARCHETYPE_CONSTRAINT`, not a `C_ATTRIBUTE`; splashlang-bmm 2 (the latter two). Unit tests:
     `BmmExpressionTypeTest`, on the test class `EXPR_TYPES`.
   * Not yet: formal generic parameters of an unscoped call in a generic class are checked only
     against their constraints; operands of prefix operators are not checked (`¬` of a
     non-`Boolean` binds no function, so is warned as unbound); the warnings are not yet raised
     to errors (see Reporting).

# Testing

* Step 1: the existing bmmParser, bmmModel and bmmPublish tests pass; the output of the publishers for
  openehr-bmm and splashlang-bmm is unchanged.
* Steps 2-4: unit tests of each rule, on small BMML models; a sweep test over openehr-bmm and
  splashlang-bmm reporting the counts of warnings, as for the cADL tokenizer test in amm-tools.
