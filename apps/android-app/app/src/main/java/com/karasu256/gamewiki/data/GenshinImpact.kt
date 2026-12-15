package com.karasu256.gamewiki.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class GenshinElement(val value: String) {
    @SerialName("pyro")
    PYRO("pyro"),

    @SerialName("hydro")
    HYDRO("hydro"),

    @SerialName("dendro")
    DENDRO("dendro"),

    @SerialName("electro")
    ELECTRO("electro"),

    @SerialName("anemo")
    ANEMO("anemo"),

    @SerialName("cryo")
    CRYO("cryo"),

    @SerialName("geo")
    GEO("geo"),
}

@Serializable
enum class GenshinWeaponType(val value: String) {
    @SerialName("sword")
    SWORD("sword"),

    @SerialName("claymore")
    CLAYMORE("claymore"),

    @SerialName("bow")
    BOW("bow"),

    @SerialName("catalyst")
    CATALYST("catalyst"),

    @SerialName("polearm")
    POLEARM("polearm"),
}

@Serializable
enum class GenshinAffiliation(val value: String) {
    @SerialName("mondstadt")
    MONDSTADT("mondstadt"),

    @SerialName("liyue")
    LIYUE("liyue"),

    @SerialName("inazuma")
    INAZUMA("inazuma"),

    @SerialName("sumeru")
    SUMERU("sumeru"),

    @SerialName("fontaine")
    FONTAINE("fontaine"),

    @SerialName("natlan")
    NATLAN("natlan"),

    @SerialName("nod-krai")
    NOD_KRAI("nod-krai"),

    @SerialName("snezhnaya")
    SNEZHNAYA("snezhnaya"),

    @SerialName("other")
    OTHER("other"),
}

data class GenshinImpactFilter(
    val name: String? = null,
    val element: GenshinElement? = null,
    val weaponType: GenshinWeaponType? = null,
    val affiliation: GenshinAffiliation? = null,
)
