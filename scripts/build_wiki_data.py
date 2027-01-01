#!/usr/bin/env python3
"""
Builds wiki/wiki-data.json from the live Android repository sources:
- app/src/main/java/com/example/data/catalog/ScooterCatalog.kt
- app/src/main/res/drawable/img_hero_*.jpg & img_blueprint_*.jpg
- packs/models/*.json
- manuals/manuals_index.json
- app/src/main/assets/dealers/morocco_points_de_vente.json

Run anytime after adding scooters, blueprints, heroes, or PDF manuals:
    python scripts/build_wiki_data.py
"""
import json
import os
import re
from datetime import datetime, timezone

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CATALOG_KT = os.path.join(ROOT, "app", "src", "main", "java", "com", "example", "data", "catalog", "ScooterCatalog.kt")
DRAWABLE_DIR = os.path.join(ROOT, "app", "src", "main", "res", "drawable")
PACKS_DIR = os.path.join(ROOT, "packs", "models")
MANUALS_IDX = os.path.join(ROOT, "manuals", "manuals_index.json")
DEALERS_JSON = os.path.join(ROOT, "app", "src", "main", "assets", "dealers", "morocco_points_de_vente.json")
OUT_JSON = os.path.join(ROOT, "wiki", "wiki-data.json")

OFFICIAL_PORTALS = {
    "KYMCO": {
        "name": "KYMCO Maroc (Culture Moto) & Global Manuals",
        "portal_url": "https://culturemoto.ma/marque-kymco/",
        "manual_portal": "https://www.kymco.com.cy/",
        "country": "Taiwan",
    },
    "SYM": {
        "name": "SYM Maroc & SYM Global Manuals",
        "portal_url": "https://symaroc.com/modeles/",
        "manual_portal": "https://www.sym-global.com/",
        "country": "Taiwan",
    },
    "HONDA": {
        "name": "Honda Motopub Global Owner's Manuals",
        "portal_url": "https://www.hondamotopub.com/",
        "manual_portal": "https://www.hondamotopub.com/",
        "country": "Japan",
    },
    "YAMAHA": {
        "name": "Yamaha Motor Official Owner's Manual Library",
        "portal_url": "https://www.yamaha-motor.eu/eu/en/service-support/owner-manuals/",
        "manual_portal": "https://www.yamaha-motor.eu/eu/en/service-support/owner-manuals/",
        "country": "Japan",
    },
    "CFMOTO": {
        "name": "CFMOTO Maroc Official Portal",
        "portal_url": "https://cfmoto.ma/modeles/motocycle/scooter/150-aura",
        "manual_portal": "https://www.cfmoto.com/",
        "country": "China",
    },
    "ZONTES": {
        "name": "Zontes Official Owner's Manual Library",
        "portal_url": "https://www.zontes.co.th/owner-manual/",
        "manual_portal": "https://www.zontes.co.th/owner-manual/",
        "country": "China",
    },
    "YADEA": {
        "name": "Yadea Maroc (Culture Moto) & Electric Support",
        "portal_url": "https://culturemoto.ma/product-category/yadea/",
        "manual_portal": "https://www.yadea.com/",
        "country": "China",
    },
    "TAILG": {
        "name": "TAILG Electric Mobility Support",
        "portal_url": "https://www.tailg.com.cn/",
        "manual_portal": "https://www.tailg.com.cn/",
        "country": "China",
    },
    "VOGE": {
        "name": "VOGE Maroc & VOGE Official Owner Manuals",
        "portal_url": "https://www.vogemorocco.com/",
        "manual_portal": "https://vogemanuals.com/",
        "country": "China",
    },
}

