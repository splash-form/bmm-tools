package org.splashform.bmmModel.statement

import org.splashform.bmmModel.feature.BmmLocal

/**
 * Class representing a through to external code.
 */
class BmmExternalRoutine: BmmRoutineSpecification() {

    /**
     * External call general meta-data, including target routine name, type mapping etc.
     */
    val metaData : Map<String, String> = mutableMapOf()

    /**
     * Optional argument-mapping meta-data.
     */
    val argumentMapping : Map<String, String> = mutableMapOf()

}