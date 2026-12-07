package com.siti.cosmos.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.siti.cosmos.Planet3D
import com.siti.cosmos.R
import com.siti.cosmos.data.model.SolarBody
import com.siti.cosmos.planetColors
import com.siti.cosmos.ui.theme.*
import com.siti.cosmos.ui.viewmodel.PlanetViewModel
import kotlin.math.pow

// ── Detail tabs (Orrery-style) ─────────────────────────────────────────────────
private enum class PlanetTab { DISCOVER, ORBIT, SCIENCE }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
fun PlanetDetailScreen(
    planetName: String,
    onBack: () -> Unit
) {
    val planet   = allPlanets.find { it.nameEn.equals(planetName, ignoreCase = true) }
                   ?: allPlanets.first()
    val colors3d = planetColors(planet.imageRes)

    // Solar system live data
    val planetVm: PlanetViewModel = viewModel()
    val solarState by planetVm.state.collectAsStateWithLifecycle()
    LaunchedEffect(planetName) { planetVm.load(planetName) }

    var activeTab by remember { mutableStateOf(PlanetTab.DISCOVER) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = Dimens.space6xl)
        ) {

            // ── 3D Planet Hero ─────────────────────────────────────────────────
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    colors3d.ring.copy(alpha = 0.22f),
                                    colors3d.ring.copy(alpha = 0.08f),
                                    MaterialTheme.colorScheme.background
                                ),
                                radius = 850f
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Planet3D(
                        baseColor  = colors3d.base,
                        darkColor  = colors3d.dark,
                        lightColor = colors3d.light,
                        ringColor  = colors3d.ring,
                        size       = 240.dp
                    )

                    // 3D hint
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = Dimens.spaceSm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Dimens.spaceXxs)
                    ) {
                        Icon(
                            Icons.Outlined.TouchApp,
                            contentDescription = null,
                            tint     = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.4f),
                            modifier = Modifier.size(Dimens.iconSm)
                        )
                        Text(
                            text  = stringResource(R.string.planet_3d_hint),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.4f)
                        )
                    }
                }
            }

            // ── Planet name + type ─────────────────────────────────────────────
            item {
                Column(
                    modifier = Modifier.padding(
                        horizontal = Dimens.screenPadding,
                        vertical   = Dimens.spaceXs
                    )
                ) {
                    // Type overline
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Dimens.spaceSm)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(colors3d.base)
                        )
                        Text(
                            text  = stringResource(planet.typeRes).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors3d.base,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                    }
                    Spacer(Modifier.height(Dimens.spaceXs))
                    Text(
                        text  = stringResource(planet.nameRes),
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            // ── Orrery-style tab bar ───────────────────────────────────────────
            item {
                OrreryTabBar(
                    activeTab = activeTab,
                    onTabSelected = { activeTab = it },
                    accentColor   = colors3d.base,
                    modifier = Modifier.padding(
                        horizontal = Dimens.screenPadding,
                        vertical   = Dimens.spaceSm
                    )
                )
                HorizontalDivider(
                    color     = MaterialTheme.colorScheme.outlineVariant,
                    thickness = 0.5.dp,
                    modifier  = Modifier.padding(horizontal = Dimens.screenPadding)
                )
                Spacer(Modifier.height(Dimens.spaceMd))
            }

            // ── Tab content ────────────────────────────────────────────────────
            item {
                AnimatedContent(
                    targetState  = activeTab,
                    transitionSpec = {
                        fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                    },
                    label = "tab_content"
                ) { tab ->
                    when (tab) {
                        PlanetTab.DISCOVER -> DiscoverTab(
                            planet     = planet,
                            solarBody  = solarState.body,
                            isLoading  = solarState.isLoading,
                            accentColor = colors3d.base
                        )
                        PlanetTab.ORBIT -> OrbitTab(
                            planet    = planet,
                            solarBody = solarState.body,
                            isLoading = solarState.isLoading,
                            accentColor = colors3d.base
                        )
                        PlanetTab.SCIENCE -> ScienceTab(
                            planet    = planet,
                            solarBody = solarState.body,
                            isLoading = solarState.isLoading,
                            accentColor = colors3d.base
                        )
                    }
                }
            }
        }

        // ── Overlay back button ────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(Dimens.spaceMd)
                .size(Dimens.touchTarget)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.35f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication        = null,
                    onClick           = onBack
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector        = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.action_back),
                tint               = White,
                modifier           = Modifier.size(Dimens.iconMd)
            )
        }
    }
}

