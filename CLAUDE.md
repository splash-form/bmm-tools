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
./gradlew publishToMavenLocal    # Publish all library modules to ~/.m2 for local testing
./gradlew publishAllPublicationsToStagingDeployRepository  # Stage for Maven Central upload
```

The application entry point is `bmmPublish/src/main/kotlin/App.kt`:
```
BmmPublisher <BMM absolute source root> <absolute publish root> <extension>
```

`bmmWorkbench` is a desktop GUI (Compose Multiplatform) for browsing a BMM repository:
```
./gradlew :bmmWorkbench:run --args="<BMM repository root>"   # no argument: reload the last repository
```
The UI components not specific to BMM (lazy `TreeView`/`TreeSource`, `TabbedPane`, `MiniTabs`,
`HorizontalSplitPane`, `TableView`, `CodeEditor` (with `CodePalette`, the colours of the kinds of token of the languages shown, e.g. BMML, cADL), `ConsolePane` (and `ConsoleFrame`, a console that can be pinned under the panes or lie over them), Markdown, icons, the routing of
`Logger` to consoles, and `PlacedWindow` for windows placed and sized as saved) are in the
`workbenchUi` module (package `org.splashform.workbenchUi`), also used by amm-tools' archetype
workbench (`awbGui`, by coordinate `org.splashform:workbenchUi`). A `TreeView` with `columns` is a
tree-table. The BMM views shared with `awbGui` (`BmmIcons` and the SVGs of BMM elements, and
`ClosureTreeSource`, the closure of a class under its properties, and `RmIcons`, the icons of the
classes of reference models, as published in their BMM repositories: SVGs named by class, in
`<repository>/resources/icons/light`, and `dark` for `_dark` variants; there are no RM-specific
icons in the tools; `bin/make_openehr_icons.py` redraws some of those of openEHR, and
`bin/icon_sheet.py` renders a sheet of icons to check them) are in the `bmmUi` module
(package `org.splashform.bmmUi`, coordinate `org.splashform:bmmUi`); `org.splashform.bmmWorkbench`
holds the rest of the BMM-specific parts. The left panel of the workbench has the tabs Models (the
tree of the models), Terminology and Units (the knowledge resources, from `terminologyUi`), and its
tool bar a Language selector (the language of the terminologies' texts, `language` in
`bmmwb.cfg.json`). A value constraint of a feature type (`«openehr.setting»`) that refers to a
value set (or code set) of the terminologies is a link selecting it in the Terminology tree
(`ClassActions.valueConstraintAction`).
Compose needs Google's Maven repository (AndroidX dependencies), declared in `settings.gradle.kts`.

## Build System

- Gradle 8.12 with Kotlin DSL and Gradle Wrapper
- Java 17 toolchain, pinned explicitly in `convention.build-convention` (`buildSrc/src/main/kotlin/BuildConvention.kt`) via `jvmToolchain(17)` — every module applies this plugin, so this is the one place it needs to be set. It must stay explicit: without it, modules compile under whatever JDK happens to be the Gradle daemon's ambient default, which silently varies by invocation (IDE run config, shell, machine) and breaks cross-repo dependency resolution against `grammar-tools` once one side publishes/compiles under a different ambient JDK than the other.
- Kotlin 2.1.20
- ANTLR 4.13.1 with `antlr-kotlin` 1.0.8 for Kotlin target code generation
- JUnit 5 for testing
- Convention plugin `convention.build-convention` applied to all modules
- Dependency versions defined in `gradle.properties` and `gradle/libs.versions.toml`

## Module Dependency Graph

```
bmmPublish  (application entry point)
├── bmmOntology     (IRI scheme of the IKM ontologies of BMM models)
│   └── bmmModel
├── bmmParser
│   ├── elParser        (base ANTLR parser framework, error handling — native module, see below)
│   ├── terminology     (to check the value-set constraints of types)
│   └── bmmModel
│       └── grammarUtils  (Interval, MultiplicityInterval, utilities — external, see below)
├── elParser
├── bmmModel
└── grammarUtils

terminology  (SPLASH terminologies and units; no dependencies; used by bmmParser and amm-tools)

bmmEvaluator  (evaluation of the routines of BMM models; used by amm-tools)
└── bmmModel

