package org.splashform.elParser.cadlReader

import org.splashform.antlr.IANTLRParserErrors
import org.splashform.antlr.MultiSyntaxErrorCollector

class Cadl2ReaderErrorCollector : MultiSyntaxErrorCollector() {
    var cadlErrors: IANTLRParserErrors?
        // ------------------ Member Access ------------------
        get() = errorTable.get(Cadl2ReaderDefinitions.CADL_ARTEFACT_NAME)
        // ------------------ Modification ------------------
        set(cadlErrors) {
            errorTable.put(Cadl2ReaderDefinitions.CADL_ARTEFACT_NAME, cadlErrors)
        }

    var defaultBlockErrors: IANTLRParserErrors?
        get() = errorTable.get(Cadl2ReaderDefinitions.DEFAULT_BLOCK_NAME)
        set(defaultBlockErrors) {
            errorTable.put(Cadl2ReaderDefinitions.DEFAULT_BLOCK_NAME, defaultBlockErrors)
        }
}
