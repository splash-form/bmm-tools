package bmmModel.metaClass

/*
* #%L
* OpenEHR - Java Model Stack
* %%
* Copyright (C) 2016 - 2017 Cognitive Medical Systems
* %%
* Licensed under the Apache License, Version 2.0 (the "License");
* you may not use this file except in compliance with the License.
* You may obtain a copy of the License at
*
*      http://www.apache.org/licenses/LICENSE-2.0
*
* Unless required by applicable law or agreed to in writing, software
* distributed under the License is distributed on an "AS IS" BASIS,
* WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
* See the License for the specific language governing permissions and
* limitations under the License.
* #L%
* Author: Claude Nanjo
*/

import bmmModel.metaType.BmmContainerType
import com.nedap.archie.base.MultiplicityInterval

/**
 * Subtype of BmmProperty that represents a container type based on one of the inbuilt types
 * List<>, Set <>, Array <>.
 */
class BmmContainerProperty : BmmProperty<BmmContainerType> {
    /**
     * The cardinality of this container.
     */
    private var cardinality: MultiplicityInterval? = null

    constructor(
        aName: String?,
        aType: BmmContainerType?,
        aDocumentation: String?,
        isMandatoryFlag: Boolean,
        isComputedFlag: Boolean
    ) : super(aName, aType, aDocumentation, isMandatoryFlag, isComputedFlag) {
        cardinality = MultiplicityInterval.createOpen()
    }

    constructor(other: BmmContainerProperty) : super(other) {
        cardinality = other.cardinality
    }

    constructor() : super()

    /**
     * Returns the cardinality of this container.
     *
     * @return
     */
    fun getCardinality(): MultiplicityInterval? {
        return cardinality
    }

    /**
     * Sets the cardinality of this container.
     *
     * @param cardinality
     */
    fun setCardinality(cardinality: MultiplicityInterval?) {
        this.cardinality = cardinality
    }
}
