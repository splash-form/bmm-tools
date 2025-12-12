package bmmModel.metaClass

import bmmModel.metaType.BmmUnitaryType

/*
* #%L
* OpenEHR - Java Model Stack
* %%
* Copyright (C) 2020 openEHR Foundation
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
* Author: Thomas Beale
*/

/**
 * Property whose type is unitary.
 *
 */
class BmmUnitaryProperty : BmmProperty<BmmUnitaryType?> {
    constructor(
        name: String?,
        type: BmmUnitaryType?,
        aDocumentation: String?,
        isMandatoryFlag: Boolean,
        isComputedFlag: Boolean
    ) : super(name, type, aDocumentation, isMandatoryFlag, isComputedFlag)

    constructor(other: BmmUnitaryProperty) : super(other)

    constructor() : super()
}
