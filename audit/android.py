from core.engine import run_audit, save_report

def execute():
    report = run_audit()
    path = save_report(report)

    print("\n===== YEMEN PHONE SECURITY AUDIT =====")
    print("Device:", report["device"]["model"])
    print("Android:", report["device"]["android_version"])
    print("Verified Boot:", report["checks"]["verified_boot"]["status"])
    print("Bootloader:", report["checks"]["bootloader"]["status"])
    print("Security Patch:", report["checks"]["security_patch"]["status"])
    print("ADB:", report["checks"]["adb"]["status"])
    print("Package Verifier:", report["checks"]["package_verifier"]["status"])
    print("\nReport saved:", path)
    print("\nImportant: This is a limited local audit, not spyware detection.")
    return report
