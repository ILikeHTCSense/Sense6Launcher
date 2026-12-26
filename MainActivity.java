package com.maddex.sense6launcher;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MainActivity extends Activity {

    private View appDrawerOverlay;
    private GridView appGrid;
    private List<AppInfo> appList = new ArrayList<>();
    private PackageManager pm;

    static class AppInfo {
        String label;
        String packageName;
        Drawable icon;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        pm = getPackageManager();
        appDrawerOverlay = findViewById(R.id.appDrawerOverlay);
        appGrid = findViewById(R.id.appGrid);

        findViewById(R.id.btnAppDrawer).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                appDrawerOverlay.setVisibility(View.VISIBLE);
            }
        });

        findViewById(R.id.btnCloseDrawer).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                appDrawerOverlay.setVisibility(View.GONE);
            }
        });

        loadApps();

        appGrid.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent launchIntent = pm.getLaunchIntentForPackage(appList.get(position).packageName);
                if (launchIntent != null) {
                    startActivity(launchIntent);
                    appDrawerOverlay.setVisibility(View.GONE);
                }
            }
        });
    }

    private void loadApps() {
        appList.clear();
        Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
        mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> resolvedApps = pm.queryIntentActivities(mainIntent, 0);

        for (ResolveInfo info : resolvedApps) {
            AppInfo app = new AppInfo();
            app.label = info.loadLabel(pm).toString();
            app.packageName = info.activityInfo.packageName;
            app.icon = info.loadIcon(pm);
            appList.add(app);
        }

        Collections.sort(appList, new Comparator<AppInfo>() {
            @Override
            public int compare(AppInfo a, AppInfo b) {
                return a.label.compareToIgnoreCase(b.label);
            }
        });

        appGrid.setAdapter(new AppAdapter());
    }

    @Override
    public void onBackPressed() {
        if (appDrawerOverlay.getVisibility() == View.VISIBLE) {
            appDrawerOverlay.setVisibility(View.GONE);
        }
    }

    private class AppAdapter extends BaseAdapter {
        @Override
        public int getCount() { return appList.size(); }

        @Override
        public Object getItem(int position) { return appList.get(position); }

        @Override
        public long getItemId(int position) { return position; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(MainActivity.this)
                        .inflate(R.layout.item_app, parent, false);
            }
            AppInfo app = appList.get(position);
            ImageView icon = convertView.findViewById(R.id.appIcon);
            TextView label = convertView.findViewById(R.id.appLabel);
            icon.setImageDrawable(app.icon);
            label.setText(app.label);
            return convertView;
        }
    }
}
