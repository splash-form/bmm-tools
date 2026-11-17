package bmmParser

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.splashform.bmmCompiler.BmmEnv
import org.splashform.bmmCompiler.BmmModelValidator
import org.splashform.bmmModel.metaModel.metaClass.BmmGenericClass
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.bmmModel.metaModel.type.BmmContainerType
import org.splashform.bmmModel.metaModel.type.BmmFunctionType
import org.splashform.bmmModel.metaModel.type.BmmGenericType
import org.splashform.bmmModel.metaModel.type.BmmIndexedContainerType
import org.splashform.bmmModel.metaModel.type.BmmProcedureType
import org.splashform.bmmModel.metaModel.type.BmmSimpleType
import org.splashform.bmmModel.metaModel.type.BmmTupleType
import org.splashform.bmmModel.metaModel.type.BmmType
import org.splashform.bmmModel.metaModel.type.BmmUnitaryType
import org.splashform.bmmRepository.BmmRepository
import org.splashform.util.BmmBuilderException
import org.splashform.grammarUtils.LogLevel
import org.splashform.grammarUtils.LoggerConfig
import org.splashform.grammarUtils.logger.CompileStatusReporter
import java.io.File

/**
 * Tests of [BmmModelValidator.typeConforms], using the openEHR class library in the test resources
 * as the class universe. Types are created from type name strings via [BmmModel.createBmmTypeFromName].
 */
class BmmTypeConformanceTest {

    companion object {
        private lateinit var bmmModel: BmmModel
        private lateinit var validator: BmmModelValidator

        @BeforeAll
        @JvmStatic
        fun readClassLibrary() {
            LoggerConfig.autoDetect(LogLevel.ERROR)

            val resourceUrl = BmmTypeConformanceTest::class.java.classLoader.getResource("bmml/pass/openEHR")
                ?: error("Resource not found")
            val repository = BmmRepository("openEHR", File(resourceUrl.toURI()).absolutePath)
            BmmEnv.addRepository(repository)
            repository.bmmCompiler.loadRepository()

            // use the model that contains the healthcare domain classes, and everything they depend on
            bmmModel = repository.bmmModels.values.firstOrNull { model ->
                listOf("COMPOSITION", "VERSIONED_COMPOSITION", "DV_INTERVAL", "String", "List", "Map")
                    .all { model.hasClassDefinition(it) }
            } ?: error("No model containing the required classes found in ${repository.bmmModels.keys}")

            if (!bmmModel.isBuilt)
                error("Model ${bmmModel.name} - building failed with fatal errors")

            validator = BmmModelValidator(bmmModel, CompileStatusReporter(bmmModel.modelId))
        }
    }

    // ------------ Helpers ------------

    /**
     * Create a type from [typeName], or null if it (or any of its generic parameters) has no class in the model.
     */
    private fun typeOrNull(typeName: String): BmmType? =
        try {
            bmmModel.createBmmTypeFromName(typeName)
        } catch (e: IllegalArgumentException) {
            null
        }

    private fun type(typeName: String): BmmType =
        typeOrNull(typeName) ?: error("type $typeName could not be created from class library")

    private fun unitaryType(typeName: String): BmmUnitaryType = type(typeName) as BmmUnitaryType

    /**
     * True if both type names convert to real types, and the first conforms to the second.
     */
    private fun conforms(childTypeName: String, parentTypeName: String): Boolean {
        val childType = typeOrNull(childTypeName)
        val parentType = typeOrNull(parentTypeName)
        return childType != null && parentType != null && validator.typeConforms(childType, parentType)
    }

    private fun assertConforms(childTypeName: String, parentTypeName: String) =
        assertTrue(conforms(childTypeName, parentTypeName), "$childTypeName should conform to $parentTypeName")

    private fun assertNotConforms(childTypeName: String, parentTypeName: String) =
        assertFalse(conforms(childTypeName, parentTypeName), "$childTypeName should not conform to $parentTypeName")

    private fun tuple(vararg typeNames: String): BmmTupleType = BmmTupleType(typeNames.map { type(it) })

    // ------------ Type creation from names ------------

    @Test
    fun simpleTypesFromKnownNames() {
        listOf("Any", "String", "Integer", "DV_QUANTITY", "COMPOSITION", "VERSIONED_COMPOSITION").forEach {
            assertTrue(typeOrNull(it) is BmmSimpleType, "$it should create a BmmSimpleType")
        }
    }