// ── Tab bar ───────────────────────────────────────────────────────────────────
@Composable
private fun OrreryTabBar(
    activeTab: PlanetTab,
    onTabSelected: (PlanetTab) -> Unit,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val tabs = listOf(
        PlanetTab.DISCOVER to stringResource(R.string.planet_tab_discover),
        PlanetTab.ORBIT    to stringResource(R.string.planet_tab_orbit),
        PlanetTab.SCIENCE  to stringResource(R.string.planet_tab_science),
    )
    Row(
        modifier              = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Dimens.spaceXl)
    ) {
        tabs.forEach { (tab, label) ->
            val isActive = activeTab == tab
            Column(
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication        = null,
                    onClick           = { onTabSelected(tab) }
                ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text      = label,
                    style     = MaterialTheme.typography.labelLarge,
                    color     = if (isActive) MaterialTheme.colorScheme.onBackground
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(0.5f),
                    fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal
                )
                Spacer(Modifier.height(Dimens.spaceXs))
                AnimatedVisibility(visible = isActive) {
                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .height(2.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(accentColor)
                    )
                }
                if (!isActive) Spacer(Modifier.height(2.dp))
            }
        }
    }
}

// ── DISCOVER tab ──────────────────────────────────────────────────────────────
@Composable
private fun DiscoverTab(
    planet: PlanetInfo,
    solarBody: SolarBody?,
    isLoading: Boolean,
    accentColor: Color
) {
    Column(
        modifier = Modifier.padding(horizontal = Dimens.screenPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.spaceLg)
    ) {
        // Description
        Text(
            text      = stringResource(planet.descriptionRes),
            style     = MaterialTheme.typography.bodyMedium,
            color     = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 24.sp
        )

        // Key stats grid: Diameter, Rotation, Distance, Moons
        val moonCount = if (isLoading) "—"
            else solarBody?.moons?.size?.toString() ?: "—"
        val gravity   = if (isLoading) "—"
            else solarBody?.gravity?.let { "%.1f m/s²".format(it) } ?: "—"

        val stats = listOf(
            Triple(Icons.Outlined.Circle,          stringResource(R.string.diameter),          stringResource(planet.diameterRes)),
            Triple(Icons.Outlined.Refresh,         stringResource(R.string.rotation),          stringResource(planet.rotationRes)),
            Triple(Icons.Outlined.SocialDistance,  stringResource(R.string.distance_from_sun), stringResource(planet.distanceRes)),
            Triple(Icons.Outlined.Satellite,       stringResource(R.string.planet_moons_label),moonCount),
        )

        Column(verticalArrangement = Arrangement.spacedBy(Dimens.itemSpacing)) {
            stats.chunked(2).forEach { row ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Dimens.itemSpacing)
                ) {
                    row.forEach { (icon, label, value) ->
                        PlanetStatCard(
                            icon     = icon,
                            label    = label,
                            value    = value,
                            accent   = accentColor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }

        // Fun fact
        FunFactCard(
            fact       = stringResource(planet.factRes),
            accent     = accentColor
        )
    }
}

// ── ORBIT tab ─────────────────────────────────────────────────────────────────
@Composable
private fun OrbitTab(
    planet: PlanetInfo,
    solarBody: SolarBody?,
    isLoading: Boolean,
    accentColor: Color
) {
    Column(
        modifier = Modifier.padding(horizontal = Dimens.screenPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.spaceLg)
    ) {
        if (isLoading) {
            repeat(4) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .clip(RoundedCornerShape(Dimens.radiusMd))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            }
        } else if (solarBody != null) {
            val orbitItems = buildList {
                add(Triple(Icons.Outlined.Route,          stringResource(R.string.orbit_semi_major), formatKm(solarBody.semimajorAxisKm.toDouble())))
                add(Triple(Icons.Outlined.Timeline,       stringResource(R.string.orbit_period),     "%.2f ${stringResource(R.string.earth_days)}".format(solarBody.sideralOrbitDays)))
                add(Triple(Icons.Outlined.TrendingUp,     stringResource(R.string.orbit_eccentricity), "%.4f".format(solarBody.eccentricity)))
                add(Triple(Icons.Outlined.Straighten,     stringResource(R.string.orbit_inclination), "%.2f°".format(solarBody.inclination)))
                if (solarBody.perihelionKm > 0)
                    add(Triple(Icons.Outlined.NearMe,     stringResource(R.string.orbit_perihelion),  formatKm(solarBody.perihelionKm.toDouble())))
                if (solarBody.aphelionKm > 0)
                    add(Triple(Icons.Outlined.NearMeDisabled, stringResource(R.string.orbit_aphelion), formatKm(solarBody.aphelionKm.toDouble())))
            }
            orbitItems.forEach { (icon, label, value) ->
                OrbitDataRow(icon = icon, label = label, value = value, accentColor = accentColor)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp)
            }
        } else {
            // Fallback to static data
            val staticOrbit = listOf(
                Triple(Icons.Outlined.Route,  stringResource(R.string.distance_from_sun), stringResource(planet.distanceRes)),
                Triple(Icons.Outlined.Timeline, stringResource(R.string.revolution), stringResource(planet.revolutionRes)),
            )
            staticOrbit.forEach { (icon, label, value) ->
                OrbitDataRow(icon = icon, label = label, value = value, accentColor = accentColor)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp)
            }
        }
    }
}

