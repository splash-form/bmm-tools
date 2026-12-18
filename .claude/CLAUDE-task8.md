# Objective

See whether the UML generation of the BMM publisher (`bmmPublish`) can be used to make **UML
visualisations at the package level**, rendered by a PlantUML server (Kroki, the PlantUML server,
or similar) that the tools connect to, with config parameters for it. This task records the review
of the existing code, and the options; no code yet.

## The existing code (review)

`bmmPublish/src/main/kotlin/publisher/plantuml/` (about 600 lines):

* `UmlDiagPackageWriter.publishPackageDiagram(pkg, visitor, dir, ext)`: one diagram per non-empty
  package (`AntoraPublisher.publishDiagrams`, over `model.doRecursivePackages`), written to
  `<package path>/<name>-package-uml.adoc`, included by the package's nav page
  (`AdocPackageNavTemplate`). Its content:
  * each class of the package, in full, by `UmlDiagClassWriterPlantuml` (a `BmmClassWriter`, driven
    by `BmmClassIterator`): name, abstract, class or enum, feature groups as `.. group ..`
    separators, properties whose type is built-in, a generic parameter or a representation class
    of another package inside the box; other properties as associations (`*-->`, with
    multiplicity; containers `0..*`); functions with one parameter shown (`f(a, ...)`); enum values;
    inheritance (`-up-|>`, not to `Any`); no invariants (FIXME);
  * the ancestors from other packages as empty "cited" boxes (`<package>.\n<class>`, pale), with the
    inheritance paths between them (`BmmInheritanceGraph.pathBetween`), written first to help the
    layout;
  * an empty `package a.b.c {}` box per leaf package below (PlantUML makes the nesting).
* `PlantumlClassTemplate`, `PlantumlPackagesTemplate`, `UmlDiagTemplate`: string templates. The
  last wraps the whole as an AsciiDoc block, `[plantuml,opts=interactive,link=self] .... ....`,
  with two `skinparam`s: the PlantUML text is never a document of its own (no `@startuml`).
* Each class box links to its Antora page (`[[...]]`, `AntoraDefinitions.htmlLinkForClass`, from
  `BmmPublisherSettings.relDocRoot`).

The diagrams are rendered when the Antora site is built, by the Asciidoctor extension of its
playbook (not in the doc repos), so the tools never render them nor talk to a server.

Points to fix before the generator is reused:

1. **Global state**: `UmlDiagPackageContext` is a singleton `object` (`extraClasses`), reset per
   diagram. Fine for the one-shot CLI, not in the workbench (Model windows of several repositories,
   background jobs): it must become the state of one generation.
2. **Output and document are mixed**: the AsciiDoc wrapper and the `skinparam`s are in one
   template; the generator should return a PlantUML document (`@startuml ... @enduml`), which the
   Antora publisher wraps.
3. **Links are Antora's**: the link of a class should be a function given to the generator (Antora
   page, a published site's URL, or none).
4. **Association targets from other packages are not cited**: only inheritance ancestors are added
   to `extraClasses` (despite its comment), so a target class of another package is created
   implicitly by PlantUML, as a plain class: no package label, not shown abstract, not pale.
5. Invariants are not shown (FIXME), nor pre- and post-conditions; routines show one parameter.
6. A diagram has only the leaf packages below as boxes, not the next level only; deep trees make
   crowded diagrams.

## Options

### A. What a "package-level" diagram is

* **A1. Package class diagram** (exists): the classes of one package, the cited classes, the
  packages below. Reuse after the fixes above.
* **A2. Package dependency diagram** (new): the packages of a model (or of the subtree of one
  package) as boxes, nested, with a dependency arrow from package P to Q where a class of P
  inherits from, or has a feature typed by, a class of Q (counts as labels, optionally only
  inheritance or only associations); built-in and representation types left out, as in A1.
  A new generator, about 150 lines, on `BmmModel`/`BmmPackage`; no visitor needed.
* **A3. Both**, chosen per diagram (recommended: A1 for a package, A2 for a model or a package
  with packages below).

Options of a diagram, for both: the depth of the packages below; with or without features
(class boxes only); with or without cited classes; layout direction.

### B. Rendering

All the renderers take the PlantUML text and return SVG (or PNG), behind one interface, e.g.
`UmlRenderer.render(text, format): ByteArray`, in `bmmPublish` (a package `publisher.uml`) or a
small new module (`bmmDiagram`), so that the UI modules don't depend on HTTP details.

