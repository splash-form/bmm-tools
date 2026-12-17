package org.splashform.publisher.writer

import org.splashform.publisher.uml.UmlRendererKind
import org.splashform.publisher.uml.UmlRendering

object BmmPublisherSettings {
    // location of BMM sources
    var source: String = "."

    // location of root of Antora site source (i.e. what is built into an actual site by
    // running Antora
    var output: String = "/tmp"

    // if true, generate nav.adoc files as well as default pages containing links to the
    // class level files
    var navGen: Boolean = false

    // generate BMML source files (i.e. round-tripped from original source) as well; these
    // will appear in a tab in the class level generated documentation
    var bmmlGen: Boolean = false

    // root directory of the SPLASH terminology repository, whose code sets, terminologies and
    // value sets are published as the module 'terminology' of the site; empty for none
    var terminology: String = ""

    // root directory of the knowledge repository, whose resources (the units) are published as
    // the module 'knowledge' of the site; empty for none
    var knowledge: String = ""

    // set logging level
    var logging: String = "warn"

    // root URI of the organisation of the IKM ontologies (see IkmIriScheme): from the command line
    // (--org-root-uri), else the config file (kg_org_root_uri); empty for the default
    var orgRootUri: String = ""

    // root IRI of the tool and base ontologies of the IKM ontologies, IKM and TIRS (see
    // IkmIriScheme): from the command line (--tirs-ikm-root-iri), else the config file
    // (tirs_ikm_root_iri); empty for the default
    var tirsIkmRootIri: String = ""

    // renderer of the UML diagrams and URL of its server: from the command line (--uml-renderer,
    // --uml-server-url); null and empty for the config file's (uml_rendering)
    var umlRenderer: UmlRendererKind? = null
    var umlServerUrl: String = ""

    // update the UML diagrams of the repository (its directory uml), --uml-update
    var umlUpdate: Boolean = false

    // the rendering of the UML diagrams: the config file's uml_rendering, with the renderer and
    // server URL of the command line, if given
    var umlRendering: UmlRendering = UmlRendering()

    // config file of the BMM tools, read first (see BmmEnv.readConfig); empty for the default
    var cfg: String = ""

    // HTML site relative doc root. Defaults to root, could be /docs or similar; will be
    // modified to something under root, below.
    var relDocRoot: String = "/"
}