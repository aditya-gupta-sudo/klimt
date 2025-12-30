package com.example.switchappbyai;

import android.os.Bundle;
import android.widget.TextView;

public class DemoAppActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);



        TextView t = new TextView(this);
        t.setText("Demo app — placeholder");
        t.setTextSize(20f);
        t.setPadding(40,40,40,40);

        setContentView(t);
    }
}