* **B1. Kroki** (`https://kroki.io`, or self-hosted: Docker `yuzutech/kroki`): `POST
  <url>/plantuml/svg` with the text as body (no encoding), or `GET <url>/plantuml/svg/<text
  deflated, base64url>`. One server for many diagram languages (also Mermaid, Graphviz, ...).
* **B2. PlantUML server** (`https://www.plantuml.com/plantuml`, or self-hosted: Docker
  `plantuml/plantuml-server`): `GET <url>/svg/<text deflated, in PlantUML's own base64 alphabet>`
  (a 20-line encoder; check whether the server version used accepts `POST` too).
* **B3. Local PlantUML** (the `net.sourceforge.plantuml` jar, under one of its licences: GPL, or
  the LGPL, EPL, Apache or MIT builds): no server, works offline; class diagrams need Graphviz
  (`dot`) installed, unless the diagram selects the built-in layout (`!pragma layout smetana`),
  whose layouts are poorer. Adds about 10 MB to the packaged app.
* B1 and B2 need only `java.net.http.HttpClient` (JDK), with a timeout, and errors shown, not
  thrown (server down, syntax error: Kroki returns 400 with the message).

**Privacy**: the public servers receive the text of the models. Default to no renderer configured
(or to a self-hosted URL), and say in the UI where diagrams are sent.

**Caching**: by the SHA-256 of the text (in memory, and optionally `~/.cache/splash/uml/`), so
that a model compiled again unchanged is not rendered again.

### C. Where the diagrams are shown or written

* **C1. Model windows (splash-wb)**: a package has no page now (only Open in file system in its
  context menu). Either a page for a package, selected in the tree, with a Diagram tab (A1, or A2
  for a model or a package with packages below), or a context menu item, Show UML diagram, opening
  it in a tab. Shown with Compose's `loadSvgPainter` (already used for icons; Skia SVG), zoomable
  and scrollable; links in the SVG are not clickable there. Rendered again (if the text changed)
  when the repository is compiled again. Extras: Copy PlantUML text, Save SVG..., Open in browser
  (an SVG file whose links go to the published site, if configured).