    @Test
    fun genericTypesFromKnownNames() {
        val listType = typeOrNull("List<String>")
        assertTrue(listType is BmmGenericType)
        assertEquals(1, (listType as BmmGenericType).genericParameters.size)

        val mapType = typeOrNull("Map<String, DV_TEXT>")
        assertTrue(mapType is BmmGenericType)
        assertEquals(2, (mapType as BmmGenericType).genericParameters.size)

        assertNotNull(typeOrNull("DV_INTERVAL<DV_QUANTITY>"))
        assertNotNull(typeOrNull("List<List<DV_TEXT>>"))
    }

    @Test
    fun unknownNamesCreateNoType() {
        assertNull(typeOrNull("NO_SUCH_CLASS"))
        assertNull(typeOrNull("NoSuchList<String>"))
        assertNull(typeOrNull("List<NO_SUCH_CLASS>"))
        assertNull(typeOrNull("Map<String, List<NO_SUCH_CLASS>>"))
    }

    @Test
    fun unknownNamesNeverConform() {
        assertNotConforms("NO_SUCH_CLASS", "Any")
        assertNotConforms("DV_TEXT", "NO_SUCH_CLASS")
        assertNotConforms("List<NO_SUCH_CLASS>", "Container<Any>")
        assertNotConforms("NO_SUCH_CLASS", "NO_SUCH_CLASS")
    }

    // ------------ Simple types ------------

    @Test
    fun typeConformsToItself() {
        assertConforms("DV_TEXT", "DV_TEXT")
        assertConforms("List<String>", "List<String>")
        assertConforms("Map<String, DV_TEXT>", "Map<String, DV_TEXT>")
    }

    @Test
    fun everythingConformsToAny() {
        assertConforms("DV_QUANTITY", "Any")
        assertConforms("Boolean", "Any")
        assertConforms("List<DV_TEXT>", "Any")
        assertConforms("Map<String, Integer>", "Any")
        assertConforms("Interval<Integer>", "Any")
    }

    @Test
    fun simpleTypeConformsToDirectParent() {
        assertConforms("DV_CODED_TEXT", "DV_TEXT")
        assertConforms("DV_TEXT", "DATA_VALUE")
        assertConforms("Uri", "String")
    }

    @Test
    fun simpleTypeConformsToDistantAncestor() {
        assertConforms("DV_QUANTITY", "DV_QUANTIFIED")
        assertConforms("DV_QUANTITY", "DATA_VALUE")
        assertConforms("OBSERVATION", "CONTENT_ITEM")
        assertConforms("OBSERVATION", "PATHABLE")
    }

    @Test
    fun simpleTypeConformsViaMultipleInheritance() {
        assertConforms("DV_QUANTITY", "Ordered")        // via DV_ORDERED is_a DATA_VALUE, Ordered
        assertConforms("Integer", "Numeric")            // via Ordered_Numeric is_a Ordered, Numeric
        assertConforms("Integer", "Ordered")
        assertConforms("Iso8601_date", "Ordered")       // via Temporal
    }

    @Test
    fun simpleTypeNonConformance() {
        assertNotConforms("DV_TEXT", "DV_CODED_TEXT")   // parent to child
        assertNotConforms("DV_TEXT", "DV_QUANTITY")     // siblings
        assertNotConforms("String", "Numeric")
        assertNotConforms("Boolean", "Ordered")
        assertNotConforms("Any", "DV_TEXT")
    }

    // ------------ Generic types ------------

    @Test
    fun genericTypeConformsWithCovariantParameters() {
        assertConforms("List<DV_CODED_TEXT>", "List<DV_TEXT>")
        assertConforms("List<Integer>", "List<Ordered>")
        assertConforms("Map<String, DV_QUANTITY>", "Map<Ordered, DATA_VALUE>")
    }

    @Test
    fun genericTypeWithWrongParametersDoesNotConform() {
        assertNotConforms("List<DV_TEXT>", "List<DV_CODED_TEXT>")
        assertNotConforms("List<String>", "List<Integer>")
        assertNotConforms("Map<String, DV_TEXT>", "Map<Integer, DV_TEXT>")
        assertNotConforms("Map<String, DV_TEXT>", "Map<String, DV_QUANTITY>")
    }

    @Test
    fun genericTypeConformsToGenericAncestor() {
        assertConforms("List<Integer>", "Container<Numeric>")
        assertConforms("Set<DV_CODED_TEXT>", "Container<DATA_VALUE>")
        assertConforms("Point_interval<Integer>", "Interval<Integer>")
        assertConforms("Proper_interval<Integer>", "Interval<Ordered>")
    }

