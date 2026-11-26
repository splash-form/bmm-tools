package visitor

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.metaModel.feature.BmmConstant
import org.splashform.bmmModel.metaModel.feature.BmmContainerProperty
import org.splashform.bmmModel.metaModel.value.BmmIntegerValue
import org.splashform.elModel.expression.ElLiteral
import org.splashform.bmmModel.metaModel.feature.BmmFeature
import org.splashform.bmmModel.metaModel.feature.BmmFunction
import org.splashform.bmmModel.metaModel.feature.BmmProperty
import org.splashform.bmmModel.metaModel.feature.BmmUnitaryProperty
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.metaClass.BmmEnumeration
import org.splashform.bmmModel.metaModel.metaClass.BmmEnumerationInteger
import org.splashform.bmmModel.metaModel.metaClass.BmmFeatureGroup
import org.splashform.bmmModel.metaModel.metaClass.BmmSimpleClass
import org.splashform.bmmModel.metaModel.type.BmmContainerType
import org.splashform.bmmModel.metaModel.type.BmmGenericType
import org.splashform.bmmModel.metaModel.type.BmmSimpleType
import org.splashform.bmmModel.metaModel.type.BmmType
import org.splashform.bmmModel.visitor.BmmClassIterator
import org.splashform.bmmModel.visitor.BmmClassVisitor
import elModel.visitor.ElExpressionVisitor
import org.junit.jupiter.api.Test
import org.splashform.bmmModel.metaModel.metaClass.BmmSourceArtifact
import kotlin.test.assertTrue
import kotlin.test.assertEquals

/**
 * Tests for the BmmClassVisitor and BmmClassIterator.
 */
class BmmClassVisitorTest {

    /**
     * A recording visitor that tracks all visited elements.
     */
    class RecordingBmmClassVisitor : BmmClassVisitor() {

        override fun reset() {
            visitedElements.clear()
        }

        val visitedElements = mutableListOf<String>()

        override fun createElExpressionVisitor(): ElExpressionVisitor {
            return RecordingElExpressionVisitor(visitedElements)
        }

        // BmmClass hierarchy
        override fun enterBmmClass(element: BmmClass) {
            visitedElements.add("enterBmmClass:${element.name}")
        }
        override fun exitBmmClass(element: BmmClass) {
            visitedElements.add("exitBmmClass:${element.name}")
        }

        override fun enterBmmSimpleClass(element: BmmSimpleClass) {
            visitedElements.add("enterBmmSimpleClass:${element.name}")
        }
        override fun exitBmmSimpleClass(element: BmmSimpleClass) {
            visitedElements.add("exitBmmSimpleClass:${element.name}")
        }

        override fun enterBmmEnumeration(element: BmmEnumeration) {
            visitedElements.add("enterBmmEnumeration:${element.name}")
        }
        override fun exitBmmEnumeration(element: BmmEnumeration) {
            visitedElements.add("exitBmmEnumeration:${element.name}")
        }

        override fun enterBmmEnumerationInteger(element: BmmEnumerationInteger) {
            visitedElements.add("enterBmmEnumerationInteger:${element.name}")
        }
        override fun exitBmmEnumerationInteger(element: BmmEnumerationInteger) {
            visitedElements.add("exitBmmEnumerationInteger:${element.name}")
        }

        // BmmFeatureGroup
        override fun enterBmmFeatureGroup(element: BmmFeatureGroup) {
            visitedElements.add("enterBmmFeatureGroup:${element.name}")
        }
        override fun exitBmmFeatureGroup(element: BmmFeatureGroup) {
            visitedElements.add("exitBmmFeatureGroup:${element.name}")
        }

        // BmmFeature hierarchy
        override fun enterBmmFeature(element: BmmFeature) {
            visitedElements.add("enterBmmFeature:${element.name}")
        }
        override fun exitBmmFeature(element: BmmFeature) {
            visitedElements.add("exitBmmFeature:${element.name}")
        }

        override fun enterBmmProperty(element: BmmProperty) {
            visitedElements.add("enterBmmProperty:${element.name}")
        }
        override fun exitBmmProperty(element: BmmProperty) {
            visitedElements.add("exitBmmProperty:${element.name}")
        }

