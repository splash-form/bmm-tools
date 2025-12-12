package bmmModel.metaType

import bmmModel.BmmDefinitions
import bmmModel.metaClass.BmmGenericClass

class BmmIndexedContainerType(
    containerClass: BmmGenericClass, itemType: BmmUnitaryType, indexType: BmmSimpleType
): BmmContainerType(containerClass, itemType)
{
    val indexType: BmmSimpleType = indexType


    /**
     * Return full type name, e.g. 'Map<String,Node>'.
     */
    override fun typeName(): String {
        return containerClass.name +
                BmmDefinitions.GENERIC_LEFT_DELIMITER +
                indexType.typeName() +
                BmmDefinitions.GENERIC_SEPARATOR +
                itemType.typeName() +
                BmmDefinitions.GENERIC_RIGHT_DELIMITER
    }
}