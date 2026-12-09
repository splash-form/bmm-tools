package org.splashform.publisher.adoc

import java.math.BigDecimal
import org.splashform.publisher.adoc.AdocSite.cell
import org.splashform.publisher.adoc.AdocSite.table
import org.splashform.terminology.MeasurableProperty
import org.splashform.terminology.UnitsRepository

/**
 * The pages of the knowledge resources in an Antora site, in the module `knowledge`: the units of
 * [units] (the measurable properties, then the units of each), their tables in
 * `ROOT/examples/knowledge/units/`; and the navigation of the module.
 */
class KnowledgeSiteWriter(units: UnitsRepository) {

    private val units: UnitsRepository = units

    /**
     * The files of the site, by path from the root of the Antora source (e.g.
     * `modules/knowledge/pages/units-gen.adoc`); the navigation file only if [withNav].
     */
    fun files(withNav: Boolean): Map<String, String> = buildMap {
        put("$PAGES_PATH$UNITS_PAGE${AdocSite.GEN}.adoc", unitsPage())
        put("$EXAMPLES_PATH$PROPERTIES_FRAGMENT", propertiesTable())
        units.properties.forEach { it -> put("$EXAMPLES_PATH${unitsFragment(it)}", unitsTable(it)) }
        if (withNav)
            put(NAV_PATH, ".Knowledge\n* xref:$MODULE:$UNITS_PAGE${AdocSite.GEN}.adoc[]\n")
    }

    // ---- Pages ----

    private fun unitsPage(): String = buildString {
        append(AdocSite.pageStart("Units"))
        append("The units of the measurable properties: ${count(units.properties.size, "property", "properties")}, ${count(units.units.values.sumOf { it -> it.size }, "unit", "units")}.\n\n")
        append("== Properties\n\n")
        append("include::$EXAMPLE_INCLUDE$PROPERTIES_FRAGMENT[]\n\n")
        append("== Units\n\n")
        units.properties.forEach { it ->
            append("[#${anchor(it)}]\n=== ${it.name}\n\n")
            append("include::$EXAMPLE_INCLUDE${unitsFragment(it)}[]\n\n")
        }
    }

    // ---- Tables ----

    private fun propertiesTable(): String =
        table("3,1,1,2", listOf("Property", "openEHR code", "Units", "Primary unit"), units.properties.map { it ->
            listOf("<<${anchor(it)},${it.name}>>", cell(it.openehrCode.orEmpty()), "${units.unitsOf(it).size}", cell(units.primaryUnit(it)?.symbol.orEmpty()))
        })

    private fun unitsTable(property: MeasurableProperty): String =
        table("2,4,2,1,1,2", listOf("Unit", "Name", "Conversion", "Coefficient", "Primary", "UCUM"), units.unitsOf(property).map { it ->
            listOf(cell(it.symbol), cell(it.name), it.conversion?.let { value -> number(value) }.orEmpty(), it.coefficient?.toString().orEmpty(), if (it.isPrimary) "yes" else "", cell(it.ucum))
        })

    // ---- Implementation ----

    private fun anchor(property: MeasurableProperty): String = "units_${property.id}"

    private fun unitsFragment(property: MeasurableProperty): String = "units/${property.id}.adoc"

    private fun count(count: Int, singular: String, plural: String): String = "$count ${if (count == 1) singular else plural}"

    /** [value] without trailing zeros, e.g. `2.54`, `1`. */
    private fun number(value: Double): String = BigDecimal(value.toString()).stripTrailingZeros().toPlainString()

    companion object {
        const val MODULE: String = "knowledge"
        const val NAV_PATH: String = "modules/$MODULE/nav${AdocSite.GEN}.adoc"
        const val PAGES_PATH: String = "modules/$MODULE/pages/"
        const val EXAMPLES_PATH: String = "modules/ROOT/examples/$MODULE/"
        const val UNITS_PAGE: String = "units"

        private const val EXAMPLE_INCLUDE: String = "ROOT:example\$$MODULE/"
        private const val PROPERTIES_FRAGMENT: String = "units/properties.adoc"
    }
}
