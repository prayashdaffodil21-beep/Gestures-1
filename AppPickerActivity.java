
package com.helix.app.gesture;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AppPickerActivity extends Activity {

    private final ArrayList<ApplicationInfo> installedApps =
            new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ListView listView = new ListView(this);

        PackageManager pm = getPackageManager();

        List<ApplicationInfo> apps =
                pm.getInstalledApplications(PackageManager.GET_META_DATA);

        Collections.sort(apps, (a, b) ->
                pm.getApplicationLabel(a).toString()
                .compareToIgnoreCase(
                pm.getApplicationLabel(b).toString()));

        ArrayList<String> names = new ArrayList<>();

        for (ApplicationInfo app : apps) {
            if (pm.getLaunchIntentForPackage(app.packageName) != null) {
                installedApps.add(app);
                names.add(pm.getApplicationLabel(app).toString());
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                names
        );

        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {

            ApplicationInfo selected = installedApps.get(position);

            Intent result = new Intent();
            result.putExtra("packageName", selected.packageName);

            setResult(RESULT_OK, result);
            finish();
        });

        setContentView(listView);
    }
}