    @Test
    fun genericTypeWithWrongParametersDoesNotConformToGenericAncestor() {
        assertNotConforms("List<String>", "Container<Numeric>")
        assertNotConforms("Proper_interval<Integer>", "Interval<Real>")
        assertNotConforms("Point_interval<Real>", "Interval<Integer>")
    }

    /**
     * `Map<K, V> is_a Container<V>`: the ancestor's parameter is the map's second parameter, so
     * a positional comparison of generic parameters would give the wrong answer.
     */
    @Test
    fun genericParametersRemappedThroughInheritance() {
        assertConforms("Map<String, DV_CODED_TEXT>", "Container<DV_TEXT>")
        assertNotConforms("Map<String, DV_TEXT>", "Container<String>")
        assertNotConforms("Map<DV_QUANTITY, String>", "Container<DV_QUANTITY>")
    }

    @Test
    fun simpleTypeConformsToClosedGenericAncestor() {
        assertConforms("VERSIONED_COMPOSITION", "VERSIONED_OBJECT<COMPOSITION>")
        assertConforms("VERSIONED_COMPOSITION", "VERSIONED_OBJECT<LOCATABLE>")
        assertConforms("Multiplicity_interval", "Proper_interval<Integer>")
        assertConforms("Multiplicity_interval", "Interval<Integer>")         // via Proper_interval<Integer>
    }

    @Test
    fun simpleTypeDoesNotConformToWrongClosedGenericAncestor() {
        assertNotConforms("VERSIONED_COMPOSITION", "VERSIONED_OBJECT<FOLDER>")
        assertNotConforms("VERSIONED_PARTY", "VERSIONED_OBJECT<COMPOSITION>")
        assertNotConforms("Multiplicity_interval", "Interval<Real>")
    }

    @Test
    fun genericTypeConformsToSimpleAncestor() {
        assertConforms("DV_INTERVAL<DV_QUANTITY>", "DATA_VALUE")
        assertNotConforms("DV_INTERVAL<DV_QUANTITY>", "DV_TEXT")
        assertNotConforms("DV_INTERVAL<DV_QUANTITY>", "DV_QUANTITY")
    }

    @Test
    fun genericTypeConformsViaMultipleInheritance() {
        // DV_INTERVAL<T: DV_ORDERED> is_a DATA_VALUE, Interval<T>
        assertConforms("DV_INTERVAL<DV_QUANTITY>", "Interval<DV_QUANTITY>")
        assertConforms("DV_INTERVAL<DV_QUANTITY>", "Interval<DV_ORDERED>")
        assertNotConforms("DV_INTERVAL<DV_QUANTITY>", "Interval<DV_COUNT>")
    }

    @Test
    fun unrelatedTypesDoNotConform() {
        assertNotConforms("List<String>", "Set<String>")
        assertNotConforms("List<String>", "Interval<String>")
        assertNotConforms("DV_TEXT", "List<DV_TEXT>")
        assertNotConforms("List<DV_TEXT>", "DV_TEXT")
    }

    @Test
    fun nestedGenericTypes() {
        assertConforms("List<List<DV_CODED_TEXT>>", "Container<List<DV_TEXT>>")
        assertConforms("List<List<DV_CODED_TEXT>>", "Container<Container<DATA_VALUE>>")
        assertNotConforms("List<List<DV_TEXT>>", "List<List<DV_CODED_TEXT>>")
        assertNotConforms("List<Set<DV_TEXT>>", "List<List<DV_TEXT>>")
    }

    // ------------ Inheritance validation ------------

    /**
     * Run [BmmModelValidator.validateConformance] on [className] with a fresh error reporter, returning the errors.
     */
    private fun conformanceErrors(className: String): List<String> {
        val errorReporter = CompileStatusReporter(bmmModel.modelId)
        try {
            BmmModelValidator(bmmModel, errorReporter).validateConformance(bmmModel.classDefinition(className))
        } catch (e: BmmBuilderException) {
            // reportError() throws after recording the error
        }
        return errorReporter.statuses.values.flatten().map { it.toString() }
    }

    /**
     * Open generic parameters are matched by name down the inheritance hierarchy, regardless of their position,
     * e.g. `Map<K, V> is_a Container<V>`, `DV_INTERVAL<T> is_a DATA_VALUE, Interval<T>`.
     */
    @Test
    fun genericClassesInheritByParameterName() {
        listOf("Map", "List", "Point_interval", "DV_INTERVAL", "FUNCTION", "PROCEDURE").forEach { className ->
            val errors = conformanceErrors(className)
            assertTrue(errors.isEmpty(), "$className should validate against its parents, but: $errors")
        }
    }