# Verified Morocco brand-new indicative prices (MAD / DH) — fallback if Pass 7 hasn't merged yet
FALLBACK_PRICES_MAD = {
    "kymco_agility_50": 16500, "kymco_agility_125": 19500, "kymco_agility_city_125": 21500,
    "kymco_like_125": 24500, "kymco_sky_town_125_abs": 34900, "kymco_people_s_125": 38500,
    "kymco_xtown_125": 46900, "kymco_xtown_ct_300": 58900, "kymco_xtown_300": 62900,
    "kymco_dtx_300": 67900, "kymco_ak_550": 138900,
    "sym_orbit_2_50": 14500, "sym_dx_50": 14900, "sym_xpro_50": 15590, "sym_fiddle_3_50": 16000,
    "sym_symphony_s_50": 16500, "sym_symphony_st_50": 18500, "sym_jet_14_50": 19900,
    "sym_symphony_s_125": 18000, "sym_symphony_sr_125": 18500, "sym_fiddle_125": 19500,
    "sym_jet_14_125": 19900, "sym_symphony_st_125": 22500, "sym_symphony_st_200_new": 28000,
    "sym_jet_x_125": 33000, "sym_cruisym_125": 34900, "sym_adx_125": 35900,
    "sym_husky_adv_200": 35000, "sym_joyride_300": 45000, "sym_husky_adv_300": 55000,
    "sym_cruisym_300": 69000, "sym_adx_tg_400": 85000, "sym_maxsym_tl_508": 107000,
    "honda_pcx_125": 38000, "honda_sh125i": 49900, "honda_forza_125": 59000,
    "honda_sh350i": 74000, "honda_adv_350": 82000, "honda_xadv_750": 182000,
    "yamaha_neos_50": 27000, "yamaha_aerox_50": 31000, "yamaha_nmax_125": 39900,
    "yamaha_nmax_155": 49900, "yamaha_xmax_125": 59000, "yamaha_xmax_300": 84000,
    "yamaha_tmax_560": 168000,
    "zontes_125_dm": 35900, "zontes_350_dm": 47500, "zontes_350_e": 50900,
    "yadea_u3": 6500, "yadea_rn": 9500, "yadea_e8s": 14200, "yadea_owin": 14900,
    "yadea_velax": 15500, "yadea_m6": 16500, "yadea_g5": 18900,
    "tailg_d3000": 15700, "tailg_nova": 16000,
    "cfmoto_150_aura": None,
    "voge_sr16_200": 34000, "voge_sr3": 45000, "voge_450x": None,
}

def extract_blocks(text):
    """Extract top-level ScooterSpec(...) constructor call blocks with balanced parens."""
    blocks = []
    idx = 0
    needle = "ScooterSpec("
    while True:
        pos = text.find(needle, idx)
        if pos == -1:
            break
        # skip data class definition
        before = text[max(0, pos - 20):pos]
        if "class " in before:
            idx = pos + len(needle)
            continue
        depth = 0
        i = pos + len("ScooterSpec")
        in_str = False
        esc = False
        while i < len(text):
            ch = text[i]
            if in_str:
                if esc:
                    esc = False
                elif ch == "\\":
                    esc = True
                elif ch == '"':
                    in_str = False
            else:
                if ch == '"':
                    in_str = True
                elif ch == "(":
                    depth += 1
                elif ch == ")":
                    depth -= 1
                    if depth == 0:
                        blocks.append(text[pos:i + 1])
                        idx = i + 1
                        break
            i += 1
        else:
            break
    return blocks

def grab_str(block, field):
    m = re.search(rf'\b{field}\s*=\s*"((?:\\.|[^"\\])*)"', block)
    if not m:
        return ""
    return m.group(1).replace('\\"', '"').replace("\\n", "\n")

def grab_int(block, field):
    m = re.search(rf'\b{field}\s*=\s*(-?\d[\d_]*)', block)
    return int(m.group(1).replace("_", "")) if m else None

def grab_float(block, field):
    m = re.search(rf'\b{field}\s*=\s*(-?\d+(?:\.\d+)?)', block)
    return float(m.group(1)) if m else None

def grab_bool(block, field):
    m = re.search(rf'\b{field}\s*=\s*(true|false)', block)
    return m.group(1) == "true" if m else False

def grab_drawable(block, field):
    m = re.search(rf'\b{field}\s*=\s*R\.drawable\.([a-z0-9_]+)', block)
    return m.group(1) if m else None

def find_drawable_file(res_name, all_drawables):
    if not res_name:
        return None
    for ext in (".jpg", ".png", ".webp"):
        fname = res_name + ext
        if fname in all_drawables:
            return f"app/src/main/res/drawable/{fname}"
    return None

