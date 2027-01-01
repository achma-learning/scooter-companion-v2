package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.catalog.ScooterBrand
import com.example.ui.theme.BrandHondaAccent
import com.example.ui.theme.BrandHondaBg
import com.example.ui.theme.BrandKymcoAccent
import com.example.ui.theme.BrandKymcoBg
import com.example.ui.theme.BrandSymAccent
import com.example.ui.theme.BrandSymBg
import com.example.ui.theme.BrandYamahaAccent
import com.example.ui.theme.BrandYamahaBg
import com.example.ui.theme.BrandCfmotoAccent
import com.example.ui.theme.BrandCfmotoBg
import com.example.ui.theme.BrandTailgAccent
import com.example.ui.theme.BrandTailgBg
import com.example.ui.theme.BrandYadeaAccent
import com.example.ui.theme.BrandYadeaBg
import com.example.ui.theme.BrandZontesAccent
import com.example.ui.theme.BrandZontesBg

data class BrandPalette(
    val primary: Color,
    val accent: Color
)

fun brandPalette(brand: ScooterBrand): BrandPalette = when (brand) {
    ScooterBrand.KYMCO -> BrandPalette(BrandKymcoBg, BrandKymcoAccent)
    ScooterBrand.SYM -> BrandPalette(BrandSymBg, BrandSymAccent)
    ScooterBrand.HONDA -> BrandPalette(BrandHondaBg, BrandHondaAccent)
    ScooterBrand.YAMAHA -> BrandPalette(BrandYamahaBg, BrandYamahaAccent)
    ScooterBrand.CFMOTO -> BrandPalette(BrandCfmotoBg, BrandCfmotoAccent)
    ScooterBrand.ZONTES -> BrandPalette(BrandZontesBg, BrandZontesAccent)
    ScooterBrand.YADEA -> BrandPalette(BrandYadeaBg, BrandYadeaAccent)
    ScooterBrand.TAILG -> BrandPalette(BrandTailgBg, BrandTailgAccent)
}

private fun ScooterBrand.usesLightRasterBadge(): Boolean = when (this) {
    ScooterBrand.KYMCO,
    ScooterBrand.SYM,
    ScooterBrand.HONDA,
    ScooterBrand.YAMAHA -> true
    ScooterBrand.CFMOTO,
    ScooterBrand.ZONTES,
    ScooterBrand.YADEA,
    ScooterBrand.TAILG -> false
}

/**
 * Reusable scooter manufacturer emblem. Official full-color PNG logos (Kymco, SYM, Honda, Yamaha)
 * sit on a crisp white tile for contrast across light and dark themes; vector emblems (Zontes) use
 * the brand gradient tile. Falls back to a stylized monogram if no drawable is supplied.
 */
@Composable
fun BrandLogoMark(
    brand: ScooterBrand,
    size: Dp = 32.dp,
    circular: Boolean = true,
    modifier: Modifier = Modifier
) {
    val palette = brandPalette(brand)
    val shape = if (circular) CircleShape else RoundedCornerShape(size * 0.28f)
    val logoRes = brand.logoRes
    val useLightRaster = logoRes != null && brand.usesLightRasterBadge()

    val boxModifier = if (useLightRaster) {
        modifier
            .size(size)
            .clip(shape)
            .background(Color.White)
            .border(
                width = 1.dp,
                color = palette.accent.copy(alpha = 0.35f),
                shape = shape
            )
    } else {
        modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(palette.primary, palette.primary.copy(alpha = 0.85f))
                )
            )
            .border(
                width = 1.dp,
                color = palette.accent.copy(alpha = 0.65f),
                shape = shape
            )
    }

    Box(
        modifier = boxModifier,
        contentAlignment = Alignment.Center
    ) {
        when {
            logoRes != null && useLightRaster -> {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(logoRes)
                } else {
                    null
                }
                val iconScale = if (brand == ScooterBrand.SYM || brand == ScooterBrand.YAMAHA) {
                    0.92f
                } else {
                    0.88f
                }
                AsyncImage(
                    model = logoRes,
                    contentDescription = "${brand.displayName} logo",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(size * iconScale)
                )
            }
            logoRes != null -> {
                val vectorScale = when (brand) {
                    ScooterBrand.YADEA -> 1.0f
                    ScooterBrand.CFMOTO -> 0.84f
                    else -> 0.72f
                }
                Image(
                    painter = painterResource(logoRes),
                    contentDescription = "${brand.displayName} logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(size * vectorScale)
                )
            }
            else -> {
                val fontSize = when {
                    brand.monogram.length >= 3 -> (size.value * 0.30f).sp
                    else -> (size.value * 0.44f).sp
                }
                Text(
                    text = brand.monogram,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = fontSize,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Compact brand pill shown in the Home top header when a scooter model is selected.
 */
@Composable
fun BrandHeaderPill(
    brand: ScooterBrand,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val palette = brandPalette(brand)
    val content: @Composable () -> Unit = {
        Row(
            modifier = Modifier.padding(start = 4.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            BrandLogoMark(
                brand = brand,
                size = 24.dp,
                circular = true
            )
            Text(
                text = brand.displayName.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }

    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = palette.primary.copy(alpha = 0.10f),
            border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.45f)),
            modifier = modifier.testTag("home_header_brand_pill")
        ) {
            content()
        }
    } else {
        Surface(
            shape = CircleShape,
            color = palette.primary.copy(alpha = 0.10f),
            border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.45f)),
            modifier = modifier.testTag("home_header_brand_pill")
        ) {
            content()
        }
    }
}

