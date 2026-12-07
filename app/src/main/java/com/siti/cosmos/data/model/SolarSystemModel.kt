package com.siti.cosmos.data.model

import com.google.gson.annotations.SerializedName

/** Response from api.le-systeme-solaire.net/rest/bodies/{id} */
data class SolarBody(
    @SerializedName("id")                 val id: String               = "",
    @SerializedName("englishName")        val englishName: String      = "",
    @SerializedName("isPlanet")           val isPlanet: Boolean        = false,
    @SerializedName("moons")             val moons: List<MoonRef>?    = null,
    @SerializedName("semimajorAxis")      val semimajorAxisKm: Long    = 0,   // km from Sun
    @SerializedName("perihelion")         val perihelionKm: Long       = 0,
    @SerializedName("aphelion")           val aphelionKm: Long         = 0,
    @SerializedName("eccentricity")       val eccentricity: Double     = 0.0,
    @SerializedName("inclination")        val inclination: Double      = 0.0, // degrees
    @SerializedName("mass")              val mass: SolarMass?         = null,
    @SerializedName("vol")               val volume: SolarVolume?     = null,
    @SerializedName("density")           val density: Double          = 0.0, // g/cm³
    @SerializedName("gravity")           val gravity: Double          = 0.0, // m/s²
    @SerializedName("escape")            val escapeVelocity: Double   = 0.0, // m/s
    @SerializedName("meanRadius")        val meanRadiusKm: Double     = 0.0,
    @SerializedName("equaRadius")        val equatorialRadiusKm: Double = 0.0,
    @SerializedName("flattening")        val flattening: Double       = 0.0,
    @SerializedName("dimension")         val dimension: String        = "",
    @SerializedName("sideralOrbit")      val sideralOrbitDays: Double = 0.0, // days
    @SerializedName("sideralRotation")   val sideralRotationHours: Double = 0.0, // hours
    @SerializedName("aroundPlanet")      val aroundPlanet: AroundRef? = null,
    @SerializedName("discoveredBy")      val discoveredBy: String     = "",
    @SerializedName("discoveryDate")     val discoveryDate: String    = "",
    @SerializedName("alternativeName")   val alternativeName: String  = "",
    @SerializedName("axialTilt")         val axialTiltDegrees: Double = 0.0,
    @SerializedName("avgTemp")           val avgTempKelvin: Int       = 0,
    @SerializedName("bodyType")          val bodyType: String         = ""
)

data class SolarMass(
    @SerializedName("massValue")    val value: Double = 0.0,
    @SerializedName("massExponent") val exponent: Int = 0
)

data class SolarVolume(
    @SerializedName("volValue")    val value: Double = 0.0,
    @SerializedName("volExponent") val exponent: Int = 0
)

data class MoonRef(
    @SerializedName("moon") val name: String = "",
    @SerializedName("rel")  val url: String  = ""
)

data class AroundRef(
    @SerializedName("planet") val name: String = "",
    @SerializedName("rel")    val url: String  = ""
)

/** Map from our English planet names to Solar System API IDs */
val PLANET_API_IDS = mapOf(
    "Mercury" to "mercure",
    "Venus"   to "venus",
    "Earth"   to "terre",
    "Mars"    to "mars",
    "Jupiter" to "jupiter",
    "Saturn"  to "saturne",
    "Uranus"  to "uranus",
    "Neptune" to "neptune"
)
