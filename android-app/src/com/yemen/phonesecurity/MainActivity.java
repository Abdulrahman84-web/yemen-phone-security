package com.yemen.phonesecurity;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Build;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {

    private final int BG = Color.rgb(10, 16, 30);
    private final int CARD = Color.rgb(21, 31, 49);
    private final int GREEN = Color.rgb(52, 211, 153);
    private final int WHITE = Color.WHITE;
    private LinearLayout root;
    private TextView status;
    private TextView result;
    private SharedPreferences prefs;

    private int dp(int value) {
        return (int)(value * getResources().getDisplayMetrics().density);
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.RIGHT);
        t.setPadding(dp(8), dp(8), dp(8), dp(8));
        return t;
    }

    private LinearLayout card() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(14), dp(12), dp(14), dp(12));
        box.setBackgroundColor(CARD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            -1, -2
        );
        lp.setMargins(0, dp(7), 0, dp(7));
        root.addView(box, lp);
        return box;
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(WHITE);
        b.setAllCaps(false);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(
                Color.rgb(25, 120, 100)
            )
        );
        return b;
    }

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        prefs = getSharedPreferences("yps_data", MODE_PRIVATE);

        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(18), dp(18), dp(24));
        root.setBackgroundColor(BG);
        scroll.setBackgroundColor(BG);
        scroll.addView(root);

        TextView title = text("YEMEN PHONE SECURITY", 23, GREEN);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        TextView subtitle = text("مركز حماية الهاتف وإدارة الفحوصات", 15, WHITE);
        subtitle.setGravity(Gravity.CENTER);
        root.addView(subtitle);

        LinearLayout overview = card();
        overview.addView(text("حالة الحماية", 18, GREEN));
        status = text("لم يتم إجراء فحص بعد", 16, WHITE);
        overview.addView(status);
        overview.addView(text(
            "الحالة تتحدد بناءً على نتائج الفحص المحلي، ولا تعني ضمان خلو الهاتف من كل التهديدات.",
            12, Color.LTGRAY
        ));

        LinearLayout scanCard = card();
        scanCard.addView(text("الفحص الأمني", 18, GREEN));
        scanCard.addView(text(
            "تحقق من بعض إعدادات Android ومستوى التحديث الأمني.",
            14, WHITE
        ));

        Button scan = button("ابدأ الفحص الأمني الآن");
        scanCard.addView(scan);
        scan.setOnClickListener(v -> runSecurityScan());

        LinearLayout reports = card();
        reports.addView(text("التقارير", 18, GREEN));
        result = text("لا توجد تقارير محفوظة حتى الآن.", 14, WHITE);
        reports.addView(result);

        Button showReport = button("عرض آخر تقرير");
        reports.addView(showReport);
        showReport.setOnClickListener(v -> {
            String saved = prefs.getString("last_report", "");
            result.setText(saved.isEmpty()
                ? "لا يوجد تقرير محفوظ. ابدأ الفحص أولاً."
                : saved);
        });

        LinearLayout history = card();
        history.addView(text("سجل الفحوصات", 18, GREEN));
        int count = prefs.getInt("scan_count", 0);
        history.addView(text("عدد الفحوصات المنفذة: " + count, 14, WHITE));
        history.addView(text(
            "يتم حفظ آخر تقرير وعدد الفحوصات على هذا الهاتف.",
            12, Color.LTGRAY
        ));

        LinearLayout about = card();
        about.addView(text("حول التطبيق", 18, GREEN));
        about.addView(text("Yemen Phone Security • الإصدار 1.1", 14, WHITE));
        about.addView(text(
            "الفحص يعمل بصلاحيات التطبيق العادية دون Root. لا يستطيع إثبات غياب برامج التجسس المتقدمة.",
            12, Color.LTGRAY
        ));

        setContentView(scroll);
    }

    private void runSecurityScan() {
        StringBuilder report = new StringBuilder();
        int issues = 0;

        report.append("تقرير الفحص الأمني المحلي\n");
        report.append("التاريخ: ").append(
            new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                .format(new Date())
        ).append("\n\n");

        report.append("الجهاز: ").append(Build.MODEL).append("\n");
        report.append("الشركة: ").append(Build.MANUFACTURER).append("\n");
        report.append("إصدار Android: ").append(Build.VERSION.RELEASE).append("\n");
        report.append("مستوى API: ").append(Build.VERSION.SDK_INT).append("\n\n");

        String patch = Build.VERSION.SECURITY_PATCH;
        report.append("التحديث الأمني: ").append(patch).append("\n");

        try {
            Date patchDate = new SimpleDateFormat(
                "yyyy-MM-dd", Locale.US
            ).parse(patch);

            long age = (System.currentTimeMillis() - patchDate.getTime())
                / (1000L * 60 * 60 * 24);

            report.append("عمر التحديث بالأيام: ").append(age).append("\n");

            if (age > 180) {
                report.append("النتيجة: التحديث قديم جداً\n");
                issues++;
            } else if (age > 90) {
                report.append("النتيجة: يوصى بتحديث النظام\n");
                issues++;
            } else {
                report.append("النتيجة: التحديث حديث نسبياً\n");
            }
        } catch (Exception e) {
            report.append("تعذر تحليل تاريخ التحديث\n");
        }

        int adb = Settings.Global.getInt(
            getContentResolver(), Settings.Global.ADB_ENABLED, -1
        );

        int dev = Settings.Global.getInt(
            getContentResolver(),
            Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, -1
        );

        int verifier = Settings.Global.getInt(
            getContentResolver(), "package_verifier_enable", -1
        );

        report.append("\nإعدادات الأمان:\n");

        report.append("تصحيح USB (ADB): ");
        if (adb == 0) {
            report.append("معطل\n");
        } else if (adb == 1) {
            report.append("مفعل - راجع الحاجة إليه\n");
            issues++;
        } else {
            report.append("غير متاح\n");
        }

        report.append("خيارات المطور: ");
        if (dev == 0) {
            report.append("معطلة\n");
        } else if (dev == 1) {
            report.append("مفعلة\n");
        } else {
            report.append("غير متاحة\n");
        }

        report.append("التحقق من التطبيقات: ");
        if (verifier == 1) {
            report.append("مفعل\n");
        } else if (verifier == 0) {
            report.append("معطل - يوصى بمراجعته\n");
            issues++;
        } else {
            report.append("غير معروف\n");
        }

        report.append("\nالملاحظات:\n");
        report.append("- هذا فحص إعدادات محلي محدود.\n");
        report.append("- لا يفحص جميع التطبيقات أو ملفات النظام.\n");
        report.append("- عدم وجود نتائج خطيرة لا يثبت خلو الهاتف من التجسس.\n");

        String finalReport = report.toString();

        prefs.edit()
            .putString("last_report", finalReport)
            .putInt("scan_count", prefs.getInt("scan_count", 0) + 1)
            .apply();

        status.setText(
            issues == 0
                ? "اكتمل الفحص: لم تظهر مؤشرات واضحة في الاختبارات المحدودة."
                : "اكتمل الفحص: توجد " + issues + " ملاحظة تحتاج إلى مراجعة."
        );

        result.setText(finalReport);

        new AlertDialog.Builder(this)
            .setTitle("اكتمل الفحص الأمني")
            .setMessage("تم حفظ التقرير محلياً. يمكنك عرضه من قسم التقارير.")
            .setPositiveButton("حسناً", null)
            .show();
    }
}
