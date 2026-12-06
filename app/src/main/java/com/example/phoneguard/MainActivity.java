package com.example.phoneguard;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MainActivity extends Activity {

    static class Item {
        String name;
        String pkg;
        int score;
        String text;
    }

    @Override
    protected void onResume() {
        super.onResume();
        build();
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private void build() {
        ScrollView sv = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(24), dp(16), dp(24));
        sv.addView(root);

        TextView title = new TextView(this);
        title.setText("Phone Guard");
        title.setTextSize(26);
        title.setTextColor(Color.BLACK);
        root.addView(title);

        List<Item> items = scan();

        TextView sub = new TextView(this);
        sub.setText("Программ с опасными доступами: " + items.size()
                + "\nСверху самые опасные");
        sub.setTextSize(15);
        sub.setPadding(0, dp(4), 0, dp(12));
        root.addView(sub);

        for (final Item it : items) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(12), dp(12), dp(12), dp(12));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, dp(10));
            card.setLayoutParams(lp);

            int bg;
            if (it.score >= 5) bg = Color.parseColor("#FFD9D9");
            else if (it.score >= 3) bg = Color.parseColor("#FFEBCC");
            else bg = Color.parseColor("#EEEEEE");
            card.setBackgroundColor(bg);

            TextView name = new TextView(this);
            name.setText(it.name);
            name.setTextSize(18);
            name.setTextColor(Color.BLACK);
            card.addView(name);

            TextView perms = new TextView(this);
            perms.setText(it.text);
            perms.setTextSize(15);
            perms.setTextColor(Color.DKGRAY);
            card.addView(perms);

            Button btn = new Button(this);
            btn.setText("Открыть настройки");
            btn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    i.setData(Uri.parse("package:" + it.pkg));
                    startActivity(i);
                }
            });
            card.addView(btn);

            root.addView(card);
        }

        setContentView(sv);
    }

    private List<Item> scan() {
        List<Item> result = new ArrayList<Item>();
        PackageManager pm = getPackageManager();
        List<PackageInfo> packages = pm.getInstalledPackages(PackageManager.GET_PERMISSIONS);

        for (PackageInfo p : packages) {
            if (p.applicationInfo == null) continue;
            if ((p.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0) continue;
            if (p.packageName.equals(getPackageName())) continue;
            if (p.requestedPermissions == null || p.requestedPermissionsFlags == null) continue;

            int score = 0;
            StringBuilder sb = new StringBuilder();

            for (int i = 0; i < p.requestedPermissions.length; i++) {
                boolean granted = (p.requestedPermissionsFlags[i]
                        & PackageInfo.REQUESTED_PERMISSION_GRANTED) != 0;
                if (!granted) continue;

                String perm = p.requestedPermissions[i];
                if (perm.equals("android.permission.RECORD_AUDIO")) {
                    score += 3;
                    sb.append("🎤 Микрофон\n");
                } else if (perm.equals("android.permission.CAMERA")) {
                    score += 2;
                    sb.append("📷 Камера\n");
                } else if (perm.equals("android.permission.ACCESS_FINE_LOCATION")) {
                    score += 2;
                    sb.append("📍 Точное местоположение\n");
                } else if (perm.equals("android.permission.ACCESS_BACKGROUND_LOCATION")) {
                    score += 2;
                    sb.append("📍 Местоположение в фоне\n");
                } else if (perm.equals("android.permission.READ_SMS")) {
                    score += 3;
                    sb.append("💬 Чтение СМС\n");
                } else if (perm.equals("android.permission.READ_CALL_LOG")) {
                    score += 2;
                    sb.append("📞 Журнал звонков\n");
                } else if (perm.equals("android.permission.READ_CONTACTS")) {
                    score += 1;
                    sb.append("👤 Контакты\n");
                }
            }

            if (score > 0) {
                Item it = new Item();
                it.name = pm.getApplicationLabel(p.applicationInfo).toString();
                it.pkg = p.packageName;
                it.score = score;
                it.text = sb.toString().trim();
                result.add(it);
            }
        }

        Collections.sort(result, new Comparator<Item>() {
            @Override
            public int compare(Item a, Item b) {
                return b.score - a.score;
            }
        });
        return result;
    }
}