    /**
     * The open type `Map<K, V>` maps to its ancestor `Container<V>` via the parameter name V, not position.
     */
    @Test
    fun openGenericTypeConformsToAncestorByParameterName() {
        val openMapType = bmmModel.classDefinition("Map").type
        assertTrue(validator.typeConforms(openMapType, type("Container<Any>")))
        assertTrue(validator.typeConforms(type("Map<Integer, DV_TEXT>"), type("Container<DATA_VALUE>")))
        assertFalse(validator.typeConforms(type("Map<Integer, DV_TEXT>"), type("Container<Integer>")))
    }

    // ------------ Open generic types ------------

    /**
     * A closed generic parameter conforms to an open (formal) parameter if it conforms to the
     * formal parameter's constraint.
     */
    @Test
    fun closedTypeConformsToOpenTypeWithinConstraint() {
        assertConforms("Interval<Integer>", "Interval<T>")                       // T: Ordered
        assertNotConforms("Interval<Boolean>", "Interval<T>")
        assertConforms("List<DV_TEXT>", "List<T>")                               // T: Any
        assertConforms("DV_INTERVAL<DV_QUANTITY>", "DV_INTERVAL<T>")             // T: DV_ORDERED
        assertNotConforms("DV_INTERVAL<DV_TEXT>", "DV_INTERVAL<T>")
    }

    @Test
    fun openTypesConformByParameterName() {
        assertConforms("Interval<T>", "Interval<T>")
        assertConforms("Proper_interval<T>", "Interval<T>")
        assertNotConforms("Container<T>", "List<T>")
    }

    // ------------ Container types ------------

    @Test
    fun containerTypesConformAsGenericTypes() {
        val listClass = bmmModel.classDefinition("List") as BmmGenericClass
        val mapClass = bmmModel.classDefinition("Map") as BmmGenericClass

        val listOfCodedText = BmmContainerType(unitaryType("DV_CODED_TEXT"), listClass)
        assertTrue(validator.typeConforms(listOfCodedText, type("List<DV_TEXT>")))
        assertTrue(validator.typeConforms(listOfCodedText, type("Container<DATA_VALUE>")))
        assertFalse(validator.typeConforms(listOfCodedText, type("Set<DV_TEXT>")))
        assertTrue(validator.typeConforms(type("List<DV_CODED_TEXT>"), BmmContainerType(unitaryType("DV_TEXT"), listClass)))

        val mapOfText = BmmIndexedContainerType(unitaryType("DV_TEXT"), type("String") as BmmSimpleType, mapClass)
        assertTrue(validator.typeConforms(mapOfText, type("Container<DATA_VALUE>")))
        assertTrue(validator.typeConforms(mapOfText, type("Map<Ordered, DV_TEXT>")))
        assertFalse(validator.typeConforms(mapOfText, type("Map<String, DV_CODED_TEXT>")))
    }

    // ------------ Tuple and routine types ------------

    @Test
    fun tupleTypes() {
        assertTrue(validator.typeConforms(tuple("DV_CODED_TEXT", "Integer"), tuple("DV_TEXT", "Numeric")))
        // child may add trailing items
        assertTrue(validator.typeConforms(tuple("DV_CODED_TEXT", "Integer", "String"), tuple("DV_TEXT", "Numeric")))
        assertFalse(validator.typeConforms(tuple("DV_TEXT"), tuple("DV_TEXT", "Integer")))
        assertFalse(validator.typeConforms(tuple("DV_TEXT", "String"), tuple("DV_CODED_TEXT", "String")))
    }

    @Test
    fun routineTypesConformCovariantly() {
        val childFunc = BmmFunctionType(tuple("DV_CODED_TEXT"), type("Integer"))
        assertTrue(validator.typeConforms(childFunc, BmmFunctionType(tuple("DV_TEXT"), type("Numeric"))))
        assertFalse(validator.typeConforms(BmmFunctionType(tuple("DV_TEXT"), type("Numeric")), childFunc))
        assertFalse(validator.typeConforms(childFunc, BmmFunctionType(tuple("DV_TEXT", "String"), type("Numeric"))))
        assertFalse(validator.typeConforms(childFunc, BmmFunctionType(tuple("DV_TEXT"), type("String"))))

        assertTrue(validator.typeConforms(BmmProcedureType(tuple("DV_QUANTITY")), BmmProcedureType(tuple("DV_ORDERED"))))
        assertFalse(validator.typeConforms(BmmProcedureType(tuple("DV_ORDERED")), BmmProcedureType(tuple("DV_QUANTITY"))))
        assertFalse(validator.typeConforms(childFunc, BmmProcedureType(tuple("DV_CODED_TEXT"))))
    }
}
