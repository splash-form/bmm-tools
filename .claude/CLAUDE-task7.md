# Objective

Extend the current BMM Antora publisher to generate pages for terminology and knowledge resources.

## Detailed requirement

Currently, a BMM repo such as ~/openEHR/openehr-bmm is published to an Asciidoc/Antora source area like ~/openEHR/openehr-doc. We want to add terminology & knowledge resources to the source structure.

The source of terminology will be provided by new CLI switches 

* --terminology <location of terminology repo> 
* --knowledge <location of knowledge repo> 

The terminology repo has to have the SPLASH structure, i.e. for terminology, issuer then code_sets|terminlogy|value_sets then specific code_sets etc. To do this development, use the actual SPLASH repo, ~/Splash/splashlang/terminology/ , and also the units repo ~/Splash/splashlang/units/ .

The output should be additional menu items on the main left-side navigation menu of the Antora site. I have provided a manual file to provide an idea - 
/home/thomas/openEHR/openehr-doc/modules/terminology/nav-gen.adoc , and /home/thomas/openEHR/openehr-doc/modules/knowledge/nav-gen.adoc . 

The content pages should be:

* one page containing a table for each code-set;
* one page containing a table for each terminology, using EN as default language, and a drop-down or other selector for language at the top (ideally visible at all times, regardless of scrolling)
* one page containing a table for each terminology value set, structured the same as the terminology page, but containing only the contents of the value set. 
* one page containing an appropriate structure for each knowledge resource, e.g. units

The specific contents, i.e. actual code-set pages, terminology pages etc. would appear in two new hierarchies under ROOT/examples/terminology and ROOT/examples/knowledge.

## Development approach

Changes will be needed to bmmPublish/.../writer/AntoraPublisher, and probably some new classes under .../adoc/, e.g. CodeSetWriter or similar.

## Testing

When changes are ready to test, you can run ~/openEHR/openehr-uml-site/build.sh from that directory, and it will generate the site. I will then review the result visually.

## Decisions (2026-12-09)

* Q1: the repositories only from the switches `--terminology` and `--knowledge` (not the config).
* Q2: only the issuers with content (code sets or a terminology).
* Q3: the language selector is synchronised tabs (`[tabs%sync,sync-group-id=language]`), the
  choice remembered (`data-sync-storage-key` on `tabs.js`), kept visible when scrolling by CSS
  (`position: sticky`) in the site's `supplemental-ui/css/custom.css` (openehr-uml-site).
* Q4: also a page of the code systems (the registry and the aliases).
* Q5: links from the class pages: value-set constraints (`«iso.iso_639-1»`), string constants
  (`TV.Code_set_id_languages = "iso.iso_639-1"`), and in invariants and pre/post-conditions the
  classes named (`TV`, `DV_CODED_TEXT`) and the constants of classes whose values are terminology
  resources (`TV.Value_set_id_setting`).
* Q6: the two directories are also settings of the Antora publishing jobs of the SPLASH WorkBench
  (`terminology`, `knowledge`).

## Implementation

* `publisher/adoc/TerminologySiteWriter`: the pages, tables and navigation of the module
  `terminology` (`<issuer>-gen.adoc`, `<issuer>-code_sets-gen.adoc`,
  `<issuer>-code_sets-<id>-gen.adoc`, `<issuer>-terminology-gen.adoc`,
  `<issuer>-value_sets-<id>-gen.adoc`, `code_systems-gen.adoc`), tables in
  `ROOT/examples/terminology/<issuer>/`; `pageOf` resolves the names used in models.
* `publisher/adoc/KnowledgeSiteWriter`: `units-gen.adoc`, tables in `ROOT/examples/knowledge/units/`.
* `publisher/adoc/AdocLinks`: the links of the class pages. `AdocSite`: Asciidoc helpers.
* `AntoraPublisher.publishResourceSite`: replaces a module's `-gen` pages and its `ROOT/examples` directory.
* Test: `bmmPublish/src/test/kotlin/ResourceSiteWriterTest.kt`.
