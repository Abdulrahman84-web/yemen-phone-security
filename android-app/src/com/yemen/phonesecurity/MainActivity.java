package com.yemen.phonesecurity;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;

public class MainActivity extends Activity {

    private TextView result;

    private TextView makeText(String value, int size) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(Color.WHITE);
        text.setGravity(Gravity.CENTER);
        text.setPadding(12, 18, 12, 18);
        return text;
    }

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(24, 32, 24, 32);
        root.setBackgroundColor(Color.rgb(12, 18, 32));

        TextView title = makeText("Yemen Phone Security", 26);
        title.setTextColor(Color.rgb(65, 210, 170));
        root.addView(title);

        root.addView(makeText("حماية هاتفك تبدأ بالفحص الأمني", 18));
        root.addView(makeText("لوحة الحماية المحلية", 20));

        result = makeText("حالة الفحص: لم يبدأ بعد", 16);
        root.addView(result);

        Button scan = new Button(this);
        scan.setText("فحص معلومات الجهاز");
        root.addView(scan);

        scan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String report =
                    "نتيجة الفحص المحلي\n\n" +
                    "الجهاز: " + Build.MODEL + "\n" +
                    "الشركة: " + Build.MANUFACTURER + "\n" +
                    "Android: " + Build.VERSION.RELEASE + "\n" +
                    "مستوى API: " + Build.VERSION.SDK_INT + "\n" +
                    "التحديث الأمني: " + Build.VERSION.SECURITY_PATCH +
                    "\n\nهذا فحص معلومات أساسي وليس كشفاً شاملاً للتجسس.";

                result.setText(report);
            }
        });

        root.addView(makeText("YEMEN PHONE SECURITY • الإصدار الأولي", 12));

        setContentView(root);
    }
}