/**
 * Maps an ACAPS Moroccan insurer's short name to its crisp rounded-square vector logo.
 */
fun insurerLogoRes(shortName: String): Int? = when {
    shortName.contains("Sanlam", ignoreCase = true) -> R.drawable.logo_insurer_sanlam
    shortName.contains("Wafa", ignoreCase = true) -> R.drawable.logo_insurer_wafa
    shortName.contains("RMA", ignoreCase = true) -> R.drawable.logo_insurer_rma
    shortName.contains("AXA", ignoreCase = true) -> R.drawable.logo_insurer_axa
    shortName.contains("Atlanta", ignoreCase = true) -> R.drawable.logo_insurer_atlantasanad
    shortName.contains("Allianz", ignoreCase = true) -> R.drawable.logo_insurer_allianz
    shortName.contains("MCMA", ignoreCase = true) -> R.drawable.logo_insurer_mcma
    else -> null
}

/**
 * Stylized vector badge for ACAPS-licensed Moroccan insurance companies.
 */
@Composable
fun InsurerLogoMark(
    shortName: String,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val logoRes = insurerLogoRes(shortName)
    if (logoRes != null) {
        Image(
            painter = painterResource(logoRes),
            contentDescription = "$shortName logo",
            contentScale = ContentScale.Fit,
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(size * 0.25f))
        )
    } else {
        Surface(
            shape = RoundedCornerShape(size * 0.25f),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = modifier.size(size)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = shortName.take(2).uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

/**
 * Maps oil, luggage, helmet, and mobility partner brands to crisp vector badges.
 */
fun partnerBrandLogoRes(brandName: String): Int? = when {
    brandName.contains("IPONE", ignoreCase = true) -> R.drawable.logo_brand_ipone
    brandName.contains("GIVI", ignoreCase = true) -> R.drawable.logo_brand_givi
    brandName.contains("NOLAN", ignoreCase = true) -> R.drawable.logo_brand_nolan
    brandName.contains("LS2", ignoreCase = true) -> R.drawable.logo_brand_ls2
    brandName.contains("YADEA", ignoreCase = true) -> R.drawable.logo_brand_yadea
    brandName.contains("KYMCO", ignoreCase = true) -> R.drawable.logo_kymco
    brandName.contains("SYM", ignoreCase = true) -> R.drawable.logo_sym
    brandName.contains("HONDA", ignoreCase = true) -> R.drawable.logo_honda
    brandName.contains("YAMAHA", ignoreCase = true) -> R.drawable.logo_yamaha
    brandName.contains("CFMOTO", ignoreCase = true) -> R.drawable.logo_cfmoto
    brandName.contains("ZONTES", ignoreCase = true) -> R.drawable.logo_zontes
    else -> null
}

/**
 * Crisp partner/gear/oil brand badge. Handles Kymco/scooter marks with their gradient tile
 * and standalone badges (IPONE, GIVI, Nolan, Yadea) directly.
 */
@Composable
fun PartnerBrandBadge(
    brandName: String,
    size: Dp = 20.dp,
    modifier: Modifier = Modifier
) {
    val scooterBrand = ScooterBrand.entries.firstOrNull {
        brandName.contains(it.displayName, ignoreCase = true)
    }
    if (scooterBrand != null) {
        BrandLogoMark(
            brand = scooterBrand,
            size = size,
            circular = false,
            modifier = modifier
        )
        return
    }
    val logoRes = partnerBrandLogoRes(brandName)
    if (logoRes != null) {
        Image(
            painter = painterResource(logoRes),
            contentDescription = "$brandName logo",
            contentScale = ContentScale.Fit,
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(size * 0.25f))
        )
    }
}
