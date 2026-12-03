package m.o;

import android.app.Activity;
import android.content.*;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;

public class H extends Activity {
    static final String[] ITEMS = {"Alarm", "App Manager", "Files", "SMS"};

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        ListView lv = new ListView(this);
        lv.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, ITEMS));
        lv.setOnItemClickListener((p, v, pos, id) -> {
            if (pos == 0) {
                A.set(this);
                Toast.makeText(this, "6:30 & 7:30 Set", Toast.LENGTH_SHORT).show();
            } else if (pos == 1) {
                openApps();
            } else if (pos == 2) {
                startActivity(new Intent(this, F.class));
            } else if (pos == 3) {
                startActivity(new Intent(this, M.class));
            }
        });
        setContentView(lv);
    }

    void openApps() {
        String[] targets = {
            "com.android.settings.applications.ManageApplications",
            "com.android.settings.Settings$ManageApplicationsActivity"
        };
        for (String cls : targets) {
            try {
                startActivity(new Intent()
                    .setComponent(new ComponentName("com.android.settings", cls))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                return;
            } catch (Exception ignored) {}
        }
        try {
            startActivity(new Intent(Settings.ACTION_MANAGE_ALL_APPLICATIONS_SETTINGS));
        } catch (Exception ignored) {}
    }
}
