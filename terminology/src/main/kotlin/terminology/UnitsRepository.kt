package org.splashform.terminology

import java.io.File
import java.io.IOException

/**
 * A measurable property (e.g. `Length`), of the SPLASH units repository: its [id] in the
 * repository, its [name], and its concept in the openEHR terminology (e.g. `122`, the code of
 * `DV_QUANTITY.property` constraints, `[openehr::122]`), if any.
 */
class MeasurableProperty(id: String, name: String, openehrCode: String?) {

    val id: String = id

    val name: String = name

    /** The id of the openEHR concept of the property; null if none. */
    val openehrCode: String? = openehrCode

    override fun toString(): String = name
}

/**
 * A unit of measure of a [property] (e.g. `cm`, of `Length`): its [symbol] (as in
 * `DV_QUANTITY.units`), [name], and UCUM code; its value in the primary unit of the property is
 * `value * conversion * 10^coefficient` (e.g. `cm`: 1 and -2, `in`: 0.0254 and none).
 */
class MeasurementUnit(property: MeasurableProperty, symbol: String, name: String, conversion: Double?, coefficient: Int?, isPrimary: Boolean, ucum: String) {

    val property: MeasurableProperty = property

    /** The unit, e.g. `cm`, `1000th in`. */
    val symbol: String = symbol

    val name: String = name

    /** The factor converting a value in this unit to the primary unit (with [coefficient]); null if none given. */
    val conversion: Double? = conversion

    /** The power of ten of the [conversion]; null if none (i.e. 0). */
    val coefficient: Int? = coefficient

    /** True if this is the primary unit of the [property] (e.g. `m` for `Length`). */
    val isPrimary: Boolean = isPrimary

    /** The UCUM code of the unit, e.g. `[in_i]`; empty if none. */
    val ucum: String = ucum

    override fun toString(): String = symbol
}

/**
 * The SPLASH units repository at [rootDir]: the measurable properties
 * (`property_units/properties.csv`: `id, property, openehr_code`) and their units
 * (`property_units/units.csv`: `property_id, unit, name, conversion, coefficient, primary, ucum`).
 * Rows that cannot be read are skipped, and why is in [problems].
 */
class UnitsRepository(rootDir: File) {

    // ---- Access ----

    val rootDir: File = rootDir

    // before the members read when created, which report problems
    private val problemList: MutableList<String> = mutableListOf()

    /** True if [rootDir] has the properties file. */
    val isValid: Boolean
        get() = File(rootDir, PROPERTIES_FILE).isFile

    /** Why files or rows of the repository could not be read, if any. */
    val problems: List<String>
        get() = problemList.toList()

    /** The properties, in order. */
    val properties: List<MeasurableProperty> = readProperties()

    /** The units of each property, in order. */
    val units: Map<MeasurableProperty, List<MeasurementUnit>> = readUnits()

    /** The property [name] (matched ignoring case); null if none. */
    fun property(name: String): MeasurableProperty? = properties.firstOrNull { it -> it.name.equals(name, ignoreCase = true) }

    /** The property of the openEHR concept [openehrCode] (e.g. `122`); null if none. */
    fun propertyOfOpenehrCode(openehrCode: String): MeasurableProperty? = properties.firstOrNull { it -> it.openehrCode == openehrCode }

    /** The units of [property], in order. */
    fun unitsOf(property: MeasurableProperty): List<MeasurementUnit> = units[property] ?: emptyList()

    /** The unit [symbol] of [property] (matched exactly: units are case sensitive); null if none. */
    fun unit(property: MeasurableProperty, symbol: String): MeasurementUnit? = unitsOf(property).firstOrNull { it -> it.symbol == symbol }

    /** The primary unit of [property]; null if none. */
    fun primaryUnit(property: MeasurableProperty): MeasurementUnit? = unitsOf(property).firstOrNull { it -> it.isPrimary }

    /** The units with the [symbol], of whatever property. */
    fun unitsWithSymbol(symbol: String): List<MeasurementUnit> = units.values.flatten().filter { it -> it.symbol == symbol }

    // ---- Implementation ----

    private fun readProperties(): List<MeasurableProperty> =
        readTable(File(rootDir, PROPERTIES_FILE))?.records?.mapNotNull { it ->
            val id = it[ID].orEmpty()
            val name = it[PROPERTY].orEmpty()
            when {
                id.isEmpty() || name.isEmpty() -> null
                else -> MeasurableProperty(id, name, it[OPENEHR_CODE]?.takeIf { code -> code.isNotEmpty() })
            }
        } ?: emptyList()

    private fun readUnits(): Map<MeasurableProperty, List<MeasurementUnit>> {
        val byId = properties.associateBy { it -> it.id }
        val units = readTable(File(rootDir, UNITS_FILE))?.records?.mapNotNull { it ->
            val property = byId[it[PROPERTY_ID].orEmpty()]
            val symbol = it[UNIT].orEmpty()
            when {
                property == null -> {
                    problemList.add("$UNITS_FILE: unit '$symbol' of unknown property ${it[PROPERTY_ID]}")
                    null
                }
                symbol.isEmpty() -> null
                else -> MeasurementUnit(
                    property, symbol, it[NAME].orEmpty(), it[CONVERSION]?.toDoubleOrNull(), it[COEFFICIENT]?.toIntOrNull(),
                    it[PRIMARY].toBoolean(), it[UCUM].orEmpty()
                )
            }
        } ?: emptyList()
        return units.groupBy { it -> it.property }
    }

    private fun readTable(file: File): CsvTable? =
        try {
            CsvTable.read(file)
        } catch (e: IOException) {
            problemList.add("cannot read ${file.path}: ${e.message}")
            null
        }

    companion object {
        const val PROPERTIES_FILE: String = "property_units/properties.csv"
        const val UNITS_FILE: String = "property_units/units.csv"
        private const val ID: String = "id"
        private const val PROPERTY: String = "property"
        private const val OPENEHR_CODE: String = "openehr_code"
        private const val PROPERTY_ID: String = "property_id"
        private const val UNIT: String = "unit"
        private const val NAME: String = "name"
        private const val CONVERSION: String = "conversion"
        private const val COEFFICIENT: String = "coefficient"
        private const val PRIMARY: String = "primary"
        private const val UCUM: String = "ucum"
    }
}