def auto_find_art(model_id, kind, all_drawables):
    # kind is "hero" or "blueprint"
    prefix = f"img_{kind}_{model_id}"
    for fname in sorted(all_drawables):
        if fname.startswith(prefix + ".") or fname.startswith(prefix + "_"):
            return f"app/src/main/res/drawable/{fname}"
    # also handle sym_orbit_2 vs sym_orbit_2_50
    short_id = re.sub(r"_50$", "", model_id)
    if short_id != model_id:
        prefix2 = f"img_{kind}_{short_id}"
        for fname in sorted(all_drawables):
            if fname.startswith(prefix2 + ".") or fname.startswith(prefix2 + "_"):
                return f"app/src/main/res/drawable/{fname}"
    return None

def parse_maintenance_items(block):
    items = []
    for m in re.finditer(r'MaintenanceGuideItem\(([\s\S]*?)\)', block):
        sub = m.group(1)
        items.append({
            "title": grab_str(sub, "title"),
            "intervalKm": grab_float(sub, "intervalKm"),
            "intervalDays": grab_int(sub, "intervalDays"),
            "action": grab_str(sub, "action"),
            "details": grab_str(sub, "details"),
        })
    return items

def main():
    with open(CATALOG_KT, "r", encoding="utf-8") as f:
        kt = f.read()

    all_drawables = set(os.listdir(DRAWABLE_DIR))
    manuals_list = []
    if os.path.exists(MANUALS_IDX):
        with open(MANUALS_IDX, "r", encoding="utf-8") as f:
            manuals_list = json.load(f).get("manuals", [])

    # Map model_id -> matching manuals
    manuals_by_model = {}
    for m in manuals_list:
        local_abs = os.path.join(ROOT, m["local_path"].replace("/", os.sep))
        if not os.path.exists(local_abs):
            continue
        m["size_mb"] = round(os.path.getsize(local_abs) / (1024 * 1024), 2)
        for mid in m.get("model_ids", []):
            manuals_by_model.setdefault(mid, []).append(m)

    # Available offline packs
    packs = {}
    if os.path.isdir(PACKS_DIR):
        for fn in os.listdir(PACKS_DIR):
            if fn.endswith(".json"):
                mid = fn[:-5]
                packs[mid] = f"packs/models/{fn}"

    scooters = []
    for block in extract_blocks(kt):
        mid = grab_str(block, "id")
        if not mid:
            continue
        bm = re.search(r'\bbrand\s*=\s*ScooterBrand\.([A-Z0-9_]+)', block)
        brand = bm.group(1) if bm else "OTHER"
        model = grab_str(block, "model")
        pw_m = re.search(r'\bpowertrain\s*=\s*PowertrainType\.([A-Z]+)', block)
        powertrain = pw_m.group(1) if pw_m else "THERMAL"
        is_electric = powertrain == "ELECTRIC"

        hero_res = grab_drawable(block, "heroImageRes")
        bp_res = grab_drawable(block, "blueprintRes")
        hero_path = find_drawable_file(hero_res, all_drawables) or auto_find_art(mid, "hero", all_drawables)
        bp_path = find_drawable_file(bp_res, all_drawables) or auto_find_art(mid, "blueprint", all_drawables)
        has_dedicated_hero = hero_path is not None and "img_scooter_hero_" not in hero_path
        has_dedicated_bp = bp_path is not None and "img_scooter_specs_moto_" not in bp_path

        cooling = grab_str(block, "cooling")
        brake_spec = grab_str(block, "brakeFluidSpec")
        notes = grab_str(block, "notes")
        cc = grab_int(block, "engineCc") or 0
        kw = grab_float(block, "motorPowerKw")

        is_efi = (not is_electric) and (
            grab_bool(block, "hasEfi") or "efi" in cooling.lower() or "injection" in cooling.lower() or "efi" in notes.lower()
        )
        is_liquid = (not is_electric) and ("liquid" in cooling.lower())
        is_abs = grab_bool(block, "hasDualDiscAbs") or ("abs" in brake_spec.lower() and "drum" not in brake_spec.lower())
        is_tcs = grab_bool(block, "hasTcs") or ("tcs" in brake_spec.lower() or "tcs" in notes.lower())
        is_hstc = grab_bool(block, "hasHstc") or ("hstc" in brake_spec.lower() or "hstc" in notes.lower())

        price_mad = grab_int(block, "indicativeNewPriceMad")
        if price_mad is None and mid in FALLBACK_PRICES_MAD:
            price_mad = FALLBACK_PRICES_MAD[mid]

        category = (
            "electric" if is_electric else
            "50cc" if cc <= 50 else
            "125cc" if cc <= 200 else
            "maxi"
        )

        # Merge extra maintenance items from offline pack if block has none
        maint = parse_maintenance_items(block)
        pack_path = packs.get(mid)
        if not maint and pack_path:
            try:
                with open(os.path.join(ROOT, pack_path.replace("/", os.sep)), "r", encoding="utf-8") as pf:
                    pdata = json.load(pf)
                    maint = pdata.get("maintenanceSchedule") or pdata.get("maintenanceGuide") or []
            except Exception:
                pass

        scooters.append({
            "id": mid,
            "brand": brand,
            "model": model,
            "fullName": f"{brand.title() if brand not in ('SYM','KYMCO','CFMOTO','TAILG') else brand} {model}",
            "yearFrom": grab_int(block, "yearFrom"),
            "yearTo": grab_int(block, "yearTo"),
            "category": category,
            "powertrain": powertrain,
            "isElectric": is_electric,
            "engineCc": cc,
            "motorPowerKw": kw,
            "batteryVoltageV": grab_int(block, "batteryVoltageV"),
            "batteryCapacityAh": grab_int(block, "batteryCapacityAh"),
            "batteryChemistry": grab_str(block, "batteryChemistry"),
            "estimatedRangeKm": grab_int(block, "estimatedRangeKm"),
            "chargeTimeHours": grab_str(block, "chargeTimeHours"),
            "maxSpeedKmh": grab_int(block, "maxSpeedKmh"),
            "cooling": cooling,
            "tankCapacityLiters": grab_float(block, "tankCapacityLiters"),
            "engineOilCapacity": grab_str(block, "engineOilCapacity"),
            "engineOilSpec": grab_str(block, "engineOilSpec"),
            "gearOilSpec": grab_str(block, "gearOilSpec"),
            "sparkPlug": grab_str(block, "sparkPlug"),
            "frontTireSize": grab_str(block, "frontTireSize"),
            "rearTireSize": grab_str(block, "rearTireSize"),
            "tirePressureNote": grab_str(block, "tirePressureNote"),
            "brakeFluidSpec": brake_spec,
            "batterySpec": grab_str(block, "batterySpec"),
            "fuseSpec": grab_str(block, "fuseSpec"),
            "powerTorque": grab_str(block, "powerTorque"),
            "dimensionsWeight": grab_str(block, "dimensionsWeight"),
            "fuelRecommendation": grab_str(block, "fuelRecommendation"),
            "sourceLabel": grab_str(block, "sourceLabel"),
            "passportScheduleNote": grab_str(block, "passportScheduleNote"),
            "notes": notes,
            "indicativeNewPriceMad": price_mad,
            "badges": {
                "efi": is_efi,
                "liquid": is_liquid,
                "abs": is_abs,
                "tcs": is_tcs,
                "hstc": is_hstc,
                "cyclomoteur": (is_electric and (kw or 0) <= 4.0) or (not is_electric and 1 <= cc <= 50),
            },
            "heroImage": hero_path or "app/src/main/res/drawable/img_scooter_hero_1798421209720.jpg",
            "blueprintImage": bp_path or "app/src/main/res/drawable/img_scooter_specs_moto_1798487209440.jpg",
            "hasDedicatedHero": has_dedicated_hero,
            "hasDedicatedBlueprint": has_dedicated_bp,
            "packPath": pack_path,
            "manuals": manuals_by_model.get(mid, []),
            "officialPortal": OFFICIAL_PORTALS.get(brand, {}),
            "maintenanceGuide": maint,
        })

    # Add pack-only models not yet in ScooterCatalog.kt (e.g. VOGE SR16 200 / SR3 / 450X)
    known_ids = {s["id"] for s in scooters}
    for mid, ppath in sorted(packs.items()):
        if mid in known_ids:
            continue
        try:
            with open(os.path.join(ROOT, ppath.replace("/", os.sep)), "r", encoding="utf-8") as pf:
                p = json.load(pf)
        except Exception:
            continue
        if "specs" not in p or "brand" not in p:
            continue
        sp = p["specs"]
        brand = str(p["brand"]).upper()
        cc = int(sp.get("engineCc") or 0)
        hero = auto_find_art(mid, "hero", all_drawables)
        bp = auto_find_art(mid, "blueprint", all_drawables)
        ref_img = None
        ref_dir = os.path.join(ROOT, "assets-source", brand.lower())
        if os.path.isdir(ref_dir):
            for fn in sorted(os.listdir(ref_dir)):
                if fn.startswith(mid):
                    ref_img = f"assets-source/{brand.lower()}/{fn}"
                    break
        brakes = sp.get("brakes", "")
        scooters.append({
            "id": mid, "brand": brand, "model": p.get("model", mid), "fullName": f"{brand} {p.get('model', mid)}",
            "yearFrom": None, "yearTo": None,
            "category": "50cc" if cc <= 50 else "125cc" if cc <= 200 else "maxi",
            "powertrain": "THERMAL", "isElectric": False, "engineCc": cc, "motorPowerKw": None,
            "cooling": sp.get("engineType", ""), "tankCapacityLiters": sp.get("fuelTankLiters"),
            "engineOilCapacity": f"{sp.get('engineOilChangeMl', '')} ml" if sp.get("engineOilChangeMl") else "",
            "engineOilSpec": sp.get("engineOilSpec", ""), "gearOilSpec": sp.get("gearOilSpec", ""),
            "sparkPlug": sp.get("sparkPlug", ""), "frontTireSize": sp.get("frontTire", ""),
            "rearTireSize": sp.get("rearTire", ""), "tirePressureNote": "", "brakeFluidSpec": brakes,
            "fuseSpec": sp.get("fuses", ""), "powerTorque": f"{sp.get('power', '')} / {sp.get('torque', '')}",
            "dimensionsWeight": f"{sp.get('dimensionsMm', '')} {sp.get('weightKg', '')} kg".strip(),
            "sourceLabel": p.get("priceSource", ""), "passportScheduleNote": p.get("breakInGuide", ""),
            "notes": sp.get("equipment", ""),
            "indicativeNewPriceMad": p.get("indicativeNewPriceMad", FALLBACK_PRICES_MAD.get(mid)),
            "badges": {"efi": "EFI" in sp.get("engineType", ""), "liquid": "liquid" in sp.get("engineType", "").lower(),
                       "abs": "ABS" in brakes, "tcs": "TCS" in brakes, "hstc": False, "cyclomoteur": False},
            "heroImage": hero or ref_img or "app/src/main/res/drawable/img_scooter_hero_1798421209720.jpg",
            "blueprintImage": bp or "app/src/main/res/drawable/img_scooter_specs_moto_1798487209440.jpg",
            "hasDedicatedHero": bool(hero), "hasDedicatedBlueprint": bool(bp),
            "packPath": ppath, "manuals": manuals_by_model.get(mid, []),
            "officialPortal": OFFICIAL_PORTALS.get(brand, {}),
            "maintenanceGuide": p.get("maintenanceSchedule", []),
        })

    # Load Moroccan dealers
    dealers = []
    if os.path.exists(DEALERS_JSON):
        with open(DEALERS_JSON, "r", encoding="utf-8") as f:
            raw_d = json.load(f)
            dealers = raw_d if isinstance(raw_d, list) else raw_d.get("points_de_vente") or raw_d.get("dealers") or []

    # Clean manuals list (only existing files)
    clean_manuals = [
        m for m in manuals_list
        if os.path.exists(os.path.join(ROOT, m["local_path"].replace("/", os.sep)))
    ]

    output = {
        "generatedAt": datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ"),
        "stats": {
            "totalScooters": len(scooters),
            "dedicatedHeroes": sum(1 for s in scooters if s["hasDedicatedHero"]),
            "dedicatedBlueprints": sum(1 for s in scooters if s["hasDedicatedBlueprint"]),
            "offlinePacks": len(packs),
            "savedManualPdfs": len(clean_manuals),
            "moroccoDealers": len(dealers),
        },
        "brands": OFFICIAL_PORTALS,
        "scooters": scooters,
        "manuals": clean_manuals,
        "dealers": dealers,
    }

    os.makedirs(os.path.dirname(OUT_JSON), exist_ok=True)
    with open(OUT_JSON, "w", encoding="utf-8") as f:
        json.dump(output, f, indent=2, ensure_ascii=False)

    print("Built wiki/wiki-data.json:", json.dumps(output["stats"], indent=2))

if __name__ == "__main__":
    main()
