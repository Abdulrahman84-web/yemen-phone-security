import subprocess
from datetime import date, datetime, timezone
from pathlib import Path
import json

ROOT = Path(__file__).resolve().parent.parent

def read_property(name):
    try:
        result = subprocess.run(
            ["getprop", name],
            capture_output=True, text=True, timeout=3
        )
        return result.stdout.strip() or "غير متاح"
    except Exception:
        return "غير متاح"

def read_setting(namespace, name):
    try:
        result = subprocess.run(
            ["settings", "get", namespace, name],
            capture_output=True, text=True, timeout=3
        )
        value = result.stdout.strip()
        return value if value else "غير متاح"
    except Exception:
        return "غير متاح"

def check_security_patch(value):
    try:
        patch = date.fromisoformat(value)
        age = (date.today() - patch).days
        if age > 180:
            status = "قديم جداً"
        elif age > 90:
            status = "يحتاج تحديث"
        else:
            status = "حديث نسبياً"
        return {"date": value, "age_days": age, "status": status}
    except Exception:
        return {"date": value, "status": "تعذر التحقق"}

def run_audit():
    props = {
        "model": read_property("ro.product.model"),
        "manufacturer": read_property("ro.product.manufacturer"),
        "android_version": read_property("ro.build.version.release"),
        "build_id": read_property("ro.build.display.id"),
        "security_patch": read_property("ro.build.version.security_patch"),
        "verified_boot": read_property("ro.boot.verifiedbootstate"),
        "bootloader_locked": read_property("ro.boot.flash.locked"),
        "selinux_property": read_property("ro.build.selinux"),
    }

    settings = {
        "adb_enabled": read_setting("global", "adb_enabled"),
        "developer_options": read_setting("global", "development_settings_enabled"),
        "unknown_sources_global": read_setting("global", "install_non_market_apps"),
        "package_verifier": read_setting("global", "package_verifier_enable"),
    }

    boot = props["verified_boot"].lower()
    locked = props["bootloader_locked"]

    checks = {
        "verified_boot": {
            "value": props["verified_boot"],
            "status": "مؤشر جيد" if boot == "green" else "يحتاج مراجعة"
        },
        "bootloader": {
            "value": locked,
            "status": "مقفل" if locked == "1" else "غير مؤكد أو مفتوح"
        },
        "security_patch": check_security_patch(props["security_patch"]),
        "adb": {
            "value": settings["adb_enabled"],
            "status": "معطل" if settings["adb_enabled"] == "0"
                      else "مفعل أو غير معروف"
        },
        "package_verifier": {
            "value": settings["package_verifier"],
            "status": "مفعل" if settings["package_verifier"] == "1"
                      else "غير مؤكد"
        }
    }

    return {
        "project": "Yemen Phone Security",
        "scan_type": "Local Android Security Audit",
        "created_at": datetime.now(timezone.utc).isoformat(),
        "limitations": [
            "الفحص يعمل بصلاحيات Termux العادية دون Root.",
            "لا يستطيع فحص جميع التطبيقات أو ذاكرة النظام.",
            "لا يثبت غياب برامج التجسس المتقدمة.",
            "القيم غير المتاحة لا تعني وجود اختراق."
        ],
        "device": props,
        "settings": settings,
        "checks": checks
    }

def save_report(report):
    folder = ROOT / "reports"
    folder.mkdir(exist_ok=True)
    name = "audit-" + datetime.now().strftime("%Y%m%d-%H%M%S") + ".json"
    path = folder / name
    path.write_text(
        json.dumps(report, ensure_ascii=False, indent=2),
        encoding="utf-8"
    )
    return path
