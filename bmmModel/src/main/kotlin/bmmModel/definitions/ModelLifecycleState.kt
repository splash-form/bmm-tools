package org.splashform.bmmModel.definitions

enum class ModelLifecycleState(code: Int, description: String) {

    UNMANAGED   (0, "unmanaged"),
    DRAFT       (1, "draft"),
    DEVELOPMENT (2, "development"),
    REVIEW      (4, "review"),
    PUBLISHED   (5, "published"),
    REJECTED    (6, "rejected"),
    OBSOLETE    (7, "obsolete");

    val code: Int = code
    val description: String = description

    companion object {
        fun fromCode(code: Int): ModelLifecycleState? {
            return entries.find { it.code == code }
        }
    }
}