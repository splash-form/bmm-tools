package org.splashform.publisher.adoc

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.metaModel.feature.BmmConstant
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.publisher.writer.AntoraDefinitions

/**
 * The links of the class pages of an Antora site, made by the publisher for the models published
 * ([configure]): to the classes named in expressions (e.g. invariants), and to the pages of the
 * terminology resources (if published) named by value-set constraints (`«iana.media_types»`), the
 * values of string constants, or constants of a class (`TV.Value_set_id_setting`) whose value is
 * one.
 */
object AdocLinks {

    /** The classes of the models published, by name. */
    private var classes: Map<String, BmmClass> = emptyMap()

    /** The pages of the terminology resources; null if not published. */
    private var terminology: TerminologySiteWriter? = null

    /** The value-set constraints met (e.g. `iana.media_types`) while there are no pages of the terminology resources to link them to. */
    private val notLinked: MutableSet<String> = sortedSetOf()

    /**
     * The value-set constraints met since [configure] that are not linked because no terminology
     * resources are published (e.g. no terminology repository set for the site).
     */
    val valueSetsNotLinked: Set<String>
        get() = notLinked

    private val VALUE_CONSTRAINT: Regex = Regex("""${BmmSyntaxDefinitions.SYM_LEFT_GUILLEMET}([^${BmmSyntaxDefinitions.SYM_RIGHT_GUILLEMET}]+)${BmmSyntaxDefinitions.SYM_RIGHT_GUILLEMET}""")

    /** A string literal, or an identifier, possibly qualified by a class (`TV.Code_set_id_languages`). */
    private val EXPRESSION_TOKEN: Regex = Regex(""""[^"]*"|(?<![\w.])([A-Za-z_]\w*)(?:\.([A-Za-z_]\w*))?""")

    /** Link to the classes of [bmmModels], and to the pages of [terminology] (none if null). */
    fun configure(bmmModels: Collection<BmmModel>, terminology: TerminologySiteWriter?) {
        classes = bmmModels.flatMap { it -> it.classDefinitions.values }.associateBy { it -> it.name }
        this.terminology = terminology
        notLinked.clear()
    }

    /** [signature] (a type signature, its classes already linked), its value-set constraints linked to their pages. */
    fun withValueSetLinks(signature: String): String {
        val terminology = terminology
        if (terminology == null) {
            VALUE_CONSTRAINT.findAll(signature).forEach { it -> notLinked.add(it.groupValues[1]) }
            return signature
        }
        return VALUE_CONSTRAINT.replace(signature) { it ->
            val ref = it.groupValues[1]
            terminology.pageOf(ref)?.let { page -> "${BmmSyntaxDefinitions.SYM_LEFT_GUILLEMET}${TerminologySiteWriter.xref(page, ref)}${BmmSyntaxDefinitions.SYM_RIGHT_GUILLEMET}" } ?: it.value
        }
    }

    /**
     * [expression] (e.g. an invariant), the classes it names linked to their pages, and its
     * terminology resources (string literals, constants of classes) to theirs.
     */
    fun withLinks(expression: String): String =
        EXPRESSION_TOKEN.replace(expression) { it ->
            val text = it.value
            val name = it.groupValues[1]
            val member = it.groupValues[2]
            val bmmClass = classes[name]
            when {
                text.startsWith("\"") -> stringLink(text)
                bmmClass == null -> text
                member.isEmpty() -> AntoraDefinitions.adocLinkForClass(bmmClass)
                else -> "${AntoraDefinitions.adocLinkForClass(bmmClass)}.${constantLink(bmmClass, member)}"
            }
        }

    /** The string literal [literal] (with its quotes), linked to the page of the terminology resource it names, if any. */
    fun stringLink(literal: String): String {
        val value = literal.removeSurrounding("\"")
        return terminologyPage(value)?.let { it -> "\"${TerminologySiteWriter.xref(it, value)}\"" } ?: literal
    }

    // ---- Implementation ----

    /** [name], linked to the page of the terminology resource that is the value of the constant [name] of [bmmClass], if any. */
    private fun constantLink(bmmClass: BmmClass, name: String): String {
        val constant = bmmClass.features[name] as? BmmConstant ?: return name
        return terminologyPage(constant.generator.toString().removeSurrounding("\""))?.let { it -> TerminologySiteWriter.xref(it, name) } ?: name
    }

    private fun terminologyPage(ref: String): String? = if (ref.isBlank()) null else terminology?.pageOf(ref)
}