        override fun enterBmmUnitaryProperty(element: BmmUnitaryProperty) {
            visitedElements.add("enterBmmUnitaryProperty:${element.name}")
        }
        override fun exitBmmUnitaryProperty(element: BmmUnitaryProperty) {
            visitedElements.add("exitBmmUnitaryProperty:${element.name}")
        }

        override fun enterBmmContainerProperty(element: BmmContainerProperty) {
            visitedElements.add("enterBmmContainerProperty:${element.name}")
        }
        override fun exitBmmContainerProperty(element: BmmContainerProperty) {
            visitedElements.add("exitBmmContainerProperty:${element.name}")
        }

        override fun enterBmmFunction(element: BmmFunction) {
            visitedElements.add("enterBmmFunction:${element.name}")
        }
        override fun exitBmmFunction(element: BmmFunction) {
            visitedElements.add("exitBmmFunction:${element.name}")
        }

        // BmmType hierarchy
        override fun enterBmmType(element: BmmType) {
            visitedElements.add("enterBmmType:${element.typeName}")
        }
        override fun exitBmmType(element: BmmType) {
            visitedElements.add("exitBmmType:${element.typeName}")
        }

        override fun enterBmmSimpleType(element: BmmSimpleType) {
            visitedElements.add("enterBmmSimpleType:${element.typeName}")
        }
        override fun exitBmmSimpleType(element: BmmSimpleType) {
            visitedElements.add("exitBmmSimpleType:${element.typeName}")
        }

        override fun enterBmmContainerType(element: BmmContainerType) {
            visitedElements.add("enterBmmContainerType:${element.typeName}")
        }
        override fun exitBmmContainerType(element: BmmContainerType) {
            visitedElements.add("exitBmmContainerType:${element.typeName}")
        }

        override fun enterBmmGenericType(element: BmmGenericType) {
            visitedElements.add("enterBmmGenericType:${element.typeName}")
        }
        override fun exitBmmGenericType(element: BmmGenericType) {
            visitedElements.add("exitBmmGenericType:${element.typeName}")
        }
    }

    /**
     * A recording visitor for ElExpression elements.
     */
    class RecordingElExpressionVisitor(
        private val visitedElements: MutableList<String>
    ) : ElExpressionVisitor() {
        // For now, we just record that we entered/exited the expression visitor
        // In a real scenario, we would record specific expression types
    }

    /**
     * Test that the visitor correctly traverses a simple class structure.
     */
    @Test
    fun testVisitorTraversesSimpleClass() {
        // Create a simple class programmatically for testing
        val simpleClass = BmmSimpleClass(BmmSourceArtifact("test"),"TestClass", "A test class", false)
        simpleClass.addFeatureGroup("access")

        val visitor = RecordingBmmClassVisitor()
        val iterator = BmmClassIterator(visitor)

        iterator.iterate(simpleClass)

        // Verify enter/exit pairing
        assertTrue(visitor.visitedElements.contains("enterBmmClass:TestClass"))
        assertTrue(visitor.visitedElements.contains("exitBmmClass:TestClass"))
        assertTrue(visitor.visitedElements.contains("enterBmmSimpleClass:TestClass"))
        assertTrue(visitor.visitedElements.contains("exitBmmSimpleClass:TestClass"))
        assertTrue(visitor.visitedElements.contains("enterBmmFeatureGroup:access"))
        assertTrue(visitor.visitedElements.contains("exitBmmFeatureGroup:access"))

        // Verify correct order - enter before exit
        val enterClassIdx = visitor.visitedElements.indexOf("enterBmmClass:TestClass")
        val exitClassIdx = visitor.visitedElements.indexOf("exitBmmClass:TestClass")
        assertTrue(enterClassIdx < exitClassIdx, "enterBmmClass should come before exitBmmClass")
    }

