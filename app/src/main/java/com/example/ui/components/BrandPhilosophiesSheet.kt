package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Engineering
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ScooterBrand
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.pass3Strings

data class BrandPhilosophyEntry(
    val id: String,
    val brandName: String,
    val scooterBrand: ScooterBrand?,
    val originTag: String,
    val motto: String,
    val engineeringDna: String,
    val longevityHabit: String
)

object BrandPhilosophiesCatalog {

    fun entriesFor(language: AppLanguage): List<BrandPhilosophyEntry> = when (language) {
        AppLanguage.FR -> frenchEntries
        AppLanguage.AR -> arabicEntries
        AppLanguage.EN -> englishEntries
    }

    private val frenchEntries = listOf(
        BrandPhilosophyEntry(
            id = "bmw_motorrad",
            brandName = "BMW Motorrad",
            scooterBrand = null,
            originTag = "Allemagne • Ingénierie de précision",
            motto = "Endurance, sécurité active et tolérances serrées",
            engineeringDna = "Châssis rigides, aides électroniques avancées (ABS Pro, ASC/DTC, TFT connecté) et moteurs pensés pour enchaîner de forts kilométrages sur route et voie rapide (C 400 X / GT, CE 04).",
            longevityHabit = "Respectez scrupuleusement les échéances constructeur (vidange + liquide de frein tous les 2 ans, diagnostic électronique) et utilisez uniquement l'huile aux normes exactes."
        ),
        BrandPhilosophyEntry(
            id = "yamaha",
            brandName = "Yamaha",
            scooterBrand = ScooterBrand.YAMAHA,
            originTag = "Japon • Kando & dynamisme",
            motto = "Vivacité, châssis équilibré et agrément de conduite",
            engineeringDna = "Conception centrée sur le ressenti pilote : moteurs Blue Core nerveux à injection EFI, géométrie agile en ville et freinage précis (NMAX 125, XMAX 300, TMAX, Aerox, Neo's).",
            longevityHabit = "Gardez un filtre à air impeccable en ville poussiéreuse, surveillez la courroie et les galets du variateur entre 12 000 et 20 000 km, et vidangez en 10W-40 de qualité (IPONE R4000)."
        ),
        BrandPhilosophyEntry(
            id = "honda",
            brandName = "Honda",
            scooterBrand = ScooterBrand.HONDA,
            originTag = "Japon • Fiabilité & efficience eSP+",
            motto = "Zéro mauvaise surprise, sobriété record et longévité",
            engineeringDna = "Ingénierie conservatrice ultra-éprouvée : moteurs eSP / eSP+ à faibles frottements, grandes roues stables (SH 125i / SH 350i, PCX, Forza, ADV 350) et excellente valeur de revente au Maroc.",
            longevityHabit = "Respectez la viscosité 10W-30 préconisée par Honda (IPONE R4000 RS 10W-30), ne sautez jamais la purge de refroidissement tous les 2–3 ans et vérifiez la pression des pneus chaque semaine."
        ),
        BrandPhilosophyEntry(
            id = "kymco",
            brandName = "KYMCO",
            scooterBrand = ScooterBrand.KYMCO,
            originTag = "Taïwan • Robustesse utilitaire & partenaires Europe",
            motto = "Mécanique simple, endurante et pièces accessibles",
            engineeringDna = "Né de l'héritage technique japonais puis motoriste partenaire pour des géants européens : moteurs 4T éprouvés, cadres solides adaptés aux chaussées variées et réseau officiel Culture Moto au Maroc (Agility 50, People S 125, Sky Town 125, DTX 300/360).",
            longevityHabit = "Sur 50cc et 125cc à air, vidangez tous les 2 000–3 000 km avec 10W-40 (IPONE R4000 Scoot), changez l'huile de transmission 80W-90 (IPONE Transcoot) tous les 5 000 km et nettoyez la crépine."
        ),
        BrandPhilosophyEntry(
            id = "sym",
            brandName = "SYM",
            scooterBrand = ScooterBrand.SYM,
            originTag = "Taïwan • Rapport équipement/fiabilité",
            motto = "Praticité quotidienne, garanties solides et entretien économique",
            engineeringDna = "Scooters conçus pour le quotidien intensif : grandes roues 16\" (Symphony S / ST), réservoirs généreux (X'Pro 9 L), traitements cylindre céramique sur plusieurs blocs et réseau SYM Maroc avec garanties longues (4 ans / 30 000 km en 50cc, 5 ans / 100 000 km en 125cc+).",
            longevityHabit = "Faites un rodage doux sur les 300–1 000 premiers km, vérifiez le jeu aux soupapes (0,08–0,12 mm à froid sur 50cc) dès 5 000 km et remplacez le filtre à air régulièrement en zone urbaine."
        )
    )

