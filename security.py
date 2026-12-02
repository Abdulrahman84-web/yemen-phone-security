import os
import json
import socket
import platform
import subprocess
from datetime import datetime

BASE = os.path.expanduser("~/phone-security")
REPORTS = os.path.join(BASE, "reports")

def run(cmd):
    try:
        return subprocess.check_output(
            cmd, stderr=subprocess.STDOUT,
            text=True, timeout=15
        ).strip()
    except Exception as e:
        return "غير متاح: " + str(e)

def main():
    report = {
        "tool": "Yemen Phone Security",
        "date": datetime.now().isoformat(),
        "device_architecture": platform.machine(),
        "python": platform.python_version(),
        "android": run(["getprop", "ro.build.version.release"]),
        "security_patch": run(["getprop", "ro.build.version.security_patch"]),
        "device_model": run(["getprop", "ro.product.model"]),
        "manufacturer": run(["getprop", "ro.product.manufacturer"]),
        "selinux": run(["getenforce"]),
        "termux_user": os.getenv("USER", "unknown"),
        "network_dns": run(["getprop", "net.dns1"]),
        "storage": run(["df", "-h", os.path.expanduser("~")])
    }

    filename = os.path.join(
        REPORTS,
        "security-" + datetime.now().strftime("%Y%m%d-%H%M%S") + ".json"
    )

    os.makedirs(REPORTS, exist_ok=True)
    with open(filename, "w") as f:
        json.dump(report, f, ensure_ascii=False, indent=2)

    print("\n===== YEMEN PHONE SECURITY =====")
    for key, value in report.items():
        print(f"\n{key}: {value}")
    print("\nتم حفظ التقرير:")
    print(filename)

if __name__ == "__main__":
    main()