// ── SCIENCE tab ───────────────────────────────────────────────────────────────
@Composable
private fun ScienceTab(
    planet: PlanetInfo,
    solarBody: SolarBody?,
    isLoading: Boolean,
    accentColor: Color
) {
    Column(
        modifier = Modifier.padding(horizontal = Dimens.screenPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.spaceLg)
    ) {
        if (isLoading) {
            repeat(5) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .clip(RoundedCornerShape(Dimens.radiusMd))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            }
        } else if (solarBody != null) {
            val scienceItems = buildList {
                if (solarBody.gravity > 0)
                    add(Triple(Icons.Outlined.FitnessCenter,  stringResource(R.string.science_gravity),          "%.2f m/s²".format(solarBody.gravity)))
                if (solarBody.escapeVelocity > 0)
                    add(Triple(Icons.Outlined.RocketLaunch,   stringResource(R.string.science_escape_velocity),  "%.0f m/s".format(solarBody.escapeVelocity)))
                if (solarBody.density > 0)
                    add(Triple(Icons.Outlined.Scale,          stringResource(R.string.science_density),          "%.2f g/cm³".format(solarBody.density)))
                if (solarBody.mass != null)
                    add(Triple(Icons.Outlined.Dataset,        stringResource(R.string.science_mass),             formatMass(solarBody.mass!!.value, solarBody.mass!!.exponent)))
                if (solarBody.meanRadiusKm > 0)
                    add(Triple(Icons.Outlined.Circle,         stringResource(R.string.science_mean_radius),      "%.0f km".format(solarBody.meanRadiusKm)))
                if (solarBody.axialTiltDegrees > 0)
                    add(Triple(Icons.Outlined.RotateRight,    stringResource(R.string.science_axial_tilt),       "%.1f°".format(solarBody.axialTiltDegrees)))
                if (solarBody.avgTempKelvin > 0)
                    add(Triple(Icons.Outlined.Thermostat,     stringResource(R.string.science_avg_temp),         "${solarBody.avgTempKelvin} K"))
                if (solarBody.discoveredBy.isNotBlank())
                    add(Triple(Icons.Outlined.Person,         stringResource(R.string.science_discovered_by),    solarBody.discoveredBy))
                if (solarBody.discoveryDate.isNotBlank())
                    add(Triple(Icons.Outlined.CalendarToday,  stringResource(R.string.science_discovery_date),   solarBody.discoveryDate))
            }

            if (scienceItems.isEmpty()) {
                Text(
                    text      = stringResource(R.string.science_data_unavailable),
                    style     = MaterialTheme.typography.bodyMedium,
                    color     = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier  = Modifier.fillMaxWidth().padding(vertical = Dimens.space3xl)
                )
            } else {
                scienceItems.forEach { (icon, label, value) ->
                    OrbitDataRow(icon = icon, label = label, value = value, accentColor = accentColor)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp)
                }
            }
        } else {
            Text(
                text      = stringResource(R.string.science_data_unavailable),
                style     = MaterialTheme.typography.bodyMedium,
                color     = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier  = Modifier.fillMaxWidth().padding(vertical = Dimens.space3xl)
            )
        }
    }
}

