package bmmModel.metaClass

import bmmModel.module.BmmModel
import bmmModel.module.BmmModule
import bmmModel.module.BmmPackage
import bmmModel.metaType.BmmModelType
import java.io.Serializable
import kotlin.invoke

/**
 * Meta-type corresponding a class definition in an object model. Inheritance is specified by the ancestors
 * attribute, which contains a list of types rather than classes. Inheritance is thus understood in BMM as
 * a stated relationship between classes. The equivalent relationship between types is conformance.
 */
abstract class BmmClass (name: String, abstractFlag: Boolean, primitiveFlag: Boolean) : BmmModule(name), Serializable {

    /**
     * True if this class is abstract in its model.
     */
    var isAbstract: Boolean = abstractFlag

    /**
     * True if this class is designated a primitive type within the overall type system of the schema.
     */
    var isPrimitive: Boolean = primitiveFlag

    /**
     * List of immediate inheritance parents.
     */
    var ancestors: MutableMap<String, BmmModelType> = LinkedHashMap<String, BmmModelType>()

    /**
     * Package this class belongs to.
     */
    var `package`: BmmPackage? = null

    /**
     * The BMM Model containing this class
     */
    var bmmModel: BmmModel? = null

    /**
     * List of properties defined in this class.
     */
    var properties: MutableMap<String, BmmProperty<*>> = HashMap<String, BmmProperty<*>>()

    /**
     * Reference to original source schema defining this class. Useful for UI tools to determine which original
     * file to open for a given class for manual editing.
     * TODO: Rename to sourceFilePath
     */
    var sourceSchemaId: String = ""

    /**
     * List of immediate inheritance descendants.
     */
    var immediateDescendants: MutableList<BmmClass> = ArrayList<BmmClass>()

    /**
     * True if this definition overrides a class of the same name in an included schema.
     */
    var isOverride: Boolean = false

    /**
     * Returns a type object corresponding to this class.
     */
    abstract fun type(): BmmModelType

    /**
     * Add ancestor to class. Ancestor must have a name.
     */
    fun addAncestor(ancestor: BmmModelType) {
        ancestors.put(ancestor.typeName(), ancestor)
    }

    /**
     * Flat list of properties defined in this class and ancestors
     */
    fun flatProperties(): MutableMap<String, BmmProperty<*>> {
        val result: MutableMap<String, BmmProperty<*>> = LinkedHashMap()
        this.ancestors.forEach { (ancestorName: String, ancestor: BmmModelType) ->
            result.putAll(ancestor.baseClass.flatProperties())
        }
        result.putAll(properties)
        return result
    }

    /**
     * Method adds property to class.
     */
    fun addProperty(property: BmmProperty<*>) {
        properties.put(property.name, property)
    }

    /**
     * Method adds immediate descendant for this class.
     */
    fun addImmediateDescendant(immediateDescendant: BmmClass) {
        this.immediateDescendants.add(immediateDescendant)
    }

    /**
     * Returns list of all inheritance parent class names, recursively.
     */
    fun findAllAncestors(): MutableList<String?> {
        val ancestors = this.ancestors
        val result: MutableList<String?> = ArrayList<String?>(ancestors.keys)
        for (ancestor in ancestors.values) {
            result.addAll(ancestor.baseClass.findAllAncestors())
        }
        return result
    }

    /**
     * Compute all descendants by following immediate_descendants.
     *
     * @return
     */
    fun findAllDescendants(): MutableList<String?> {
        val descendants = this.immediateDescendants
        val result: MutableList<String> = ArrayList<String>(descendants)
        for (descendant in descendants) {
            val classDefinition = this.bmmModel!!.getClassDefinition(descendant)
            if (classDefinition != null) {
                result.addAll(classDefinition.findAllDescendants())
            }
        }
        return result
    }

    /**
     * List of names of immediate supplier classes, including concrete generic parameters, concrete descendants of
     * abstract statically defined types, and inherited suppliers. (Where generics are unconstrained, no class name is
     * added, since logically it would be 'ANY' and this can always be assumed anyway). This list includes primitive types.
     */
    fun findSuppliers(): MutableList<String> {
        throw UnsupportedOperationException("Not implemented yet")
    }

    /**
     * Same as `suppliers' minus primitive types, as defined in input schema.
     */
    fun findSuppliersNonPrimitive(): MutableList<String> {
        throw UnsupportedOperationException("Not implemented yet")
    }

    /**
     * List of names of all classes in full supplier closure, including concrete generic parameters; (where generics
     * are unconstrained, no class name is added, since logically it would be 'ANY' and this can always be assumed
     * anyway). This list includes primitive types.
     */
    fun findSupplierClosure(): MutableList<String> {
        throw UnsupportedOperationException("Not implemented yet")
    }

    val packagePath: String?
        /**
         * Fully qualified package name, of form: 'package.package'.
         */
        get() = if (this.`package` == null) null else `package`!!.getPath()

    val classPath: String?
        /**
         * Fully qualified class name, of form: 'package.package.CLASS' with package path in lower-case and class in
         * original case.
         */
        get() {
            throw UnsupportedOperationException("Not implemented yet")
        }

    fun effectivePropertyType(propertyName: String?): String? {
        val property = this.flatProperties().get(propertyName)
        return if (property == null) bmmModel.BmmDefinitions.UNKNOWN_TYPE_NAME else property.type().typeName
    }

    /**
     * Creates a shallow clone of the class.
     */
    open fun duplicate(): BmmClass? {
        val result: BmmClass?
        if (this is BmmGenericClass)
            result = BmmGenericClass(this.name, this.documentation, this.isAbstract)
        else
            result = BmmSimpleClass(this.name, this.documentation, this.isAbstract)


        result.properties.putAll(this.properties)
        result.sourceSchemaId = this.sourceSchemaId
        result.ancestors.putAll(this.ancestors)
        result.immediateDescendants = this.immediateDescendants
        result.isOverride = this.isOverride
        result.isPrimitive = this.isPrimitive
        result.`package` = this.`package`
        result.bmmModel = this.bmmModel
        return result
    }

    /**
     * Return true if there is a property with the name propertyName
     * @param propertyName
     * @return
     */
    fun hasPropertyWithName(propertyName: String?): Boolean {
        return properties.containsKey(propertyName)
    }

    /**
     * Return true if there is a property with the name propertyName
     * @param propertyName
     * @return
     */
    fun hasFlatPropertyWithName(propertyName: String?): Boolean {
        return this.flatProperties().containsKey(propertyName)
    }

    override fun toString(): String {
        return name
    }
}
