package com.ideacommons.app.data.model

import com.google.firebase.Timestamp

/**
 * Represents a Creative Commons license option for protecting idea submissions.
 *
 * @property code Short identifier used in the database.
 * @property displayName Human-readable Chinese name.
 * @property description Brief explanation shown to the user during selection.
 * @property url Link to the full CC legal deed.
 * @property allowsCommercial Whether the license permits commercial use.
 * @property allowsDerivatives Whether the license permits derivative works.
 * @property isPublicDomain Whether the license dedicates the work to the public domain.
 */
enum class CreativeCommonsLicense(
    val code: String,
    val displayName: String,
    val description: String,
    val url: String,
    val allowsCommercial: Boolean,
    val allowsDerivatives: Boolean,
    val isPublicDomain: Boolean = false
) {
    CC_BY_SA_40(
        code = "CC-BY-SA-4.0",
        displayName = "CC BY-SA 4.0",
        description = "署名-相同方式共享：允许他人以任何目的使用（包括商业），但必须署名并以相同协议共享",
        url = "https://creativecommons.org/licenses/by-sa/4.0/",
        allowsCommercial = true,
        allowsDerivatives = true
    ),
    CC_BY_NC_SA_40(
        code = "CC-BY-NC-SA-4.0",
        displayName = "CC BY-NC-SA 4.0",
        description = "署名-非商业-相同方式共享：允许非商业使用，必须署名并以相同协议共享",
        url = "https://creativecommons.org/licenses/by-nc-sa/4.0/",
        allowsCommercial = false,
        allowsDerivatives = true
    ),
    CC_BY_ND_40(
        code = "CC-BY-ND-4.0",
        displayName = "CC BY-ND 4.0",
        description = "署名-禁止演绎：允许以原样使用（包括商业），但不得修改或改编",
        url = "https://creativecommons.org/licenses/by-nd/4.0/",
        allowsCommercial = true,
        allowsDerivatives = false
    ),
    CC0(
        code = "CC0",
        displayName = "CC0 1.0",
        description = "公共领域 dedication：放弃所有权利，作品进入公共领域，他人可自由使用",
        url = "https://creativecommons.org/publicdomain/zero/1.0/",
        allowsCommercial = true,
        allowsDerivatives = true,
        isPublicDomain = true
    );

    companion object {
        /** Returns the enum value from a code string stored in the database. */
        fun fromCode(code: String): CreativeCommonsLicense =
            entries.find { it.code == code } ?: CC_BY_SA_40
    }
}

/**
 * Available categories/tags for ideas.
 */
enum class IdeaTag(val displayName: String) {
    TECHNOLOGY("科技"),
    ART("艺术"),
    SOCIAL_EXPERIMENT("社会实验"),
    GAME("游戏"),
    PURE_FANTASY("纯幻想"),
    FEASIBLE("可落地"),
    EDUCATION("教育"),
    ENVIRONMENT("环境"),
    COMMUNITY("社区"),
    OTHER("其他");

    companion object {
        fun fromDisplayName(name: String): IdeaTag? =
            entries.find { it.displayName == name }
    }
}

/**
 * Core data model for an idea entry in Firestore.
 * Maps to the top-level "ideas" collection.
 *
 * @property id Firestore document ID (auto-generated).
 * @property title Required: Title of the idea.
 * @property tags List of category tags (e.g., ["科技", "艺术"]).
 * @property summary Required: Core idea overview, protected by the chosen license.
 * @property license Creative Commons license code (e.g., "CC-BY-SA-4.0").
 * @property detailedDescription Optional: Detailed execution plan with separate license consideration.
 * @property contactLink Optional: Discord/Telegram/WeChat group invite link.
 * @property authorId Firebase Auth UID of the creator.
 * @property authorName Display name of the creator.
 * @property createdAt Firestore server timestamp of creation.
 * @property updatedAt Firestore server timestamp of last update.
 */
data class Idea(
    val id: String = "",
    val title: String = "",
    val tags: List<String> = emptyList(),
    val summary: String = "",
    val license: String = CreativeCommonsLicense.CC_BY_SA_40.code,
    val detailedDescription: String = "",
    val contactLink: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    /** Returns the resolved CreativeCommonsLicense enum. */
    val licenseEnum: CreativeCommonsLicense
        get() = CreativeCommonsLicense.fromCode(license)
}

/**
 * Represents filter criteria for browsing ideas.
 *
 * @property selectedTags Only show ideas containing ALL these tags (empty = no filter).
 * @property selectedLicense Only show ideas with this license (null = no filter).
 * @property searchQuery Text search across title and summary.
 */
data class IdeaFilter(
    val selectedTags: Set<String> = emptySet(),
    val selectedLicense: CreativeCommonsLicense? = null,
    val searchQuery: String = ""
)
