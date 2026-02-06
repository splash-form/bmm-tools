# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

bmm-tools is a Kotlin/JVM toolchain for parsing, modeling, and publishing Business Metadata Model (BMM) definitions. It reads BMM source files written in BMML syntax, builds an in-memory object model with type systems and class hierarchies, and can publish models to AsciiDoc documentation format.

## Build Commands

```bash
./gradlew build                  # Build all modules (includes ANTLR code generation)
./gradlew run                    # Run BmmPublisher (entry point in bmmPublish)
./gradlew test                   # Run all tests
./gradlew :bmmParser:test        # Run tests for a single module
./gradlew check                  # Run all checks including tests
./gradlew clean                  # Clean build outputs
```

The application entry point is `bmmPublish/src/main/kotlin/App.kt`:
```
BmmPublisher <BMM absolute source root> <absolute publish root> <extension>
```

## Build System

- Gradle 8.7+ with Kotlin DSL and Gradle Wrapper
- Java 17 toolchain (configured in `buildSrc/src/main/kotlin/kotlin-jvm.gradle.kts`)
- Kotlin 2.1.20
- ANTLR 4.13.1 with `antlr-kotlin` 1.0.8 for Kotlin target code generation
- JUnit 5 for testing
- Convention plugin `convention.build-convention` applied to all modules
- Dependency versions defined in `gradle.properties` and `gradle/libs.versions.toml`

## Module Dependency Graph

```
bmmPublish  (application entry point)
├── bmmParser
│   ├── elParser        (base ANTLR parser framework, error handling)
│   └── bmmModel
│       └── utils       (Interval, MultiplicityInterval, utilities)
├── elParser
├── bmmModel
└── utils

testFixtures  (shared test utilities, used by bmmParser and elParser tests)
```

## Architecture

### bmmModel — Core Data Model
Package: `bmmModel.*`

The in-memory representation of BMM. Key subpackages:
- `model/` — `BmmModel` (root container), `BmmPackage`, `BmmModelElement`, `BmmFormalElement`
- `metaClass/` — `BmmClass`, `BmmSimpleClass`, `BmmGenericClass`, `BmmEnumeration`, `BmmEntity`
- `type/` — Type system: `BmmType`, `BmmSimpleType`, `BmmGenericType`, `BmmContainerType`, `BmmParameterType`, `BmmFunctionType`, `BmmSignature`
- `feature/` — `BmmProperty`, `BmmFunction`, `BmmProcedure`, `BmmOperator`, `BmmConstant`, `BmmVariable`, `BmmRoutine`
- `value/` — `BmmPrimitiveValue`, `BmmStringValue`, `BmmIntegerValue`, `BmmContainerValue`
- `statement/` — `BmmStatement`, `BmmStatementBlock`, `BmmRoutineDefinition`
- `definitions/` — `BmmDefinitions`, `BmmBuiltins`, `BmmTypeName`

### bmmParser — BMML Parser and Model Builder
Packages: `bmmParser`, `bmmBuilder`

Parses BMML source files and constructs `BmmModel` instances:
- `bmmParser/BmmlReader` — ANTLR lexer/parser setup using `BmmlLexer.g4` and `BmmlParser.g4`
- `bmmBuilder/BmmScanner` — Filesystem scanner that finds BMM source files
- `bmmBuilder/BmmBuilderManager` — Orchestrates multi-phase model building
- `bmmBuilder/BmmModelBuilderPhase1` — Processes enumerations and classes from AST
- `bmmBuilder/BmmModelAstContext`, `BmmClassAstContext`, `BmmEnumAstContext` — AST context wrappers
- `bmmBuilder/BmmClassGenerator` — Generates BmmClass instances from parsed AST

ANTLR grammars: `bmmParser/src/main/antlr/BmmlLexer.g4`, `BmmlParser.g4`
Generated sources go to: `build/generatedSrc/org/splashform/bmmParser/generated/`

### elParser — Expression Language Parser Framework
Packages: `antlr`, `common`, `cadlReader`, `elReader`

Base ANTLR parser infrastructure shared by bmmParser:
- `common/SyntaxReader` — Abstract base for all syntax readers
- `antlr/` — ANTLR error handling (`ANTLRParserErrors`, `CommonErrorListener`, `MultiSyntaxErrorCollector`)
- `cadlReader/Cadl2Reader` — cADL constraint language parser
- `elReader/ElReader` — Expression Language parser
- Multiple ANTLR grammars in `elParser/src/main/antlr/` (EL, cADL, PrimitiveTypes, AdlPath, etc.)

The bmmParser ANTLR grammars import token definitions from elParser grammars via the `-lib` flag.

### bmmPublish — Documentation Publisher
Package: `org.splashform.app`

Converts BMM models to AsciiDoc:
- `App.kt` — CLI entry point
- `AdocProcessor` — Orchestrates reading a BMM library and publishing all models
- `BmmClassConverter` — Converts individual BMM classes to AsciiDoc
- `AsciidocFormatter` / `Formatter` — Output formatting
- `AdocRewriter` — AsciiDoc text rewriting

### utils — Shared Utilities
Package: `utils`

Generic interval types: `Interval`, `ProperInterval`, `PointInterval`, `MultiplicityInterval`

## ANTLR Code Generation

Both `bmmParser` and `elParser` use the `com.strumenta.antlr-kotlin` Gradle plugin. The default `generateGrammarSource` task is disabled; instead, a custom `generateKotlinGrammarSource` task generates Kotlin sources. This task runs automatically before Kotlin compilation.

Grammar files are in `src/main/antlr/` within each module. The bmmParser grammars reference elParser grammars via `-lib` path.