    private val arabicEntries = listOf(
        BrandPhilosophyEntry(
            id = "bmw_motorrad",
            brandName = "BMW Motorrad",
            scooterBrand = null,
            originTag = "ألمانيا • هندسة الدقة العالية",
            motto = "المتانة والأمان النشط ودقة التصنيع",
            engineeringDna = "هياكل صلبة وأنظمة أمان إلكترونية متقدمة (ABS Pro وASC/DTC وشاشات TFT) ومحركات مصممة لقطع مسافات طويلة بثبات على الطرق السريعة (C 400 X / GT وCE 04).",
            longevityHabit = "احترم مواعيد الصيانة بدقة (الزيت وسائل الفرامل كل سنتين والفحص الإلكتروني) واستعمل فقط الزيوت المطابقة لمواصفات المصنّع."
        ),
        BrandPhilosophyEntry(
            id = "yamaha",
            brandName = "Yamaha",
            scooterBrand = ScooterBrand.YAMAHA,
            originTag = "اليابان • الديناميكية ومتعة القيادة",
            motto = "رشاقة وتوازن في الهيكل واستجابة سريعة",
            engineeringDna = "هندسة تركز على إحساس السائق: محركات Blue Core بحقن EFI، ثبات عالٍ داخل المدينة وفرامل دقيقة (NMAX 125 وXMAX 300 وTMAX وAerox وNeo's).",
            longevityHabit = "حافظ على نظافة فلتر الهواء في المدن كثيرة الغبار، وراقب الحزام والبكرات بين 12,000 و20,000 كم، واستعمل زيت 10W-40 عالي الجودة (IPONE R4000)."
        ),
        BrandPhilosophyEntry(
            id = "honda",
            brandName = "Honda",
            scooterBrand = ScooterBrand.HONDA,
            originTag = "اليابان • الموثوقية وكفاءة eSP+",
            motto = "اعتمادية قصوى واستهلاك اقتصادي وعمر طويل",
            engineeringDna = "تصميم محافظ ومجرّب لسنوات: محركات eSP / eSP+ منخفضة الاحتكاك، عجلات كبيرة مستقرة (SH 125i / SH 350i وPCX وForza وADV 350) وقيمة إعادة بيع ممتازة في المغرب.",
            longevityHabit = "التزم بلزوجة 10W-30 الموصى بها من Honda (IPONE R4000 RS 10W-30)، وجدد سائل التبريد كل 2–3 سنوات، وافحص ضغط الإطارات أسبوعياً."
        ),
        BrandPhilosophyEntry(
            id = "kymco",
            brandName = "KYMCO",
            scooterBrand = ScooterBrand.KYMCO,
            originTag = "تايوان • المتانة العملية والشراكات الأوروبية",
            motto = "ميكانيك بسيط وقوي وقطع غيار متوفرة",
            engineeringDna = "تأسست على الخبرة اليابانية وأصبحت شريكاً هندسياً لعلامات أوروبية كبرى: محركات 4T صلبة تتحمل الطرق اليومية وشبكة Culture Moto الرسمية في المغرب (Agility 50 وPeople S 125 وSky Town 125 وDTX 300/360).",
            longevityHabit = "في طرازات 50cc و125cc بتبريد هوائي، بدّل الزيت كل 2,000–3,000 كم (IPONE R4000 Scoot 10W-40)، وجدّد زيت التروس 80W-90 (IPONE Transcoot) كل 5,000 كم مع تنظيف المصفاة."
        ),
        BrandPhilosophyEntry(
            id = "sym",
            brandName = "SYM",
            scooterBrand = ScooterBrand.SYM,
            originTag = "تايوان • التوازن بين التجهيز والموثوقية",
            motto = "عملية يومية وضمان قوي وصيانة اقتصادية",
            engineeringDna = "سكوترات مصممة للاستخدام اليومي المكثف: عجلات 16 بوصة مريحة (Symphony S / ST)، خزانات كبيرة (X'Pro 9 لتر)، وطلاء أسطوانة سيراميكي مع شبكة SYM المغرب وضمان يصل إلى 4 سنوات/30,000 كم لـ 50cc و5 سنوات/100,000 كم لـ 125cc+.",
            longevityHabit = "التزم بتليين لطيف في أول 300–1,000 كم، وافحص خلوص الصمامات (0.08–0.12 ملم على البارد في 50cc) عند 5,000 كم، وبدّل فلتر الهواء بانتظام."
        )
    )

