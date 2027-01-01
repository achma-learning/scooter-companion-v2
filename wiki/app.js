/* Scooter Companion Wiki — Trilingual Static SPA (FR / AR RTL / EN) */
(() => {
  const I18N = {
    fr: {
      subtitle: "Blueprints CAD • Manuels PDF • Guides Maroc",
      searchPlaceholder: "Rechercher un scooter, manuel PDF, huile IPONE, ville...",
      downloadApk: "⬇ APK Android",
      navPortal: "PORTAIL WIKI",
      navHome: "Accueil & Catalogue",
      navBlueprints: "Galerie Blueprints CAD",
      navManuals: "Manuels Constructeur (PDF)",
      navGuides: "Guides Maroc ≤50cc & <4kW",
      navGear: "Équipement, GIVI & IPONE",
      navDealers: "Points de Vente Maroc",
      navCategories: "CATÉGORIES",
      catAll: "Tous les scooters",
      cat50: "50cc Thermique",
      catEv: "Électrique ≤ 4 kW",
      cat125: "125cc – 200cc",
      catMaxi: "Maxi-Scooters 300+",
      navBrands: "MARQUES",
      openSourceNote: "Projet communautaire open-source • Prêt pour GitHub Pages & GitHub Desktop",
      homeTitle: "Encyclopédie Scooter Companion",
      homeLead: "Plans techniques CAD (blueprints), illustrations dusk, manuels constructeur PDF, fiches techniques Maroc (prix neuf indicatifs en DH) et guides pratiques pour propriétaires de scooters ≤50cc, électriques <4 kW et 125–750cc.",
      kpiScooters: "Scooters catalogués",
      kpiBlueprints: "Blueprints CAD dédiés",
      kpiManuals: "Manuels PDF enregistrés",
      kpiPacks: "Packs offline JSON",
      kpiDealers: "Points de vente Maroc",
      allBrands: "Toutes marques",
      onlyPdf: "Avec PDF local",
      onlyDedicatedCad: "Blueprint CAD dédié",
      blueprintTab: "📐 Blueprint CAD",
      heroTab: "🌆 Hero Illustration",
      dualTab: "⊞ Côte à côte",
      zoomBtn: "🔍 Zoom plein écran",
      specsTitle: "Fiche Technique & Infobox",
      manualsTitle: "Manuels Constructeur & Documents",
      maintTitle: "Plan d'Entretien Constructeur",
      notesTitle: "Notes Techniques & Conseils Maroc",
      viewPdf: "👁 Lire le PDF",
      downloadPdf: "⬇ Télécharger PDF",
      downloadPack: "📦 Pack Offline JSON",
      officialPortal: "🌐 Portail Constructeur Officiel",
      noLocalPdf: "Aucun PDF stocké localement pour ce modèle pour le moment — utilisez le portail officiel ci-dessous ou proposez un PDF via Pull Request GitHub.",
      priceNew: "Prix neuf indicatif Maroc",
      priceEditableNote: "Indicatif showroom (modifiable selon la ville et l'année-modèle)",
      priceTba: "À confirmer en showroom Maroc",
      engine: "Motorisation",
      power: "Puissance / Couple",
      cooling: "Refroidissement",
      fuelOrBat: "Réservoir / Batterie",
      rangeCharge: "Autonomie / Charge",
      tires: "Pneumatiques",
      brakes: "Freinage & Sécurité",
      engineOil: "Huile moteur",
      gearOil: "Huile transmission",
      sparkPlug: "Bougie",
      fuse: "Fusible",
      dimensions: "Dimensions / Poids",
      years: "Années-modèles",
      colTask: "Opération",
      colInterval: "Intervalle",
      colAction: "Action",
      colDetails: "Détails",
      everyKm: "Tous les {km} km",
      everyDays: "Tous les {d} jours",
      manualsPageTitle: "Bibliothèque des Manuels Constructeur (PDF)",
      manualsPageLead: "Tous les manuels d'utilisation et fiches techniques PDF sauvegardés directement dans le dépôt GitHub, prêts à consulter en ligne ou télécharger hors-ligne.",
      blueprintsPageTitle: "Galerie des Plans Techniques (CAD Blueprints)",
      blueprintsPageLead: "Cliquez sur un blueprint pour l'agrandir en plein écran ou ouvrir la fiche complète du scooter.",
      dealersPageTitle: "Points de Vente, Showrooms & SAV au Maroc",
      dealersPageLead: "Réseau vérifié Culture Moto (KYMCO, YADEA, GIVI, IPONE), Mot'Art Casablanca, GMC MOB Casablanca, CFMOTO Maroc et VOGE Maroc.",
      searchDealerPlaceholder: "Filtrer par ville (Casablanca, Marrakech, Rabat...) ou nom...",
      openCultureMotoLive: "🌐 Voir la liste à jour sur culturemoto.ma",
      guidesPageTitle: "Guides Pratiques Maroc — Cyclomoteurs ≤50cc & Électriques <4 kW",
      guidesPageLead: "Réglementation NARSA & Permis AM, assurance cyclomoteur, rodage 50cc, entretien poussière urbaine, calcul coût ONEE électrique et philosophies constructeurs.",
      gearPageTitle: "Équipements Moto, Top-Cases GIVI, Casques Nolan & Huiles IPONE",
      gearPageLead: "Sélection vérifiée au Maroc (Culture Moto) : top-cases 30L / 33L (sweet spot) / 36L, casques Jet Nolan, blouson CE, pneus Michelin City Grip 2 et lubrifiants IPONE.",
    },
    ar: {
      subtitle: "مخططات CAD • كتيبات الصانع PDF • أدلة المغرب",
      searchPlaceholder: "ابحث عن سكوتر، كتيب PDF، زيت IPONE، مدينة...",
      downloadApk: "⬇ تطبيق أندرويد APK",
      navPortal: "بوابة الويكي",
      navHome: "الرئيسية والكتالوج",
      navBlueprints: "معرض مخططات CAD",
      navManuals: "كتيبات الصانع (PDF)",
      navGuides: "أدلة المغرب ≤50cc و <4kW",
      navGear: "التجهيزات و GIVI و IPONE",
      navDealers: "نقاط البيع بالمغرب",
      navCategories: "الفئات",
      catAll: "جميع السكوترات",
      cat50: "50cc بنزين",
      catEv: "كهربائي ≤ 4 kW",
      cat125: "125cc – 200cc",
      catMaxi: "ماكسي سكوتر +300",
      navBrands: "العلامات التجارية",
      openSourceNote: "مشروع مجتمعي مفتوح المصدر • جاهز للنشر عبر GitHub Pages و GitHub Desktop",
      homeTitle: "موسوعة Scooter Companion التقنية",
      homeLead: "مخططات تقنية CAD (Blueprints)، صور احترافية، كتيبات الصانع بصيغة PDF، أسعار الجديد التقديرية بالمغرب بالدرهم، وأدلة عملية لملاك سكوترات ≤50cc والكهربائية <4 kW و 125–750cc.",
      kpiScooters: "سكوتر في الموسوعة",
      kpiBlueprints: "مخطط CAD مخصص",
      kpiManuals: "كتيب PDF محفوظ",
      kpiPacks: "حزم أوفلاين JSON",
      kpiDealers: "نقطة بيع بالمغرب",
      allBrands: "كل العلامات",
      onlyPdf: "مع كتيب PDF محلي",
      onlyDedicatedCad: "مخطط CAD مخصص",
      blueprintTab: "📐 مخطط CAD",
      heroTab: "🌆 صورة الهيرو",
      dualTab: "⊞ جنباً إلى جنب",
      zoomBtn: "🔍 تكبير ملء الشاشة",
      specsTitle: "البطاقة التقنية",
      manualsTitle: "كتيبات الصانع والوثائق",
      maintTitle: "جدول الصيانة الموصى به من الصانع",
      notesTitle: "ملاحظات تقنية ونصائح للمغرب",
      viewPdf: "👁 عرض PDF",
      downloadPdf: "⬇ تحميل PDF",
      downloadPack: "📦 حزمة الأوفلاين JSON",
      officialPortal: "🌐 البوابة الرسمية للصانع",
      noLocalPdf: "لا يوجد ملف PDF محلي لهذا الطراز حالياً — استعمل البوابة الرسمية أسفله أو ساهم بملف PDF عبر GitHub.",
      priceNew: "السعر التقديري للجديد بالمغرب",
      priceEditableNote: "سعر تقديري بالمعارض (قابل للتعديل حسب المدينة وسنة الموديل)",
      priceTba: "يُؤكد لدى المعرض بالمغرب",
      engine: "المحرك",
      power: "القوة / العزم",
      cooling: "التبريد",
      fuelOrBat: "الخزان / البطارية",
      rangeCharge: "المدى / الشحن",
      tires: "الإطارات",
      brakes: "الفرامل والسلامة",
      engineOil: "زيت المحرك",
      gearOil: "زيت نقل الحركة",
      sparkPlug: "شمعة الإشعال",
      fuse: "المصهر (الفيوز)",
      dimensions: "الأبعاد / الوزن",
      years: "سنوات الموديل",
      colTask: "العملية",
      colInterval: "الدورية",
      colAction: "الإجراء",
      colDetails: "التفاصيل",
      everyKm: "كل {km} كم",
      everyDays: "كل {d} يوماً",
      manualsPageTitle: "مكتبة كتيبات الصانع (PDF)",
      manualsPageLead: "جميع كتيبات المالك والبطاقات التقنية المحفوظة مباشرة داخل مستودع GitHub للقراءة أو التحميل بدون إنترنت.",
      blueprintsPageTitle: "معرض المخططات التقنية (CAD Blueprints)",
      blueprintsPageLead: "اضغط على أي مخطط لتكبيره بملء الشاشة أو فتح الصفحة الكاملة للسكوتر.",
      dealersPageTitle: "نقاط البيع والمعارض وخدمة ما بعد البيع بالمغرب",
      dealersPageLead: "شبكة موثقة تشمل Culture Moto و Mot'Art و GMC MOB و CFMOTO Maroc و VOGE Maroc.",
      searchDealerPlaceholder: "ابحث بالمدينة (الدار البيضاء، مراكش، الرباط...) أو الاسم...",
      openCultureMotoLive: "🌐 القائمة المحدثة على culturemoto.ma",
      guidesPageTitle: "الأدلة العملية بالمغرب — دراجات ≤50cc والكهربائية <4 kW",
      guidesPageLead: "رخصة AM وإجراءات NARSA، التأمين، التليين (Rodage)، صيانة الغبار الحضري، تكلفة الشحن ONEE، وفلسفات الصانعين.",
      gearPageTitle: "تجهيزات السلامة، صناديق GIVI، خوذات Nolan وزيوت IPONE",
      gearPageLead: "اختيارات موثقة بالمغرب: صناديق خلفية 30L و 33L و 36L، خوذات Nolan Jet، سترة حماية CE، إطارات Michelin City Grip 2 وزيوت IPONE.",
    },
    en: {
      subtitle: "CAD Blueprints • PDF Owner Manuals • Morocco Guides",
      searchPlaceholder: "Search scooter, PDF manual, IPONE oil, Moroccan city...",
      downloadApk: "⬇ Android APK",
      navPortal: "WIKI PORTAL",
      navHome: "Home & Catalog",
      navBlueprints: "CAD Blueprint Gallery",
      navManuals: "Owner Manuals (PDF)",
      navGuides: "Morocco ≤50cc & <4kW Guides",
      navGear: "Gear, GIVI & IPONE Oils",
      navDealers: "Morocco Dealers & Workshops",
      navCategories: "CATEGORIES",
      catAll: "All Scooters",
      cat50: "50cc Petrol",
      catEv: "Electric ≤ 4 kW",
      cat125: "125cc – 200cc",
      catMaxi: "Maxi-Scooters 300+",
      navBrands: "BRANDS",
      openSourceNote: "Community open-source project • Ready for GitHub Pages & GitHub Desktop",
      homeTitle: "Scooter Companion Technical Wiki",
      homeLead: "Technical CAD blueprints, twilight hero artwork, manufacturer PDF owner manuals, indicative Morocco new showroom prices (MAD), and practical guides for ≤50cc petrol, <4 kW electric, and 125–750cc scooters.",
      kpiScooters: "Cataloged Scooters",
      kpiBlueprints: "Dedicated CAD Blueprints",
      kpiManuals: "Saved Manual PDFs",
      kpiPacks: "Offline JSON Packs",
      kpiDealers: "Morocco Dealers",
      allBrands: "All Brands",
      onlyPdf: "Has Local PDF",
      onlyDedicatedCad: "Dedicated CAD Blueprint",
      blueprintTab: "📐 CAD Blueprint",
      heroTab: "🌆 Hero Artwork",
      dualTab: "⊞ Side-by-Side",
      zoomBtn: "🔍 Fullscreen Zoom",
      specsTitle: "Technical Specifications",
      manualsTitle: "Owner Manuals & Technical Documents",
      maintTitle: "Manufacturer Maintenance Schedule",
      notesTitle: "Technical Notes & Morocco Tips",
      viewPdf: "👁 Read PDF",
      downloadPdf: "⬇ Download PDF",
      downloadPack: "📦 Offline JSON Pack",
      officialPortal: "🌐 Official Manufacturer Portal",
      noLocalPdf: "No local PDF saved for this model yet — use the official manufacturer portal below or contribute a PDF via GitHub Pull Request.",
      priceNew: "Indicative Morocco New Price",
      priceEditableNote: "Showroom reference (varies by city & model year)",
      priceTba: "Confirm at Morocco showroom",
      engine: "Engine / Motor",
      power: "Power / Torque",
      cooling: "Cooling",
      fuelOrBat: "Fuel Tank / Battery",
      rangeCharge: "Range / Charge Time",
      tires: "Tires",
      brakes: "Brakes & Safety",
      engineOil: "Engine Oil",
      gearOil: "Transmission Oil",
      sparkPlug: "Spark Plug",
      fuse: "Fuse",
      dimensions: "Dimensions / Weight",
      years: "Model Years",
      colTask: "Task",
      colInterval: "Interval",
      colAction: "Action",
      colDetails: "Details",
      everyKm: "Every {km} km",
      everyDays: "Every {d} days",
      manualsPageTitle: "Manufacturer Owner Manuals Library (PDF)",
      manualsPageLead: "All owner's manuals and official technical sheets stored directly inside this GitHub repository for instant online viewing or offline download.",
      blueprintsPageTitle: "Technical CAD Blueprint Gallery",
      blueprintsPageLead: "Click any CAD blueprint to inspect full-screen or jump into the scooter's full encyclopedia article.",
      dealersPageTitle: "Morocco Showrooms, Points of Sale & Workshops",
      dealersPageLead: "Verified directory including Culture Moto (KYMCO, YADEA, GIVI, IPONE), Mot'Art Casablanca, GMC MOB Casablanca, CFMOTO Maroc, and VOGE Maroc.",
      searchDealerPlaceholder: "Filter by city (Casablanca, Marrakech, Rabat...) or dealer name...",
      openCultureMotoLive: "🌐 Open live list on culturemoto.ma",
      guidesPageTitle: "Morocco Practical Guides — ≤50cc & <4 kW Cyclomoteurs",
      guidesPageLead: "NARSA & Permis AM registration, cyclomoteur insurance, 50cc break-in & urban dust care, ONEE kWh charging math, and brand engineering philosophies.",
      gearPageTitle: "Riding Gear, GIVI Top Cases, Nolan Jet Helmets & IPONE Oils",
      gearPageLead: "Verified Morocco picks (Culture Moto): 30L / 33L (sweet spot) / 36L top cases, Nolan Jet helmets, CE motorcycle jacket, Michelin City Grip 2 tires, and IPONE lubricants.",
    },
  };

  let DATA = null;
  let lang = localStorage.getItem("sc_wiki_lang") || "fr";
  let theme = localStorage.getItem("sc_wiki_theme") || "light";
  let activeCat = "all";
  let activeBrand = "ALL";
  let onlyPdf = false;
  let onlyCad = false;

  const t = (key) => (I18N[lang] && I18N[lang][key]) || I18N.fr[key] || key;
  const esc = (s) =>
    String(s ?? "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;");

  const fmtPrice = (mad) => {
    if (!mad) return null;
    const formatted = Number(mad).toLocaleString("fr-FR");
    return lang === "ar" ? `~${formatted} درهم` : lang === "en" ? `~${Number(mad).toLocaleString("en-US")} MAD` : `~${formatted} DH`;
  };

  function applyTheme() {
    document.documentElement.setAttribute("data-theme", theme);
    document.getElementById("themeToggle").textContent = theme === "dark" ? "☀️" : "🌙";
  }

  function applyLang() {
    document.documentElement.lang = lang;
    document.documentElement.dir = lang === "ar" ? "rtl" : "ltr";
    document.querySelectorAll(".lang-btn").forEach((b) => b.classList.toggle("active", b.dataset.lang === lang));
    document.querySelectorAll("[data-i18n]").forEach((el) => {
      el.textContent = t(el.dataset.i18n);
    });
    document.querySelectorAll("[data-i18n-placeholder]").forEach((el) => {
      el.placeholder = t(el.dataset.i18nPlaceholder);
    });
  }

  function buildSidebar() {
    const sc = DATA.scooters;
    document.getElementById("cntAll").textContent = sc.length;
    document.getElementById("cnt50").textContent = sc.filter((s) => s.category === "50cc").length;
    document.getElementById("cntEv").textContent = sc.filter((s) => s.category === "electric").length;
    document.getElementById("cnt125").textContent = sc.filter((s) => s.category === "125cc").length;
    document.getElementById("cntMaxi").textContent = sc.filter((s) => s.category === "maxi").length;
    document.getElementById("generatedStamp").textContent = `Updated ${DATA.generatedAt.slice(0, 10)}`;

    const byBrand = {};
    sc.forEach((s) => (byBrand[s.brand] = byBrand[s.brand] || []).push(s));
    const order = ["KYMCO", "SYM", "VOGE", "HONDA", "YAMAHA", "CFMOTO", "ZONTES", "YADEA", "TAILG"];
    const brands = [...order.filter((b) => byBrand[b]), ...Object.keys(byBrand).filter((b) => !order.includes(b))];

    const tree = document.getElementById("brandTree");
    tree.innerHTML = brands
      .map((brand) => {
        const list = byBrand[brand];
        return `
          <div class="brand-group">
            <button class="brand-toggle" data-brand-toggle="${esc(brand)}">
              <span>${esc(brand)}</span>
              <span class="count-pill">${list.length}</span>
            </button>
            <div class="brand-models hidden" id="bm_${esc(brand)}">
              ${list
                .map(
                  (m) =>
                    `<a class="brand-model-link" href="#scooter/${esc(m.id)}" data-mid="${esc(m.id)}">${esc(m.model)}</a>`
                )
                .join("")}
            </div>
          </div>`;
      })
      .join("");

    tree.querySelectorAll("[data-brand-toggle]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const el = document.getElementById("bm_" + btn.dataset.brandToggle);
        if (el) el.classList.toggle("hidden");
      });
    });
  }

  function renderHome() {
    const sc = DATA.scooters;
    const brands = [...new Set(sc.map((s) => s.brand))];
    const filtered = sc.filter((s) => {
      if (activeCat !== "all" && s.category !== activeCat) return false;
      if (activeBrand !== "ALL" && s.brand !== activeBrand) return false;
      if (onlyPdf && (!s.manuals || s.manuals.length === 0)) return false;
      if (onlyCad && !s.hasDedicatedBlueprint) return false;
      return true;
    });

    const main = document.getElementById("wikiMain");
    main.innerHTML = `
      <h1 class="wiki-h1">${esc(t("homeTitle"))}</h1>
      <p class="wiki-lead">${esc(t("homeLead"))}</p>

      <div class="kpi-grid">
        <div class="kpi-card"><div class="kpi-val">${DATA.stats.totalScooters}</div><div class="kpi-label">${esc(t("kpiScooters"))}</div></div>
        <div class="kpi-card"><div class="kpi-val">${DATA.stats.dedicatedBlueprints}</div><div class="kpi-label">${esc(t("kpiBlueprints"))}</div></div>
        <div class="kpi-card"><div class="kpi-val">${DATA.stats.savedManualPdfs}</div><div class="kpi-label">${esc(t("kpiManuals"))}</div></div>
        <div class="kpi-card"><div class="kpi-val">${DATA.stats.offlinePacks}</div><div class="kpi-label">${esc(t("kpiPacks"))}</div></div>
        <div class="kpi-card"><div class="kpi-val">${DATA.stats.moroccoDealers}</div><div class="kpi-label">${esc(t("kpiDealers"))}</div></div>
      </div>

      <div class="filter-bar">
        <button class="chip ${activeBrand === "ALL" ? "active" : ""}" data-bf="ALL">${esc(t("allBrands"))}</button>
        ${brands.map((b) => `<button class="chip ${activeBrand === b ? "active" : ""}" data-bf="${esc(b)}">${esc(b)}</button>`).join("")}
        <button class="chip ${onlyPdf ? "active" : ""}" id="chipPdf">📘 ${esc(t("onlyPdf"))}</button>
        <button class="chip ${onlyCad ? "active" : ""}" id="chipCad">📐 ${esc(t("onlyDedicatedCad"))}</button>
      </div>

      <div class="cards-grid">
        ${filtered
          .map((s) => {
            const pr = fmtPrice(s.indicativeNewPriceMad);
            const specLine = s.isElectric
              ? `⚡ ${s.motorPowerKw || "?"} kW • ${s.estimatedRangeKm || "?"} km • ${s.batteryChemistry || "EV"}`
              : `${s.engineCc} cm³ • ${s.cooling || "4T"} • ${s.tankCapacityLiters ? s.tankCapacityLiters + " L" : ""}`;
            return `
              <article class="scooter-card" data-open-scooter="${esc(s.id)}">
                <div class="card-media">
                  <img src="${esc(s.heroImage)}" alt="${esc(s.fullName)}" loading="lazy" />
                  <div class="card-media-badges">
                    ${s.isElectric ? `<span class="pill ev">⚡ EV</span>` : `<span class="pill">${s.engineCc}cc</span>`}
                    ${pr ? `<span class="pill price">${esc(pr)}</span>` : ""}
                    ${s.manuals && s.manuals.length ? `<span class="pill pdf">PDF</span>` : ""}
                    ${s.hasDedicatedBlueprint ? `<span class="pill cad">CAD</span>` : ""}
                  </div>
                </div>
                <div class="card-body">
                  <div class="card-brand">${esc(s.brand)}</div>
                  <h3 class="card-title">${esc(s.model)}</h3>
                  <div class="card-specs">${esc(specLine)}</div>
                  <div class="card-tags">
                    ${s.badges.efi ? `<span class="tag hi">EFI</span>` : ""}
                    ${s.badges.liquid ? `<span class="tag hi">Liquide</span>` : ""}
                    ${s.badges.abs ? `<span class="tag hi">ABS AV/AR</span>` : ""}
                    ${s.badges.tcs ? `<span class="tag hi">TCS</span>` : ""}
                    ${s.badges.hstc ? `<span class="tag hi">HSTC</span>` : ""}
                    ${s.packPath ? `<span class="tag">JSON Pack</span>` : ""}
                  </div>
                </div>
              </article>`;
          })
          .join("")}
      </div>
    `;

    main.querySelectorAll("[data-bf]").forEach((btn) =>
      btn.addEventListener("click", () => {
        activeBrand = btn.dataset.bf;
        renderHome();
      })
    );
    document.getElementById("chipPdf").addEventListener("click", () => {
      onlyPdf = !onlyPdf;
      renderHome();
    });
    document.getElementById("chipCad").addEventListener("click", () => {
      onlyCad = !onlyCad;
      renderHome();
    });
    main.querySelectorAll("[data-open-scooter]").forEach((card) =>
      card.addEventListener("click", () => {
        location.hash = "#scooter/" + card.dataset.openScooter;
      })
    );
  }

  function renderScooterArticle(id) {
    const s = DATA.scooters.find((x) => x.id === id);
    if (!s) {
      renderHome();
      return;
    }
    const pr = fmtPrice(s.indicativeNewPriceMad);
    const brandGroup = document.getElementById("bm_" + s.brand);
    if (brandGroup) brandGroup.classList.remove("hidden");
    document.querySelectorAll(".brand-model-link").forEach((a) => a.classList.toggle("active", a.dataset.mid === id));

    const rows = [
      [t("priceNew"), pr ? `<strong>${esc(pr)}</strong><br><small style="color:var(--text-muted)">${esc(t("priceEditableNote"))}</small>` : esc(t("priceTba"))],
      [t("years"), s.yearFrom && s.yearTo ? `${s.yearFrom} – ${s.yearTo}` : "—"],
      [t("engine"), s.isElectric ? `⚡ ${s.motorPowerKw || "?"} kW (${s.maxSpeedKmh || 45} km/h)` : `${s.engineCc} cm³`],
      [t("power"), s.powerTorque || "—"],
      [t("cooling"), s.cooling || (s.isElectric ? "Electric Hub / Passive" : "—")],
      [
        t("fuelOrBat"),
        s.isElectric
          ? `${s.batteryVoltageV || "?"}V ${s.batteryCapacityAh || "?"}Ah (${s.batteryChemistry || "Battery"})`
          : `${s.tankCapacityLiters || "?"} L (${s.fuelRecommendation || "Sans Plomb 95"})`,
      ],
      ...(s.isElectric ? [[t("rangeCharge"), `${s.estimatedRangeKm || "?"} km • ${s.chargeTimeHours || "6–8 h"}`]] : []),
      [t("dimensions"), s.dimensionsWeight || "—"],
      [t("tires"), `AV: ${s.frontTireSize || "—"} | AR: ${s.rearTireSize || "—"}<br><small style="color:var(--text-muted)">${esc(s.tirePressureNote || "Michelin City Grip 2 recommandé")}</small>`],
      [t("brakes"), s.brakeFluidSpec || "—"],
      ...(!s.isElectric
        ? [
            [t("engineOil"), `${s.engineOilSpec || "10W-40"} (${s.engineOilCapacity || "—"})`],
            [t("gearOil"), s.gearOilSpec || "80W-90 / IPONE Transcoot"],
            [t("sparkPlug"), s.sparkPlug || "—"],
          ]
        : []),
      [t("fuse"), s.fuseSpec || "—"],
    ];

    const main = document.getElementById("wikiMain");
    main.innerHTML = `
      <div class="breadcrumb">
        <a href="#home">${esc(t("navHome"))}</a> ›
        <a href="#home" id="crumbBrand">${esc(s.brand)}</a> ›
        <span>${esc(s.model)}</span>
      </div>

      <h1 class="wiki-h1">
        ${esc(s.fullName)}
        ${s.isElectric ? `<span class="pill ev">⚡ Électrique ≤ 4 kW</span>` : `<span class="pill">${s.engineCc} cm³</span>`}
        ${s.badges.efi ? `<span class="pill">EFI</span>` : ""}
        ${s.badges.liquid ? `<span class="pill">Liquide</span>` : ""}
        ${s.badges.abs ? `<span class="pill">ABS AV/AR</span>` : ""}
        ${s.badges.tcs ? `<span class="pill">TCS</span>` : ""}
        ${s.badges.hstc ? `<span class="pill">HSTC</span>` : ""}
      </h1>

      <div class="article-layout">
        <div class="article-main">
          <!-- Interactive CAD Blueprint / Hero Switcher -->
          <div class="showcase-box">
            <div class="showcase-toolbar">
              <div class="showcase-tabs">
                <button class="tab-btn active" data-view="blueprint">${esc(t("blueprintTab"))}</button>
                <button class="tab-btn" data-view="hero">${esc(t("heroTab"))}</button>
                <button class="tab-btn" data-view="dual">${esc(t("dualTab"))}</button>
              </div>
              <button class="tab-btn" id="openZoomBtn">${esc(t("zoomBtn"))}</button>
            </div>
            <div id="showcaseBody" class="showcase-stage">
              <img id="showcaseImg" src="${esc(s.blueprintImage)}" alt="${esc(s.fullName)} CAD Blueprint" />
            </div>
          </div>

          <!-- Owner Manuals & Offline Packs -->
          <h2 class="wiki-h2">📘 ${esc(t("manualsTitle"))}</h2>
          ${
            s.manuals && s.manuals.length
              ? s.manuals
                  .map(
                    (m) => `
                  <div class="callout">
                    <h4>📄 ${esc(m.title)}</h4>
                    <div style="font-size:12.5px;color:var(--text-muted);margin-bottom:8px;">
                      Source: ${esc(m.source || "Official")} • ${m.size_mb || "?"} MB • <code>${esc(m.local_path)}</code>
                    </div>
                    <div class="btn-row">
                      <button class="btn-primary" data-open-pdf="${esc(m.local_path)}" data-pdf-title="${esc(m.title)}">${esc(t("viewPdf"))}</button>
                      <a class="btn-secondary" href="${esc(m.local_path)}" download>${esc(t("downloadPdf"))}</a>
                    </div>
                  </div>`
                  )
                  .join("")
              : `<div class="callout warn"><p style="margin:0;">${esc(t("noLocalPdf"))}</p></div>`
          }
          <div class="btn-row">
            ${s.officialPortal && s.officialPortal.manual_portal ? `<a class="btn-secondary" href="${esc(s.officialPortal.manual_portal)}" target="_blank" rel="noopener">${esc(t("officialPortal"))} (${esc(s.brand)})</a>` : ""}
            ${s.packPath ? `<a class="btn-secondary" href="${esc(s.packPath)}" download>${esc(t("downloadPack"))}</a>` : ""}
          </div>

          <!-- Notes -->
          ${
            s.notes || s.passportScheduleNote
              ? `<h2 class="wiki-h2">📝 ${esc(t("notesTitle"))}</h2>
                 <div class="callout">
                   ${s.passportScheduleNote ? `<p style="margin:0 0 8px;"><strong>📅 ${esc(s.passportScheduleNote)}</strong></p>` : ""}
                   ${s.notes ? `<p style="margin:0;">${esc(s.notes)}</p>` : ""}
                 </div>`
              : ""
          }

          <!-- Manufacturer Maintenance Schedule -->
          <h2 class="wiki-h2">🔧 ${esc(t("maintTitle"))}</h2>
          <div class="wiki-table-wrap">
            <table class="wiki-table">
              <thead>
                <tr>
                  <th>${esc(t("colTask"))}</th>
                  <th>${esc(t("colInterval"))}</th>
                  <th>${esc(t("colAction"))}</th>
                  <th>${esc(t("colDetails"))}</th>
                </tr>
              </thead>
              <tbody>
                ${
                  (s.maintenanceGuide && s.maintenanceGuide.length
                    ? s.maintenanceGuide
                    : [
                        {
                          title: s.isElectric ? "Contrôle batterie & pression pneus" : "Vidange huile moteur & contrôle transmission",
                          intervalKm: s.isElectric ? 2000 : 2500,
                          intervalDays: 180,
                          action: s.isElectric ? "Inspecter" : "Remplacer",
                          details: s.isElectric
                            ? "Maintenir charge 20–80%, vérifier freins et serrage axe moteur."
                            : "IPONE R4000 Scoot 10W-40 + contrôle filtre à air (poussière urbaine Maroc).",
                        },
                      ]
                  )
                    .map((item) => {
                      const intParts = [];
                      if (item.intervalKm) intParts.push(t("everyKm").replace("{km}", Number(item.intervalKm).toLocaleString("fr-FR")));
                      if (item.intervalDays) intParts.push(t("everyDays").replace("{d}", item.intervalDays));
                      return `<tr>
                        <td><strong>${esc(item.title)}</strong></td>
                        <td style="white-space:nowrap;">${esc(intParts.join(" / ") || "—")}</td>
                        <td><span class="tag hi">${esc(item.action || "Check")}</span></td>
                        <td>${esc(item.details || "")}</td>
                      </tr>`;
                    })
                    .join("")
                }
              </tbody>
            </table>
          </div>
        </div>

        <!-- Wikipedia-Style Right Infobox -->
        <aside class="infobox">
          <div class="infobox-head">
            <h3>${esc(s.fullName)}</h3>
            <small>${esc(s.sourceLabel || s.brand)}</small>
          </div>
          <table class="infobox-table">
            <tbody>
              ${rows.map(([k, v]) => `<tr><th>${esc(k)}</th><td>${v}</td></tr>`).join("")}
            </tbody>
          </table>
        </aside>
      </div>
    `;

    document.getElementById("crumbBrand").addEventListener("click", (e) => {
      e.preventDefault();
      activeBrand = s.brand;
      activeCat = "all";
      location.hash = "#home";
    });

    let currentImg = s.blueprintImage;
    let currentTitle = `${s.fullName} — CAD Blueprint`;
    const body = document.getElementById("showcaseBody");

    const bindZoom = () => {
      body.querySelectorAll("img").forEach((img) =>
        img.addEventListener("click", () => openLightbox(img.src, img.alt))
      );
    };
    bindZoom();

    main.querySelectorAll("[data-view]").forEach((btn) =>
      btn.addEventListener("click", () => {
        main.querySelectorAll("[data-view]").forEach((b) => b.classList.remove("active"));
        btn.classList.add("active");
        const v = btn.dataset.view;
        if (v === "blueprint") {
          currentImg = s.blueprintImage;
          currentTitle = `${s.fullName} — CAD Blueprint`;
          body.className = "showcase-stage";
          body.innerHTML = `<img src="${esc(s.blueprintImage)}" alt="${esc(currentTitle)}" />`;
        } else if (v === "hero") {
          currentImg = s.heroImage;
          currentTitle = `${s.fullName} — Hero Illustration`;
          body.className = "showcase-stage";
          body.innerHTML = `<img src="${esc(s.heroImage)}" alt="${esc(currentTitle)}" />`;
        } else {
          currentImg = s.blueprintImage;
          currentTitle = `${s.fullName} — CAD Blueprint`;
          body.className = "showcase-dual";
          body.innerHTML = `
            <img src="${esc(s.blueprintImage)}" alt="${esc(s.fullName)} — CAD Blueprint" />
            <img src="${esc(s.heroImage)}" alt="${esc(s.fullName)} — Hero Illustration" />
          `;
        }
        bindZoom();
      })
    );

    document.getElementById("openZoomBtn").addEventListener("click", () => openLightbox(currentImg, currentTitle));
    main.querySelectorAll("[data-open-pdf]").forEach((btn) =>
      btn.addEventListener("click", () => openPdf(btn.dataset.openPdf, btn.dataset.pdfTitle))
    );
  }

  function renderBlueprints() {
    const main = document.getElementById("wikiMain");
    const list = [...DATA.scooters].sort((a, b) => Number(b.hasDedicatedBlueprint) - Number(a.hasDedicatedBlueprint));
    main.innerHTML = `
      <h1 class="wiki-h1">📐 ${esc(t("blueprintsPageTitle"))}</h1>
      <p class="wiki-lead">${esc(t("blueprintsPageLead"))}</p>
      <div class="cards-grid">
        ${list
          .map(
            (s) => `
          <article class="scooter-card">
            <div class="card-media" data-zoom-src="${esc(s.blueprintImage)}" data-zoom-title="${esc(s.fullName)} — CAD Blueprint">
              <img src="${esc(s.blueprintImage)}" alt="${esc(s.fullName)} CAD Blueprint" loading="lazy" />
              <div class="card-media-badges">
                <span class="pill cad">${s.hasDedicatedBlueprint ? "CAD Dédié" : "Générique"}</span>
              </div>
            </div>
            <div class="card-body">
              <div class="card-brand">${esc(s.brand)}</div>
              <h3 class="card-title"><a href="#scooter/${esc(s.id)}">${esc(s.model)}</a></h3>
              <div class="btn-row" style="margin:6px 0 0;">
                <a class="btn-secondary" href="#scooter/${esc(s.id)}" style="padding:5px 10px;font-size:12px;">Fiche Wiki</a>
                <a class="btn-secondary" href="${esc(s.blueprintImage)}" download style="padding:5px 10px;font-size:12px;">⬇ JPG</a>
              </div>
            </div>
          </article>`
          )
          .join("")}
      </div>
    `;
    main.querySelectorAll("[data-zoom-src]").forEach((el) =>
      el.addEventListener("click", () => openLightbox(el.dataset.zoomSrc, el.dataset.zoomTitle))
    );
  }

  function renderManuals() {
    const main = document.getElementById("wikiMain");
    const brands = Object.entries(DATA.brands || {});
    main.innerHTML = `
      <h1 class="wiki-h1">📘 ${esc(t("manualsPageTitle"))}</h1>
      <p class="wiki-lead">${esc(t("manualsPageLead"))}</p>

      <div class="wiki-table-wrap">
        <table class="wiki-table">
          <thead>
            <tr>
              <th>Marque</th>
              <th>Document / Manuel PDF</th>
              <th>Modèles liés</th>
              <th>Taille</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            ${DATA.manuals
              .map(
                (m) => `
              <tr>
                <td><strong>${esc(m.brand)}</strong></td>
                <td>
                  <strong>${esc(m.title)}</strong><br>
                  <small style="color:var(--text-muted)">${esc(m.source || "")} • <code>${esc(m.local_path)}</code></small>
                </td>
                <td>${(m.model_ids || []).map((id) => `<a class="tag hi" href="#scooter/${esc(id)}">${esc(id)}</a>`).join(" ")}</td>
                <td style="white-space:nowrap;">${m.size_mb || (m.size_bytes ? (m.size_bytes / 1048576).toFixed(2) : "?")} MB</td>
                <td style="white-space:nowrap;">
                  <button class="btn-primary" style="padding:5px 10px;font-size:12px;" data-open-pdf="${esc(m.local_path)}" data-pdf-title="${esc(m.title)}">${esc(t("viewPdf"))}</button>
                  <a class="btn-secondary" style="padding:5px 10px;font-size:12px;" href="${esc(m.local_path)}" download>⬇ PDF</a>
                </td>
              </tr>`
              )
              .join("")}
          </tbody>
        </table>
      </div>

      <h2 class="wiki-h2">🌐 Portails Officiels Constructeurs</h2>
      <div class="guide-grid">
        ${brands
          .map(
            ([b, info]) => `
          <div class="guide-card">
            <h3>${esc(b)}</h3>
            <p style="font-size:13px;color:var(--text-muted);margin:0 0 10px;">${esc(info.name || b)}</p>
            <div class="btn-row">
              <a class="btn-secondary" href="${esc(info.manual_portal || info.portal_url)}" target="_blank" rel="noopener">📘 Manuels ${esc(b)}</a>
              <a class="btn-secondary" href="${esc(info.portal_url)}" target="_blank" rel="noopener">🌐 Site Officiel</a>
            </div>
          </div>`
          )
          .join("")}
      </div>
    `;
    main.querySelectorAll("[data-open-pdf]").forEach((btn) =>
      btn.addEventListener("click", () => openPdf(btn.dataset.openPdf, btn.dataset.pdfTitle))
    );
  }

  function renderGuides() {
    const main = document.getElementById("wikiMain");
    main.innerHTML = `
      <h1 class="wiki-h1">🇲🇦 ${esc(t("guidesPageTitle"))}</h1>
      <p class="wiki-lead">${esc(t("guidesPageLead"))}</p>

      <div class="guide-grid">
        <div class="guide-card">
          <h3>🪪 Permis AM &amp; Immatriculation NARSA (≤50cc &amp; ≤4 kW)</h3>
          <ul>
            <li><strong>Catégorie Cyclomoteur Maroc :</strong> Thermique ≤ 50 cm³ ou Électrique ≤ 4 kW (vitesse bridée à 45 km/h).</li>
            <li><strong>Permis AM obligatoire</strong> dès 14 ans (ou permis B/A valide).</li>
            <li><strong>Dossier NARSA :</strong> Facture d'achat + certificat de conformité / homologation + plaque réglementaire + titre de propriété (carte grise cyclomoteur).</li>
            <li><strong>Assurance obligatoire :</strong> Responsabilité Civile (RC) en cours de validité (Sanlam, Wafa, RMA, AXA, AtlantaSanad, Allianz, MCMA) + vignette visible.</li>
          </ul>
        </div>

        <div class="guide-card">
          <h3>🔧 Rodage 50cc, Démarrage à froid &amp; Poussière Urbaine</h3>
          <ul>
            <li><strong>Rodage (0 – 1 000 km) :</strong> Éviter plein gaz prolongé, varier le régime moteur, première vidange huile moteur + transmission dès <strong>300–500 km</strong> (KYMCO Agility 50 4T / SYM Orbit II / Symphony 50).</li>
            <li><strong>Démarrage à froid :</strong> Laisser chauffer 30–60 secondes avant de rouler fort pour lubrifier culasse et variateur.</li>
            <li><strong>Poussière Casablanca / Marrakech :</strong> Nettoyer ou souffler le <strong>filtre à air tous les 2 000 km</strong> et vérifier la pression des pneus chaque semaine.</li>
            <li><strong>Huile recommandée 50cc 4T :</strong> IPONE R4000 Scoot 10W-40 (91 DH / L — 700 ml sur Agility 50) + IPONE Transcoot 80W-90 (47 DH / 125 ml).</li>
          </ul>
        </div>

        <div class="guide-card">
          <h3>⚡ Scooters Électriques &lt; 4 kW &amp; Tarif ONEE Maroc</h3>
          <ul>
            <li><strong>Coût aux 100 km (ONEE ~1,40 DH/kWh) :</strong> Environ <strong>3 à 5 DH / 100 km</strong> contre <strong>28 à 38 DH / 100 km</strong> pour un 50cc essence !</li>
            <li><strong>Santé Batterie (Graphène &amp; Lithium) :</strong> Rester idéalement entre <strong>20% et 80%</strong> au quotidien ; attendre 15–20 min après un trajet chaud avant de brancher le chargeur.</li>
            <li><strong>Stockage :</strong> Recharger une fois par mois à ~60% en cas d'immobilisation prolongée.</li>
            <li><strong>Zéro vidange / zéro bougie / zéro courroie :</strong> Focus entretien sur plaquettes de frein, pression pneus, serrage axe moteur-roue et connectique batterie.</li>
          </ul>
        </div>

        <div class="guide-card">
          <h3>🏛️ Philosophies des Grandes Marques Durables</h3>
          <ul>
            <li><strong>Honda :</strong> Fiabilité moteur eSP+, silence, grandes roues SH 16", sobriété et valeur de revente record.</li>
            <li><strong>Yamaha :</strong> Châssis rigide, dynamisme urbain (NMAX, XMAX, TMAX) et refroidissement liquide Blue Core.</li>
            <li><strong>KYMCO :</strong> Robustesse mécanique taïwanaise (ex-partenaire Honda/BMW), moteurs 4T durables, réseau Culture Moto Maroc.</li>
            <li><strong>SYM :</strong> Excellent rapport qualité/prix/garantie (4 à 5 ans sur SYM Maroc), planchers plats pratiques et entretien accessible.</li>
            <li><strong>VOGE &amp; CFMOTO :</strong> Équipement technologique complet de série (ABS double canal, TCS, injection Bosch, dash-cam, écrans connectés).</li>
            <li><strong>BMW Motorrad (philosophie sécurité) :</strong> Visibilité active, ABS/ASC, équipement pilote intégral homologué CE en toute saison.</li>
          </ul>
        </div>
      </div>
    `;
  }

  function renderGear() {
    const main = document.getElementById("wikiMain");
    main.innerHTML = `
      <h1 class="wiki-h1">🪖 ${esc(t("gearPageTitle"))}</h1>
      <p class="wiki-lead">${esc(t("gearPageLead"))}</p>

      <div class="guide-grid">
        <div class="guide-card">
          <h3>🧳 Top-Cases GIVI (Culture Moto Maroc)</h3>
          <ul>
            <li><strong>30 L (~650 DH) :</strong> Compact et parfait pour un casque intégral + gants sur scooter 50cc.</li>
            <li><strong>33 L (Sweet Spot ⭐) :</strong> Équilibre idéal encombrement urbain / volume quotidien (+ Sac Roll Tail Bag 33L ~850 DH).</li>
            <li><strong>36 L (~1 350 DH) :</strong> Plus de marge pour casque + blouson léger ou courses en ville.</li>
            <li><a href="https://culturemoto.ma/product-category/givi/top-cases-valises-laterales/" target="_blank" rel="noopener">Voir les top-cases GIVI sur Culture Moto ↗</a></li>
          </ul>
        </div>

        <div class="guide-card">
          <h3>🪖 Casques Jet Nolan, Blouson Moto CE &amp; Pneus</h3>
          <ul>
            <li><strong>Nolan N40-5 Crosswalk N-Com (~2 500 DH) &amp; N70-2 GT :</strong> Casques Jet/Crossover haute protection homologués ECE, idéaux sous le climat marocain. <a href="https://culturemoto.ma/marque-nolan/" target="_blank" rel="noopener">Gamme Nolan ↗</a></li>
            <li><strong>Blouson Moto Homologué CE :</strong> Un excellent investissement sécurité (coques coudes/épaules + dorsale, version mesh ventilée été pour Casablanca/Marrakech).</li>
            <li><strong>Pneus Michelin City Grip 2 ⭐ :</strong> Référence absolue sur chaussée mouillée, passages piétons glissants et pavés urbains — disponible en 10", 12", 13", 14" et 16".</li>
          </ul>
        </div>

        <div class="guide-card">
          <h3>🛢️ Huiles &amp; Entretien IPONE (KYMCO / SYM / 4T)</h3>
          <ul>
            <li><strong>IPONE R4000 Scoot 10W-40 (1 L — ~91 DH) :</strong> Semi-synthèse JASO MB idéale pour scooters 50cc &amp; 125cc 4T (KYMCO Agility 50 4T, SYM Orbit II / Symphony).</li>
            <li><strong>IPONE R4000 RS 10W-40 / 10W-30 (1 L — ~100 DH) :</strong> Haute protection pour 125cc–500cc liquides, Honda 10W-30, VOGE, CFMOTO &amp; maxi-scooters.</li>
            <li><strong>IPONE Transcoot 80W-90 (125 ml — ~47 DH) :</strong> Tube doseur pratique parfait pour 1 vidange de transmission finale (100–120 ml).</li>
            <li><strong>IPONE Trans 4 80W-90 / 80W-140 (1 L — ~140 DH) :</strong> Économique pour plusieurs vidanges de pont / flottes.</li>
            <li><a href="https://culturemoto.ma/marque-ipone/" target="_blank" rel="noopener">Voir toute la gamme IPONE sur Culture Moto ↗</a></li>
          </ul>
        </div>
      </div>
    `;
  }

  function renderDealers(query = "") {
    const main = document.getElementById("wikiMain");
    const q = query.trim().toLowerCase();
    const list = (DATA.dealers || []).filter((d) => {
      if (!q) return true;
      const hay = `${d.name || ""} ${d.city || ""} ${d.address || ""} ${(d.brands || []).join(" ")} ${d.category || ""}`.toLowerCase();
      return hay.includes(q);
    });

    main.innerHTML = `
      <h1 class="wiki-h1">📍 ${esc(t("dealersPageTitle"))}</h1>
      <p class="wiki-lead">${esc(t("dealersPageLead"))}</p>

      <div class="btn-row">
        <a class="btn-primary" href="https://culturemoto.ma/points-de-vente/" target="_blank" rel="noopener">${esc(t("openCultureMotoLive"))}</a>
        <a class="btn-secondary" href="https://www.vogemorocco.com/" target="_blank" rel="noopener">🌐 VOGE Maroc</a>
        <a class="btn-secondary" href="https://cfmoto.ma/modeles/motocycle/scooter/150-aura" target="_blank" rel="noopener">🌐 CFMOTO Maroc</a>
        <a class="btn-secondary" href="https://symaroc.com/modeles/" target="_blank" rel="noopener">🌐 SYM Maroc</a>
      </div>

      <div class="filter-bar">
        <input
          id="dealerSearch"
          type="search"
          value="${esc(query)}"
          placeholder="${esc(t("searchDealerPlaceholder"))}"
          style="flex:1;min-width:240px;padding:8px 12px;border-radius:7px;border:1px solid var(--border-strong);background:var(--surface-alt);color:var(--text);"
        />
        <span class="count-pill">${list.length} / ${(DATA.dealers || []).length}</span>
      </div>

      <div class="wiki-table-wrap">
        <table class="wiki-table">
          <thead>
            <tr>
              <th>Ville</th>
              <th>Point de vente / Atelier</th>
              <th>Adresse</th>
              <th>Téléphone</th>
              <th>Navigation</th>
            </tr>
          </thead>
          <tbody>
            ${list
              .map((d) => {
                const maps =
                  d.mapsUrl ||
                  d.googleMapsUrl ||
                  (d.lat && d.lng
                    ? `https://www.google.com/maps/search/?api=1&query=${d.lat},${d.lng}`
                    : `https://www.google.com/maps/search/?api=1&query=${encodeURIComponent((d.name || "") + " " + (d.address || "") + " " + (d.city || "") + " Maroc")}`);
                const phone = d.phone || (Array.isArray(d.phones) ? d.phones.join(" / ") : "");
                const brands = Array.isArray(d.brands) ? d.brands.map((b) => `<span class="tag hi">${esc(b)}</span>`).join(" ") : "";
                return `<tr>
                  <td><strong>${esc(d.city || "Maroc")}</strong></td>
                  <td><strong>${esc(d.name || "")}</strong><div style="margin-top:4px;">${brands}</div></td>
                  <td>${esc(d.address || "—")}</td>
                  <td style="white-space:nowrap;">${phone ? `<a href="tel:${esc(phone.split('/')[0].replace(/\s+/g, ''))}">${esc(phone)}</a>` : "—"}</td>
                  <td style="white-space:nowrap;"><a class="btn-secondary" style="padding:4px 9px;font-size:12px;" href="${esc(maps)}" target="_blank" rel="noopener">🗺 Maps</a></td>
                </tr>`;
              })
              .join("")}
          </tbody>
        </table>
      </div>
    `;

    const inp = document.getElementById("dealerSearch");
    inp.focus();
    inp.setSelectionRange(inp.value.length, inp.value.length);
    inp.addEventListener("input", () => renderDealers(inp.value));
  }

  /* Lightbox & PDF Modals */
  function openLightbox(src, title) {
    document.getElementById("lightboxImg").src = src;
    document.getElementById("lightboxImg").alt = title || "";
    document.getElementById("lightboxTitle").textContent = title || "Blueprint";
    document.getElementById("lightboxDownload").href = src;
    document.getElementById("lightboxModal").classList.remove("hidden");
  }
  function closeLightbox() {
    document.getElementById("lightboxModal").classList.add("hidden");
  }
  function openPdf(path, title) {
    document.getElementById("pdfTitle").textContent = title || "Owner Manual (PDF)";
    document.getElementById("pdfFrame").src = path;
    document.getElementById("pdfNewTab").href = path;
    document.getElementById("pdfDownload").href = path;
    document.getElementById("pdfModal").classList.remove("hidden");
  }
  function closePdf() {
    document.getElementById("pdfFrame").src = "";
    document.getElementById("pdfModal").classList.add("hidden");
  }

  /* Global Search */
  function wireSearch() {
    const input = document.getElementById("globalSearch");
    const drop = document.getElementById("searchDropdown");
    input.addEventListener("input", () => {
      const q = input.value.trim().toLowerCase();
      if (!q) {
        drop.classList.add("hidden");
        return;
      }
      const matches = [];
      DATA.scooters.forEach((s) => {
        const hay = `${s.fullName} ${s.brand} ${s.model} ${s.id} ${s.engineCc}cc ${s.notes}`.toLowerCase();
        if (hay.includes(q)) {
          matches.push({
            title: s.fullName,
            meta: s.isElectric ? `⚡ ${s.motorPowerKw || ""} kW EV` : `${s.engineCc} cm³ • ${fmtPrice(s.indicativeNewPriceMad) || ""}`,
            href: `#scooter/${s.id}`,
          });
        }
      });
      DATA.manuals.forEach((m) => {
        if (`${m.title} ${m.brand}`.toLowerCase().includes(q)) {
          matches.push({ title: `📘 ${m.title}`, meta: `${m.brand} PDF`, pdf: m.local_path, pdfTitle: m.title });
        }
      });
      if (!matches.length) {
        drop.innerHTML = `<div class="search-item"><span class="search-item-meta">Aucun résultat pour "${esc(q)}"</span></div>`;
      } else {
        drop.innerHTML = matches
          .slice(0, 12)
          .map(
            (m, i) => `
          <div class="search-item" data-sidx="${i}">
            <span class="search-item-title">${esc(m.title)}</span>
            <span class="search-item-meta">${esc(m.meta)}</span>
          </div>`
          )
          .join("");
        drop.querySelectorAll("[data-sidx]").forEach((el) => {
          el.addEventListener("click", () => {
            const item = matches[Number(el.dataset.sidx)];
            drop.classList.add("hidden");
            input.value = "";
            if (item.pdf) openPdf(item.pdf, item.pdfTitle);
            else location.hash = item.href;
          });
        });
      }
      drop.classList.remove("hidden");
    });
    document.addEventListener("click", (e) => {
      if (!e.target.closest(".header-search")) drop.classList.add("hidden");
    });
  }

  /* Router */
  function route() {
    if (!DATA) return;
    document.getElementById("wikiSidebar").classList.remove("open");
    const hash = location.hash || "#home";
    document.querySelectorAll(".nav-link").forEach((a) => a.classList.remove("active"));

    if (hash.startsWith("#scooter/")) {
      renderScooterArticle(hash.slice("#scooter/".length));
    } else if (hash === "#blueprints") {
      document.querySelector('[data-route="blueprints"]')?.classList.add("active");
      renderBlueprints();
    } else if (hash === "#manuals") {
      document.querySelector('[data-route="manuals"]')?.classList.add("active");
      renderManuals();
    } else if (hash === "#guides") {
      document.querySelector('[data-route="guides"]')?.classList.add("active");
      renderGuides();
    } else if (hash === "#gear") {
      document.querySelector('[data-route="gear"]')?.classList.add("active");
      renderGear();
    } else if (hash === "#dealers") {
      document.querySelector('[data-route="dealers"]')?.classList.add("active");
      renderDealers();
    } else {
      document.querySelector('[data-route="home"]')?.classList.add("active");
      renderHome();
    }
    window.scrollTo({ top: 0, behavior: "instant" });
  }

  async function init() {
    applyTheme();
    applyLang();

    document.getElementById("themeToggle").addEventListener("click", () => {
      theme = theme === "dark" ? "light" : "dark";
      localStorage.setItem("sc_wiki_theme", theme);
      applyTheme();
    });
    document.querySelectorAll(".lang-btn").forEach((btn) =>
      btn.addEventListener("click", () => {
        lang = btn.dataset.lang;
        localStorage.setItem("sc_wiki_lang", lang);
        applyLang();
        route();
      })
    );
    document.getElementById("menuToggle").addEventListener("click", () => {
      document.getElementById("wikiSidebar").classList.toggle("open");
    });
    document.querySelectorAll(".cat-link").forEach((btn) =>
      btn.addEventListener("click", () => {
        activeCat = btn.dataset.cat;
        document.querySelectorAll(".cat-link").forEach((b) => b.classList.toggle("active", b === btn));
        if (location.hash !== "#home") location.hash = "#home";
        else renderHome();
      })
    );

    document.getElementById("lightboxClose").addEventListener("click", closeLightbox);
    document.getElementById("lightboxBackdrop").addEventListener("click", closeLightbox);
    document.getElementById("pdfClose").addEventListener("click", closePdf);
    document.getElementById("pdfBackdrop").addEventListener("click", closePdf);
    document.addEventListener("keydown", (e) => {
      if (e.key === "Escape") {
        closeLightbox();
        closePdf();
      }
    });

    try {
      const resp = await fetch("wiki/wiki-data.json");
      DATA = await resp.json();
      buildSidebar();
      wireSearch();
      window.addEventListener("hashchange", route);
      route();
    } catch (err) {
      document.getElementById("wikiMain").innerHTML = `
        <div class="callout warn">
          <h4>Impossible de charger <code>wiki/wiki-data.json</code></h4>
          <p>Si vous ouvrez <code>index.html</code> directement en <code>file://</code>, lancez un petit serveur local (<code>python -m http.server 8000</code>) ou publiez sur <strong>GitHub Pages</strong>.</p>
        </div>`;
    }
  }

  init();
})();
