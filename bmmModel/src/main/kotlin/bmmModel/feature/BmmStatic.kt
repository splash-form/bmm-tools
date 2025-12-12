package bmmModel.feature

import bmmModel.type.BmmPropertySignature

abstract class BmmStatic(name: String, documentation: String): BmmInstantiable(name, documentation) {

    override val signature: BmmPropertySignature = BmmPropertySignature(bmmType)

}