terminologyUi  (views of the terminology and units repositories; used by bmmWorkbench and amm-tools)
├── workbenchUi
└── terminology
```

`grammar-core`, `grammarUtils` (formerly this repo's own `bmmUtils`), and `testFixtures`
(formerly this repo's own `testFixtures`, used by `bmmParser`'s tests) are **not** modules of this
repo — they live in the sibling [`grammar-tools`](../grammar-tools) repo, shared with `amm-tools`,
and are pulled in via a Gradle composite build (`includeBuild("../grammar-tools")` in
`settings.gradle.kts`). `elParser` itself, however, **is** a native module of this repo (moved here
from `grammar-tools` to simplify the BMM/EL metamodel interdependencies) — it still depends on
`grammar-core`/`grammarUtils`/`testFixtures` by coordinate the same way the other native modules
do. See "ANTLR Grammar Sharing" below.

## Architecture

### bmmOntology — IKM IRI scheme
Package: `org.splashform.bmmOntology` (coordinate `org.splashform:bmmOntology`)

The IRIs of the IKM (Informatics Knowledge Models) ontologies: `IkmIriScheme` (the URI root, the
namespaces of the IKM terms and of the openEHR catalogue `ikmopenehr`, and the IRIs of individuals,
ontologies and modules, with percent-encoded path segments), and `RmOntologyIris` (the IRIs of the
ontology of a BMM model: ontology, reference model, RM types, RM attributes under their declaring
class). Used by the IKM publisher (`bmmPublish`, package `org.splashform.app.publisher.ikm`), and
by amm-tools for the IKM ontologies of archetype libraries, so that both mint the RM IRIs alike.

### terminologyUi — views of the knowledge resources
Package: `org.splashform.terminologyUi` (coordinate `org.splashform:terminologyUi`)

The views of the terminology and units repositories (`terminology` module, from `TerminologyEnv`),
shared by the BMM workbench and amm-tools' archetype workbench (Task20 of amm-tools): a
`KnowledgeState` per window (the repositories, read again by `reload`, from the trees' context
menu; the trees' states; the row to show in each resource, `focus`); `KnowledgePane`, the tree of a
`KnowledgeKind` (Terminology: Code systems, then every issuer, empty ones too, with its number of
resources, `openehr (21)`, and its Code sets, Terminology and Value sets, those it has; Units:
Property-units) under the workbench's tabs, with a search
(`KnowledgeSearch`: code systems, aliases, codes, concepts, value sets, properties, units); and the
views of the `KnowledgeResource`s in the workbench's tabs (`knowledgeTab`, `KnowledgeView`: tables
of the code systems and aliases, codes, concepts with their rubrics in one language (the
workbench's, else `en`) and value sets, value set members; the properties as a flat tree-table,
each expandable to its units), the row found by a search highlighted (`TableView.highlighted`).
Icons in `icons/knowledge` (the `T` of the terminologies, the `U` of the units, ...).

### bmmEvaluator — evaluation of BMM routines
Package: `org.splashform.stringEvaluator` (coordinate `org.splashform:bmmEvaluator`)

`BmmStringEvaluator`: the string form of a value of a class (as JSON: an object of the values of
its properties), by the class's `as_string` function in the BMM, defined by an expression or by
the assignment of `Result` (`BmmRoutineDefinition`, built by `BmmExpressionBuilderVisitor` from a
`do` block: so far its assignments only), e.g. openEHR's `CODE_PHRASE.as_string` = `local::at1`.
It evaluates property and constant references (a constant not resolved by the compiler, e.g.
`Basic_definitions.Terminology_separator`, through the class named by its scoper), function calls
without arguments, literals and `+` of strings; anything else gives null. Used by amm-tools for
the values of non-atomic builtin types in the SPLASH web templates.

### terminology — SPLASH terminologies and units
Package: `org.splashform.terminology` (coordinate `org.splashform:terminology`)

Reads the SPLASH terminology repository (`~/Splash/splashlang/terminology`: `code_systems.csv`,
`code_system_aliases.csv`, and per issuer `code_sets/`, `terminology/descriptions-<lang>.csv`,
`value_sets/`) and units repository (`~/Splash/splashlang/units`: `property_units/properties.csv`
and `units.csv`), all CSV (`CsvTable`, RFC 4180 quoting).
- Model: `CodeSystem` (a row of the registry; `codeUri(code)`), `CodeSet`, `Terminology` (concepts
  and their rubrics per language, e.g. openEHR's), `ValueSet`, `MeasurableProperty`, `MeasurementUnit`.
- Namespaces: SPLASH refers to a terminology namespace as `<issuer>.<code_namespace>` (e.g. in BMM,
  `prop language : CODE_PHRASE «iso.iso_639-1»`): a code system of the registry (whose URI is its
  `terminology_uri`), a code set of the issuer, or a value set of its terminology
  (`TerminologyRef.qualifiedId`, `kind`).
- Access: `TerminologyRepository` and `UnitsRepository` (an issuer's content read on first use;
  unreadable files in `problems`), and `TerminologyAccess`, the interface for the tools: it finds
  namespaces (`namespace("openehr.setting")`, ignoring case, `namespaceUri`), and resolves the
  terminology ids of artefacts (`resolve`: a qualified id as `namespace`; else `SNOMED-CT(2003)`,
  `openEHR`, `ISO_639-1`, ignoring case and the version in brackets, then by the aliases, then by the
  code set ids), and gives `rubric`, `codeUri`, `hasCode` (also of a value set), `valueSet`, and the
  properties and units (`isUnitOf`).
- `TerminologyEnv.access`: the shared instance, from the members `terminology` and `units` of
  `~/.config/splash/bmmwb.cfg.json` (each defaulting to the directory above), or `configure(...)`;
  `availableAccess`, null if there is no terminology repository.
- `BmmModelValidator.validateValueConstraints` warns of each value-set constraint of a feature type
  that is not a namespace of the repository (skipped if there is none); `BmmValueConstraintTest`
  prints those of the sibling openehr-bmm and splashlang-bmm checkouts.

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
Packages: `bmmParser`, `bmmCompiler`, `bmmRepository`

Parses BMML source files and constructs `BmmModel` instances:
- `bmmParser/BmmlReader` — ANTLR lexer/parser setup using `BmmlLexer.g4` and `BmmlParser.g4`
- `bmmCompiler/BmmCompiler` — compiles a repository (`BmmRepository`), one `BmmModelBuilder` per model
- `bmmCompiler/BmmModelBuilder` — builds a model from the parse trees of its files, kept in its
  `BmmModelBuildContext` (`BmmClassBuildContext`, `BmmEnumerationBuildContext`):
  - `BmmClassInstantiator` creates the (empty) classes;
  - pass 1, `BmmClassBuilderVisitor`, builds their structure (features, types, and the holders of
    the assertions), then the model is finalised;
  - pass 2, `BmmExpressionBuilderVisitor`, builds the expressions and statements, with all the
    classes, features and types available (Task 6: to resolve names and types as they are built);
  - both build types from type ids (`BmmTypeBuilderVisitor`, their common base);
  - `BmmModelValidator` then validates the model.

ANTLR grammars: `bmmParser/src/main/antlr/BmmlLexer.g4`, `BmmlParser.g4`
Generated sources go to: `build/generatedSrc/org/splashform/bmmParser/generated/`

### elParser — Expression Language Parser Framework
Packages: `antlr`, `common`, `cadlReader`, `elReader`

Base ANTLR parser infrastructure shared by `bmmParser`. A native module of this repo (moved here
from `grammar-tools`, where it previously lived alongside `grammar-core`, to simplify the BMM/EL
metamodel interdependencies — it's still consumed by `amm-tools` the same way, by coordinate via
`amm-tools`' own composite build):
- `common/SyntaxReader` — Abstract base for all syntax readers
- `antlr/` — ANTLR error handling (`ANTLRParserErrors`, `CommonErrorListener`, `MultiSyntaxErrorCollector`)
- `cadlReader/Cadl2Reader` — cADL constraint language parser
- `elReader/ElReader` — Expression Language parser
- ANTLR grammars in `elParser/src/main/antlr/`: EL, cADL, AdlPath (domain-specific)

Shared foundational grammars (`PrimitiveTypes`, `GeneralIds`, `OpenehrIds`, `Symbols`, `PrimitiveValues`) live in `grammar-core`, in the sibling `grammar-tools` repo — see ANTLR Grammar Sharing below. `elParser`'s own `common`/`antlr` support classes (`SyntaxReader`, `SyntaxUtils`, etc.) live in `grammarUtils`, also in `grammar-tools`; `elParser` consumes it by coordinate like any other native module here.

### bmmPublish — Documentation Publisher
Package: `org.splashform.app`

Converts BMM models to AsciiDoc:
- `App.kt` — CLI entry point
- `AdocProcessor` — Orchestrates reading a BMM library and publishing all models
- `BmmClassConverter` — Converts individual BMM classes to AsciiDoc
- `AsciidocFormatter` / `Formatter` — Output formatting
- `AdocRewriter` — AsciiDoc text rewriting

### grammarUtils — Shared Utilities (external, from grammar-tools)
Package: `utils`

Generic interval types: `Interval`, `ProperInterval`, `PointInterval`, `MultiplicityInterval`, plus
logging/collection helpers. Formerly this repo's own `bmmUtils` module; moved to `grammar-tools`
(path `grammarUtils` there, renamed since it's no longer BMM-specific) because `elParser` depends
on it and needed to build standalone. Consumed the same way as `elParser`/`grammar-core` — by
coordinate (`"org.splashform:grammarUtils:<version>"`), substituted with the real project via the
included build, entirely at source level.

### testFixtures — Shared Test Utilities (external, from grammar-tools)
Package: `org.splashform.antlr4`

`ReaderTestUtil` — runs a `SyntaxReader` against pass/fail groups of resource files under a test
module's classpath, used by `bmmParser`'s `BmmlReaderTest`. Formerly this repo's own `testFixtures`
module; moved to `grammar-tools` (same module name there) because `amm-tools`' `ammParser` needs
the same helper for its own reader tests. Consumed the same way as `grammarUtils` — by coordinate
(`"org.splashform:testFixtures:<version>"`), test-scoped only (`testImplementation`).

## ANTLR Code Generation

Both `bmmParser` and `elParser` (both native modules of this repo) use the `com.strumenta.antlr-kotlin` Gradle plugin. The default `generateGrammarSource` task is disabled; instead, a custom `generateKotlinGrammarSource` task generates Kotlin sources. This task runs automatically before Kotlin compilation.

Generated sources go to `build/generatedSrc/` under each module and are excluded from sources JARs and Dokka output.

## ANTLR Grammar Sharing

ANTLR grammar reuse is a **source-level** concern — the ANTLR tool needs `.g4` files at generation time, not compiled JARs. Standard Gradle module dependencies are therefore insufficient on their own, and (since `grammar-core` lives in a separate repo) neither is a normal binary Maven dependency.

**Design:** `grammar-core` exposes its `src/main/antlr/` directory via a custom Gradle configuration (`antlr-grammar-source`). Consumer modules resolve this configuration and sync the files to their own `build/antlr-lib/` before running ANTLR generation. The `-lib` flag on `generateKotlinGrammarSource` points at `build/antlr-lib/`, keeping everything within Gradle's dependency model.

- `bmmParser` syncs from both `grammar-core` (coordinate, from the included `grammar-tools` build) and `elParser` (`project(":elParser")`, now a sibling in this build) via the `syncLibGrammars` task (it needs the full transitive closure because `BmmlLexer` imports `ElLexer`, which itself imports `Cadl2Lexer`, etc.)
- `elParser` itself syncs from `grammar-core` the same way (via `syncCoreGrammars`, now by coordinate since the two no longer live in the same repo) and exposes its own grammars via `grammarElements` so downstream consumers (`bmmParser`, and `grammarTest`) can resolve them too

Using `Sync` (not `Copy`) ensures Gradle's up-to-date checking fires correctly when any upstream `.g4` file changes, triggering ANTLR re-generation in all consumers.

**Cross-repo wiring:** `grammar-core`, `grammarUtils` (formerly this repo's own `bmmUtils`), and
`testFixtures` (formerly this repo's own module of the same name) live in the sibling
`grammar-tools` repo (shared with `amm-tools`). This repo consumes them via a Gradle **composite
build**:

```kotlin
// settings.gradle.kts
includeBuild("../grammar-tools")
```

`bmmParser`'s dependency declarations then reference them by coordinate (dependency substitution
to the real `grammar-tools` projects, matching on group/name — the version string is required
syntactically but ignored for substitution purposes):
```kotlin
libGrammars("org.splashform:grammar-core:0.1.0")
implementation("org.splashform:grammarUtils:0.1.0")
testImplementation("org.splashform:testFixtures:0.1.0")
```

`elParser`, by contrast, is a **native** module of this repo (moved here from `grammar-tools` —
see its own section above), so it's referenced the ordinary same-build way, via `project(":elParser")`,
not by coordinate:
```kotlin
libGrammars(project(":elParser"))
implementation(project(":elParser"))
```
This distinction matters: a Maven-coordinate dependency only gets composite-build substitution to
a real project when that project lives in a build pulled in via `includeBuild` — for a sibling
subproject of the *same* build (like `elParser` now), the coordinate form would just try to
resolve an external artifact instead, so it must be `project()`.

This is all resolved entirely **at source level** for the `grammar-tools` pieces — `elParser`'s
own dependency on `grammar-core`/`grammarUtils`/`testFixtures` is by coordinate against the
included `grammar-tools` build, so no publish-to-mavenLocal step is needed; a change to
`grammarUtils` in the sibling `../grammar-tools` checkout is picked up immediately.

This mirrors how `amm-tools` consumes `grammar-tools`, and now also `bmm-tools` for `elParser` —
see `amm-tools`' own `CLAUDE.md`/`settings.gradle.kts`.

## Publishing

Four modules in this repo are publishable: `bmmModel`, `bmmParser`, `elParser`, and `bmmPublish`. `bmmPublish` is also an `application`, but is published so the IntelliJ BMML plugin can call its `org.splashform.app.BmmPublisher.main()` in-process for its Publish action. `grammarUtils` is published separately, from the `grammar-tools` repo (`grammar-core` is grammar sources only and `testFixtures` is test-only; neither is ever published, from either repo).

The `kotlin-publish` convention plugin in `buildSrc/src/main/kotlin/kotlin-publish.gradle.kts` applies to all four library/app modules and provides:
- **Dokka** (`dokkaGeneratePublicationJavadoc` task) — generates Javadoc-compatible HTML; the `*.generated` package is suppressed so ANTLR-generated classes are excluded
- **`javadocJar`** — packages Dokka output; required by Maven Central
- **`sourcesJar`** — hand-written sources only (filters out `build/generatedSrc/`)
- **`maven-publish`** — `mavenKotlin` publication with full POM metadata (GPL-3.0, GitHub SCM, developer)
- **`signing`** — in-memory PGP via `signingKey` / `signingPassword` gradle properties; Sign tasks are skipped via `enabled = false` when the key is absent

**Local publishing** (for cross-repo testing):
```bash
./gradlew publishToMavenLocal
```
Artifacts land in `~/.m2/repository/org/splashform/`. Add `mavenLocal()` before `mavenCentral()` in the consuming project's repositories.

**Central Portal publishing:**
```bash
./gradlew publishAllPublicationsToStagingDeployRepository
# then zip build/staging-deploy/ and upload at https://central.sonatype.com/publishing
```
Requires `signingKey` and `signingPassword` set in `~/.gradle/gradle.properties`.

## Configuration Cache and Plugin Compatibility

`gradle.properties` enables both the build cache (`org.gradle.caching=true`) and the configuration cache (`org.gradle.configuration-cache=true`). Several plugins required specific treatment to be compatible:

### Dokka (version 2.0.0)

Dokka 2.0 defaults to **V1 mode**, which has the same config-cache incompatibility as 1.9.x (`DokkaTask` holds `Configuration` objects that can't be serialized). **V2 mode** must be opted into explicitly:

```properties
# gradle.properties
org.jetbrains.dokka.experimental.gradle.pluginMode=V2Enabled
org.jetbrains.dokka.experimental.gradle.pluginMode.noWarn=true
```

In V2 mode, the HTML and Javadoc formats are **separate plugins**. `id("org.jetbrains.dokka")` only provides HTML; Javadoc requires `id("org.jetbrains.dokka-javadoc")` (which applies `DokkaBasePlugin` transitively — no need to apply both).

The V2 Javadoc generation task is named **`dokkaGeneratePublicationJavadoc`** (not `dokkaJavadoc`).

Precompiled script plugins (`.gradle.kts` in `buildSrc`) do **not** receive the auto-generated `dokka { }` DSL accessor. Use `extensions.configure<DokkaExtension> { }` instead, importing `org.jetbrains.dokka.gradle.DokkaExtension`.

The per-package suppression API is unchanged in V2: `dokkaSourceSets.configureEach { perPackageOption { matchingRegex.set("..."); suppress.set(true) } }`.

### Signing plugin

The `Sign` task is config-cache compatible in Gradle 8.x, but only if task state contains no script closures. **Do not use `onlyIf { }` to conditionally skip signing** — the closure is captured as a "Gradle script object reference" and can't be serialized. Use `enabled = Boolean` instead:

```kotlin
// ✗ breaks config cache
tasks.withType<Sign>().configureEach {
    onlyIf("signingKey gradle property is set") { signingKey.isPresent }
}

// ✓ config-cache compatible
tasks.withType<Sign>().configureEach {
    enabled = signingKey.isPresent   // plain Boolean evaluated at configuration time
}
```