    private val englishEntries = listOf(
        BrandPhilosophyEntry(
            id = "bmw_motorrad",
            brandName = "BMW Motorrad",
            scooterBrand = null,
            originTag = "Germany • Precision Engineering",
            motto = "Endurance, active safety, and tight tolerances",
            engineeringDna = "Rigid chassis, advanced rider aids (ABS Pro, ASC/DTC, connected TFT), and powertrains built to cover high highway mileage comfortably (C 400 X / GT, CE 04).",
            longevityHabit = "Follow factory intervals strictly (oil + brake fluid every 2 years, electronic diagnostics) and stick exclusively to exact OEM fluid specifications."
        ),
        BrandPhilosophyEntry(
            id = "yamaha",
            brandName = "Yamaha",
            scooterBrand = ScooterBrand.YAMAHA,
            originTag = "Japan • Kando & Dynamic Handling",
            motto = "Sharp response, balanced chassis, and rider engagement",
            engineeringDna = "Rider-focused geometry paired with brisk Blue Core EFI engines, nimble city agility, and confident braking (NMAX 125, XMAX 300, TMAX, Aerox, Neo's).",
            longevityHabit = "Keep the air filter spotless in dusty urban traffic, service CVT belt & rollers every 12,000–20,000 km, and run quality 10W-40 oil (IPONE R4000)."
        ),
        BrandPhilosophyEntry(
            id = "honda",
            brandName = "Honda",
            scooterBrand = ScooterBrand.HONDA,
            originTag = "Japan • Reliability & eSP+ Efficiency",
            motto = "Zero surprises, benchmark fuel economy, and longevity",
            engineeringDna = "Ultra-proven low-friction eSP / eSP+ engines, stable big-wheel handling (SH 125i / SH 350i, PCX, Forza, ADV 350), and class-leading resale value across Morocco.",
            longevityHabit = "Stick to Honda's 10W-30 oil spec (IPONE R4000 RS 10W-30), flush coolant every 2–3 years, and check tire pressure weekly."
        ),
        BrandPhilosophyEntry(
            id = "kymco",
            brandName = "KYMCO",
            scooterBrand = ScooterBrand.KYMCO,
            originTag = "Taiwan • Utility Toughness & OEM Heritage",
            motto = "Straightforward mechanics, durability, and accessible parts",
            engineeringDna = "Rooted in Japanese manufacturing discipline and trusted as an OEM powertrain partner for European brands: tough 4-stroke engines, durable frames, and nationwide Culture Moto support in Morocco (Agility 50, People S 125, Sky Town 125, DTX 300/360).",
            longevityHabit = "On air-cooled 50cc–125cc models, change engine oil every 2,000–3,000 km (IPONE R4000 Scoot 10W-40), refresh final-drive gear oil (IPONE Transcoot 80W-90) every 5,000 km, and clean the oil strainer."
        ),
        BrandPhilosophyEntry(
            id = "sym",
            brandName = "SYM",
            scooterBrand = ScooterBrand.SYM,
            originTag = "Taiwan • Everyday Value & Practicality",
            motto = "Daily utility, generous equipment, and low running cost",
            engineeringDna = "Engineered for heavy daily commuting: 16\" big-wheel stability (Symphony S / ST), large tanks (X'Pro 9 L), ceramic-coated cylinders on key blocks, and strong SYM Maroc warranties (4 yr / 30,000 km on 50cc; 5 yr / 100,000 km on 125cc+).",
            longevityHabit = "Break the engine in gently over the first 300–1,000 km, check cold valve clearance (0.08–0.12 mm on 50cc) around 5,000 km, and replace the air filter regularly in dusty traffic."
        )
    )
}

@Composable
fun BrandPhilosophiesBannerCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p3 = pass3Strings
    ScooterCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("care_brand_philosophies_card"),
        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.42f),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.tertiary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoStories,
                    contentDescription = p3.brandPhilCardTitle,
                    tint = MaterialTheme.colorScheme.onTertiary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = p3.brandPhilCardTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = p3.brandPhilCardSub,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = p3.brandPhilOpenBtn,
                tint = MaterialTheme.colorScheme.tertiary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrandPhilosophiesSheet(
    onDismiss: () -> Unit
) {
    val language = LocalAppStrings.current.language
    val p3 = pass3Strings
    val entries = BrandPhilosophiesCatalog.entriesFor(language)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.testTag("brand_philosophies_sheet")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.tertiaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Engineering,
                                contentDescription = p3.brandPhilSheetTitle,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Text(
                            text = p3.brandPhilSheetTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = p3.brandPhilSheetIntro,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(entries, key = { it.id }) { entry ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("brand_philosophy_card_${entry.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (entry.scooterBrand != null) {
                                BrandLogoMark(
                                    brand = entry.scooterBrand,
                                    size = 40.dp,
                                    circular = false
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "BMW",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.brandName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = entry.originTag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = entry.motto,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = p3.brandPhilKeyStrengthLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = entry.engineeringDna,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Verified,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(16.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = p3.brandPhilRiderHabitLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = entry.longevityHabit,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(4.dp)) }
        }
    }
}