    /**
     * Test that the visitor correctly traverses an enumeration.
     */
    @Test
    fun testVisitorTraversesEnumeration() {
        // Create an enumeration programmatically
        val enumeration = BmmEnumerationInteger(BmmSourceArtifact("test"),"Status", "A status enumeration")
        enumeration.addFeatureGroup(BmmSyntaxDefinitions.BMM_ENUM_VALUES_GROUP)
        listOf("active", "inactive", "pending").forEachIndexed { index, name ->
            enumeration.addFeature(BmmSyntaxDefinitions.BMM_ENUM_VALUES_GROUP,
                BmmConstant(name, "", enumeration.type, ElLiteral(BmmIntegerValue(index.toString()))))
        }

        val visitor = RecordingBmmClassVisitor()
        val iterator = BmmClassIterator(visitor)

        iterator.iterate(enumeration)

        // Verify enumeration-specific methods are called
        assertTrue(visitor.visitedElements.contains("enterBmmEnumerationInteger:Status"))
        assertTrue(visitor.visitedElements.contains("exitBmmEnumerationInteger:Status"))

        // Verify proper nesting - BmmClass should wrap BmmEnumerationInteger
        val enterClassIdx = visitor.visitedElements.indexOf("enterBmmClass:Status")
        val enterEnumIntIdx = visitor.visitedElements.indexOf("enterBmmEnumerationInteger:Status")
        val exitEnumIntIdx = visitor.visitedElements.indexOf("exitBmmEnumerationInteger:Status")
        val exitClassIdx = visitor.visitedElements.indexOf("exitBmmClass:Status")

        assertTrue(enterClassIdx < enterEnumIntIdx, "enterBmmClass should come before enterBmmEnumerationInteger")
        assertTrue(exitEnumIntIdx < exitClassIdx, "exitBmmEnumerationInteger should come before exitBmmClass")

        // the values are visited once, as the constants of the feature group "values"
        assertEquals(listOf("enterBmmFeatureGroup:values"), visitor.visitedElements.filter { it -> it.startsWith("enterBmmFeatureGroup") })
        assertEquals(listOf("active", "inactive", "pending").map { it -> "enterBmmFeature:$it" },
            visitor.visitedElements.filter { it -> it.startsWith("enterBmmFeature:") })
        assertEquals(listOf(0, 1, 2), enumeration.valueLiterals)
    }

    /**
     * Test that the visitor correctly tracks depth-first traversal order.
     */
    @Test
    fun testDepthFirstTraversalOrder() {
        // Create a class with multiple feature groups
        val simpleClass = BmmSimpleClass(BmmSourceArtifact("test"),"OrderedClass", "Test traversal order", false)
        simpleClass.addFeatureGroup("group1")
        simpleClass.addFeatureGroup("group2")

        val visitor = RecordingBmmClassVisitor()
        val iterator = BmmClassIterator(visitor)

        iterator.iterate(simpleClass)

        // Verify that feature groups are visited in depth-first order
        // (enter group1, exit group1) should complete before (enter group2, exit group2)
        val enterGroup1 = visitor.visitedElements.indexOf("enterBmmFeatureGroup:group1")
        val exitGroup1 = visitor.visitedElements.indexOf("exitBmmFeatureGroup:group1")
        val enterGroup2 = visitor.visitedElements.indexOf("enterBmmFeatureGroup:group2")
        val exitGroup2 = visitor.visitedElements.indexOf("exitBmmFeatureGroup:group2")

        if (enterGroup1 >= 0 && enterGroup2 >= 0) {
            // If group1 is visited first, it should complete before group2 starts
            if (enterGroup1 < enterGroup2) {
                assertTrue(exitGroup1 < enterGroup2, "group1 should complete before group2 starts")
            } else {
                assertTrue(exitGroup2 < enterGroup1, "group2 should complete before group1 starts")
            }
        }
    }

    /**
     * Test that enter/exit pairs are properly balanced.
     */
    @Test
    fun testEnterExitBalance() {
        val simpleClass = BmmSimpleClass(BmmSourceArtifact("test"),"BalanceTest", "Test enter/exit balance", false)
        simpleClass.addFeatureGroup("features")

        val visitor = RecordingBmmClassVisitor()
        val iterator = BmmClassIterator(visitor)

        iterator.iterate(simpleClass)

        // Count enters and exits
        val enters = visitor.visitedElements.count { it.startsWith("enter") }
        val exits = visitor.visitedElements.count { it.startsWith("exit") }

        assertEquals(enters, exits, "Number of enter calls should equal number of exit calls")
    }
}