* **C2. Publishing (BmmPublisher, and the Model windows' publishing jobs)**: an option to render
  the diagrams at publishing time and write `<name>-package-uml.svg` with an `image::` include,
  instead of `[plantuml]` blocks, so that building the Antora site needs no diagram extension nor
  server; and/or a job writing `.puml` and `.svg` files of all the packages of a model into a
  directory.
* **C3. Both** (recommended: C1 first, C2 as a small follow-up, sharing the renderer).

### D. Configuration

New keys in the shared config file (`SplashConfig` of grammar-tools), read by splash-wb and the
command-line tools, e.g. a top-level member:

```json
"uml_rendering": {
  "renderer": "kroki",
  "server_url": "http://localhost:8000",
  "format": "svg",
  "timeout_seconds": 20
}
```

* `renderer`: `kroki`, `plantuml_server`, `local`, or `none` (default: no diagrams rendered; the
  text can still be shown and copied);
* `server_url`: base URL (defaults: `https://kroki.io`, `https://www.plantuml.com/plantuml`);
* `format`: `svg` (default) or `png`;
* `timeout_seconds`.

`BmmPublisher` options overriding them, as for the IKM roots: `--uml-renderer`, `--uml-server-url`;
and for C2, `--uml-prerender` (or a publishing profile setting). Read-only in splash-wb (edited by
File > Settings...), like `kg_org_root_uri`. A diagram's own options (A) can be kept per reference
model in `reference_model_settings`.

## Decisions (17 December 2026)

* **Q1, kinds of diagram**: both, A1 (package class diagram) and A2 (package dependency diagram).
  UML object diagrams may follow later, so the design should allow other kinds.
* **Q2, rendering**: the user self-hosts a server, but downloaders of Splash-WB can't be expected
  to; Kroki (`https://kroki.io`) as the default, unless Graphviz can be built in (see below).
* **Q3, UI**: to start with, a node in the tree of the models under each package, one per kind of
  diagram the package has (none if it has no diagram), with an icon per kind.
* **Q4, updating**: saving a BMML file compiles the repository again (as now), then recomputes
  the UML scripts affected, not all. The scripts are files of the BMM repository; the SVGs
  rendered from them probably too, so that the publisher only copies the SVGs into the site.

Further decisions (17 December 2026, after the comparison of `dot` and Smetana on the quantity
package):

* **Rendering**: local, with Smetana, by default; the servers (Kroki, PlantUML server) as options.
  To be revisited if Smetana's layouts prove poor on larger packages.
* **`uml/` is committed** to git with the BMM repository: small, and useful to those who clone it.
* **Object diagrams**: none yet; later, perhaps a "Create object diagram" option on some classes,
  for documentation. So `uml/` holds files other than the generated diagrams, and updating the
  generated diagrams never deletes or overwrites those (see "Files the updater owns").

## Building Graphviz in

PlantUML runs Graphviz's `dot` as an external program for the layout of class diagrams. Ways to
avoid an install by the user:

* **Bundling `dot`**: a minimal build (core plugins only, no cairo, pango or gd; PlantUML needs
  only the layout and its SVG output) for each platform: Linux x64 and arm64, macOS x64 and arm64
  (signed and notarised, as part of the app), Windows. Put in the app by Compose's per-OS resources
  (`appResourcesRootDir`: `linux/`, `macos/`, `windows/`), and its path given to PlantUML
  (`GRAPHVIZ_DOT`, or PlantUML's API). Feasible, but five native builds to make and keep up, and
  native signing on macOS: high effort, then ongoing.
* **Graphviz as WebAssembly** (as built for viz.js and `@hpcc-js/wasm`), run in the JVM by a
  pure-Java WebAssembly runtime (e.g. Chicory): one artefact for all platforms, but PlantUML calls
  an executable, so it would need a hook, or our own DOT generation. Experimental.
* **Smetana**: PlantUML's own Java port of the `dot` layout, in the PlantUML jar,
  selected by `!pragma layout smetana` in the diagram (or a PlantUML option). Nothing native, no
  install; the layouts are close to those of `dot`, with some differences and bugs on large or
  complex diagrams. PlantUML also offers the ELK layout (`!pragma layout elk`, with the Eclipse ELK
  jars). Cost: the PlantUML jar, about 20 MB, in the app; check which of its licensed builds (GPL,
  LGPL, EPL, Apache, MIT) has Smetana.

So "Graphviz built in" in practice means **local rendering with Smetana** (B3 without Graphviz).
To be judged on the openEHR packages, side by side with `dot` (installed here):

```
cd <scratch dir>
curl -sfLO https://repo1.maven.org/maven2/net/sourceforge/plantuml/plantuml/1.2024.8/plantuml-1.2024.8.jar
f=~/openEHR/openehr-doc/modules/ROOT/examples/bmm/representation/data_types/quantity/quantity-package-uml.adoc
awk '/^\.\.\.\.$/{n++; next} n==1' $f > body
(echo @startuml; cat body; echo @enduml) > dot.puml
(echo @startuml; echo '!pragma layout smetana'; cat body; echo @enduml) > smetana.puml
java -jar plantuml-1.2024.8.jar -tsvg dot.puml smetana.puml
```

Renderers, then: `local` (the default: Smetana, in the app; works offline, no data sent), `kroki`
(`https://kroki.io` by default), `plantuml_server`, and `none`. The comparison was run: Smetana's
layout was good enough on the quantity package.

## Design (following the decisions)

### Files in the BMM repository

The scripts and SVGs are generated files of the repository, in a tree of their own mirroring the
models and packages, not among the BMML sources (keeps the sources clean, and the compiler's
reading of them unchanged):

```
<repository>/uml/<package directory, as under bmm/>/<package>.class.puml   (A1)
                                                     <package>.class.svg
                                                     <package>.deps.puml    (A2, packages with packages below; a model's top package)
                                                     <package>.deps.svg
```

and other diagrams, e.g. object diagrams later (`<name>.object.puml`, made by a "Create object
diagram" option, or by hand). `uml/` is committed with the repository (decided): the SVGs are the
publisher's source, and diagram changes show in reviews. The `.puml` files hold no layout pragma
(the local renderer adds `!pragma layout smetana` when rendering), so that they render with any
PlantUML.

### Files the updater owns

The updater writes, rewrites and deletes only the files of the diagrams it generates: `.puml`
files whose first line is its marker, e.g. `' generated by the BMM tools: do not edit`, and the
`.svg` rendered from them; the kinds it generates are those of its generators (`class`, `deps`).
Any other file in `uml/` (object diagrams, notes, images) is never deleted or overwritten. Their
`.puml` are not regenerated, but their SVGs are rendered again when their text changes (as below),
and they show in the tree as the generated ones do. A generated `.puml` edited by hand (marker
removed) becomes the user's, and is left alone.

### Updating only what changed

After a compilation (on save, as now), generate the PlantUML text of every diagram of the
repository in memory (string building over the models: milliseconds), compare each with its
`.puml` file, and only for those that differ write the `.puml`, render it (the costly part, by
Smetana or a server) and write the `.svg`. Whether an SVG is up to date with its `.puml` is told
by a hash of the text recorded in the SVG (a comment, e.g. `<!-- puml-sha256: ... -->`), not by
file times, which git checkouts don't keep; so an SVG is rendered again when its `.puml` changes,
whoever changed it. This gives "dependent diagrams only" without a
dependency graph between classes and diagrams, and it is always exact (a class change also
shows in the diagrams that cite it, and in the dependency diagrams). A generated diagram whose package is
gone has its files deleted (only those the updater owns). Rendering runs in the background (a job of the Model window, with
progress in the status bar), cancelled and restarted if another save comes; a render failure
(server unreachable, syntax error) leaves the old SVG, marks the node, and logs the message.

The `BmmPublisher` CLI and the publishing jobs can run the same update for a whole repository
(`--uml-update`), e.g. for repositories not opened in the workbench.

### The tree of the models

Under each package node, after its classes, a node per diagram file present (`class diagram`,
`package dependencies`), with icons of their own (UML class diagram, package diagram), in
`bmmUi`'s icons. Selecting one shows the SVG in a page (zoom, scroll; Copy PlantUML, Open in
browser, Open in file system). A node with a failed or out-of-date render is marked (as the
failed reference models are in Home).

### Links in the SVGs

The class boxes link to the class pages. The links of the published site depend on where it is
published, not known when the repository's SVGs are made: write them with a neutral scheme, e.g.
`bmm:<model id>/<CLASS>` (and `bmm:<model id>/<package path>` for packages), which the publisher
rewrites to its Antora URLs (`AntoraDefinitions.htmlLinkForClass`) as it copies the SVGs; in the
workbench they are not clickable (Compose's SVG painter), or later, mapped to selecting the class.

### Publishing

The Antora publisher copies the SVGs (links rewritten) into the doc repository (e.g.
`modules/ROOT/images/bmm/<component>/<package path>/`) and includes them with `image::`
(SVG `opts=inline` or `interactive`, so links work), instead of the `[plantuml]` blocks: building
the site no longer needs a diagram extension nor a server. A missing or out-of-date SVG
(its `.puml` differs from the text generated now) is rendered first, or, if no renderer, the
publisher falls back to the `[plantuml]` block of the text, with a warning. The `.puml` files
are copied too (beside the SVGs), for those who want to edit or re-render them.

### Configuration

As in D: `uml_rendering` with `renderer` (`local` default, `kroki`, `plantuml_server`, `none`),
`server_url`, `format` (`svg`), `timeout_seconds`; and the per-repository option of whether to
generate diagrams at all (`reference_model_settings`, default on when a renderer is set).

## Plan

1. Generator refactoring (fixes 1 to 4): PlantUML documents for A1, link function as a parameter
   (neutral `bmm:` links), no global state.
2. A2 generator (package dependencies), for packages with packages below and for models.
3. Renderer interface: local (the PlantUML jar, with Smetana; the default), Kroki and PlantUML
   server (HTTP); config keys in `SplashConfig`; `BmmPublisher` switches. Choose the PlantUML
   build (licence) that has Smetana.
4. The `uml/` tree: generate, compare, write and render what changed, owning only its own files
   (`UmlRepositoryUpdater`, in bmm-tools, used by the workbench and the CLI).
5. splash-wb: update after compilation in the Model windows; diagram nodes in the tree with
   icons; the SVG page.
6. Antora publisher: copy SVGs and scripts, rewrite links, `image::` includes; fallback.

## Open points

* Object diagrams: a "Create object diagram" option on some classes, for documentation; not yet
  designed. The `uml/` layout and the updater's ownership rule leave room for them.

## Progress

* **Step 1 done** (branch `feat/uml-views`): `PlantUmlPackageDiagram` (`publisher.plantuml`) makes
  the class diagram of a package as PlantUML (`text`, `document` with `@startuml`/`@enduml`), the
  link of a class a parameter (none by default), its state that of one diagram
  (`UmlDiagPackageContext` removed); `UmlDiagPackageWriter` only wraps it for Antora. Fixed on the
  way: association targets from other packages cited (fix 4); built-in ancestors from other
  packages cited (the inheritance was drawn to an undeclared class, e.g. `Time_Definitions`);
  cited classes aliased by their names, not their signatures (`as VERSION`, not
  `as VERSION<T:LOCATABLE>`, which the relations don't refer to); no class declared twice (cited,
  and on an inheritance path between cited classes). The Antora output of openehr-bmm is otherwise
  unchanged (33 of 71 diagrams differ, by those fixes only). `PlantUmlPackageDiagramTest`: every
  class a relation refers to is declared in the diagram, once.
* **Step 2 done**: `PlantUmlDependencyDiagram` makes the package dependency diagram of a model, or
  of a package with packages below it (`hasDiagram`): its packages nested, an arrow per pair of
  packages with dependencies, labelled `n is_a, m use` (inheritance, but from `Any`; features typed
  by the other package's classes, anywhere in the type), from a package's own classes; built-in
  classes left out, and representation classes outside the scope; packages outside the scope
  depended on shown pale, by path; packages deeper than `maxDepth` (default 2, `DEFAULT_MAX_DEPTH`;
  null for all) are folded into their ancestors. No links
  on packages yet (the class pages are the targets in the published site; packages have none).
  Found and fixed: `BmmPackageContainer.hasPackagePath`/`packageAtPath` failed for paths below the
  top level (the model keyed its packages in upper case, packages theirs as named, the lookup
  upper-cased). All case folding of BMM names removed (an old openEHR habit): packages and generic
  parameters keyed by their names, class names (`Any`, base types of enumerations, conformance)
  compared as written.
* **Step 3 done**: renderers in `publisher.uml` (bmmPublish): `UmlRenderer` (`render(text,
  format)`, a `UmlRenderResult`, `Rendered` or `Failed`, never thrown; `description` says where
  texts go), made from the settings by `UmlRenderer.of(UmlRendering)` (null for `none`):
  `LocalUmlRenderer` (the default), PlantUML in-process, adding `!pragma layout smetana` after
  `@startuml` unless the text chooses a layout, errors reported by line of the text given;
  `KrokiRenderer` (`POST <url>/plantuml/<format>`, the message of a 400 reported);
  `PlantUmlServerRenderer` (`GET <url>/<format>/<encoded>`, `PlantUmlTextEncoder`: raw deflate,
  PlantUML's base 64; the error from `X-PlantUML-Diagram-Error`), timeouts and unreachable servers
  reported. PlantUML build chosen: `net.sourceforge.plantuml:plantuml-mit:1.2026.10` (MIT, so no
  constraint from it; it has Smetana, `gen/lib/*`; about 18 MB). Config: `uml_rendering`
  (`SplashConfig.UML_RENDERING`, `SplashConfig.UmlRendering`: `renderer`, `server_url`, `format`,
  `timeout_seconds`), read by `UmlRendering.fromConfig` (invalid values: the default, with a
  warning); `BmmPublisher --uml-renderer --uml-server-url` override it
  (`BmmPublisherSettings.umlRendering`, not used yet: step 6). Tested (`UmlRendererTest`): all
  the diagrams of the openEHR test library (class and dependency) render locally, in about 2 s;
  the HTTP renderers against a stand-in server on localhost (no public server called). The
  splash-wb README's table of config keys gets `uml_rendering` with step 5.
* **Step 4 done**: `UmlRepositoryUpdater` (`publisher.uml`). The layout differs from the design
  above in one way: `uml/` mirrors the package *directories* of `bmm/` (e.g.
  `uml/infostructure/org.openehr/versioning/versioning.class.puml`), not `<model id>/<package
  path>`, because a model re-parses the components it imports into packages of its own (the same
  `infostructure.versioning` is in several models), and components such as `infostructure` are
  models of none: a diagram per package directory, from the first model (by id) having it. No
  separate model diagram: that of a model's top package (`domain-healthcare.deps.puml`) is it,
  the imported packages cited, pale (which settles the note of step 2 on representation
  packages). Class links `bmm:<package path>/<CLASS>` (`classLink`), the same in every model;
  PlantUML writes them as `href`s. Texts compared and hashed with `\r\n` as `\n`. Images always
  SVG (the hash comment; `format` is for other uses). An owned `.puml` whose package is gone is
  deleted with its SVG, and the directories left empty. `BmmPublisher --uml-update`. Checked on
  a copy of openehr-bmm: 89 diagrams written and rendered locally, no failures, a second run
  doing nothing; 2.6 MB, 178 files; the largest (`bmm_model.feature`, `test_pkg`) lay out
  well with Smetana (the open point below, answered). `UmlRepositoryUpdaterTest` (6 tests).
* **Step 5 done** (splash-wb, branch `feat/uml-views`; grammar-tools: `SplashConfig.UML_DIAGRAMS`,
  `uml_diagrams` in `reference_model_settings`, default true): the Model windows generate the
  texts after each compilation (under the compiler lock, since the next compilation clears the
  models), and update `uml/` in the background (cancelled by the next compilation), the progress
  as a suffix of the status (so that "Saved ..." or "Moved ..." are not lost), the summary and
  failures in the console. Tree nodes after the classes of a package, for the `.puml` files
  present (generated or not), with icons (class diagram, package diagram, other) and badges
  (error: not rendered; warning: out of date). The page: the SVG (Compose `loadSvgPainter`),
  zoom (−, %, +, Fit), Copy PlantUML, Open in browser (`Platform.open`, where the links show),
  Edit text, Open in file system; tabs kept across compilations. Tested end to end
  (`WorkbenchStateTest.umlDiagramsAreKeptUpToDate`: a copy of openehr-bmm, a class made concrete,
  only the diagrams citing it rendered again). Not done: the links of the SVGs are not clickable
  in the page (they show in a browser); the publisher's rewriting of them is step 6.
  Found on trying it: Compose's SVG painter draws no text (Skia's SVG module, built by Skiko
  with no font manager: `SVGDOM(Data)` only), so the diagrams showed boxes and lines without
  labels; the page uses `workbenchUi.svgPainterWithTexts`, which draws the `<text>` elements of
  the SVG over it with the platform's fonts, each stretched to its `textLength`.
  Caution found: the workbench tests opening `~/openEHR/openehr-bmm` itself turn `uml_diagrams`
  off, or they write its `uml/`.
* **Step 6 done**: `UmlDiagPackageWriter` (rewritten) writes `<package>-package-uml.adoc` (as
  before, so the pages including it are unchanged) and, new, `<package>-package-deps-uml.adoc`,
  each an `image::ROOT:bmm/<package path>/<package>-package[-deps]-uml.svg[<title>,opts=interactive]`
  (an Antora resource id, usable from any module), the SVG and its `.puml` copied into
  `modules/ROOT/images/bmm/` (wiped on each publication, as `ROOT/examples/bmm`). The SVG: the
  repository's if its recorded hash is that of the text (the generated one, or the `.puml` if the
  user's: published as it is); else rendered in memory by the renderer (`uml_rendering`, the
  repository not written; `--uml-update` runs first if given); else (`none`, or a failure) a
  `[plantuml]` block, with a warning. Links: `bmm:<package path>/<CLASS>` rewritten to
  `AntoraDefinitions.htmlLinkForClass(path, name, relDocRoot)` (now also for a one-level path),
  titles to the class names; PlantUML's `target="_top"` makes them open in the page.
  `AntoraPublisher.publishBmmModels(models, repository)`: from `BmmPublisher` and the workbench's
  publishing jobs (`runPublishJob(..., umlRendering)`). Checked on a copy of openehr-bmm: 89
  images, all from the repository, 0 rendered, 0 blocks. `UmlDiagPackageWriterTest` (4 tests).
  Not checked: building the Antora site itself (the `image::` ids and `opts=interactive` are
  standard Antora/Asciidoctor).

* **Layout: inheritance down the page** (after step 6, user request). Smetana places the classes in
  the order it reads the relations, so `PlantUmlPackageDiagram.text` now writes all the inheritance
  first, each link once, those of a class after those of its ancestors (by depth), then the class
  boxes (in full, then cited), then the associations and the packages below
  (`UmlDiagClassWriterPlantuml`: `classBoxDoc`, `inheritanceLinks`, `associationsDoc`). The `up`
  direction of the links was there already; `-[norank]->` on the associations made no difference
  with Smetana. On the copy of openehr-bmm, 53 of the 89 diagrams changed (`complex` of AOM2 much
  better, the others as good or better). Test: `inheritanceComesFirstParentsBeforeChildren`.