// ── Shared sub-composables ────────────────────────────────────────────────────

@Composable
private fun OrbitDataRow(
    icon: ImageVector,
    label: String,
    value: String,
    accentColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Dimens.spaceMd),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.spaceMd)
    ) {
        Icon(
            imageVector        = icon,
            contentDescription = null,
            tint               = accentColor,
            modifier           = Modifier.size(Dimens.iconSm)
        )
        Text(
            text     = label,
            style    = MaterialTheme.typography.bodyMedium,
            color    = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text      = value,
            style     = MaterialTheme.typography.labelLarge,
            color     = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
            textAlign  = TextAlign.End
        )
    }
}

@Composable
fun PlanetStatCard(
    icon: ImageVector = Icons.Outlined.Info,
    label: String,
    value: String,
    accent: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(Dimens.radiusMd))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(Dimens.spaceLg)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(Dimens.radiusSm))
                .background(accent.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector        = icon,
                contentDescription = null,
                tint               = accent,
                modifier           = Modifier.size(Dimens.iconSm)
            )
        }
        Spacer(Modifier.height(Dimens.spaceSm))
        Text(
            text  = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(Dimens.spaceXxs))
        Text(
            text      = value,
            style     = MaterialTheme.typography.labelLarge,
            color     = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun FunFactCard(fact: String, accent: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.radiusXl))
            .background(Brush.linearGradient(
                listOf(accent.copy(alpha = 0.18f), accent.copy(alpha = 0.08f))
            ))
            .padding(Dimens.spaceXl)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.spaceSm)
            ) {
                Icon(
                    Icons.Outlined.Lightbulb,
                    contentDescription = null,
                    tint     = accent,
                    modifier = Modifier.size(Dimens.iconMd)
                )
                Text(
                    text      = stringResource(R.string.did_you_know),
                    style     = MaterialTheme.typography.titleSmall,
                    color     = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(Dimens.spaceMd))
            Text(
                text      = fact,
                style     = MaterialTheme.typography.bodyMedium,
                color     = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 22.sp
            )
        }
    }
}

// ── Formatters ────────────────────────────────────────────────────────────────

private fun formatKm(km: Double): String = when {
    km >= 1_000_000_000 -> "%.2f billion km".format(km / 1_000_000_000)
    km >= 1_000_000     -> "%.2f million km".format(km / 1_000_000)
    km >= 1_000         -> "%.1f thousand km".format(km / 1_000)
    else                -> "%.0f km".format(km)
}

private fun formatMass(value: Double, exponent: Int): String =
    "%.2f × 10^%d kg".format(value, exponent)
