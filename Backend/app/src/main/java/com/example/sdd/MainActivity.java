package com.example.sdd;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import java.util.prefs.PreferenceChangeEvent;

public class MainActivity extends AppCompatActivity {

    EditText ed;
    Button bt;
    SharedPreferences sh;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ed=findViewById(R.id.editTextTextPersonName3);
        bt=findViewById(R.id.button);
        sh= PreferenceManager.getDefaultSharedPreferences(getApplicationContext());

        if(sh.getString("lastid","").equalsIgnoreCase("0")){
            SharedPreferences.Editor ed = sh.edit();
            ed.putString("lastid", "1");
            ed.commit();
        }
        else {

        }



        bt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String ip=ed.getText().toString();

                int flag=0;
                if(ip.equalsIgnoreCase("")){
                    ed.setError("required");
                    flag++;
                }
                if(flag==0) {

                    String url = "http://" + ip + ":7000";
                    SharedPreferences.Editor ed = sh.edit();
                    ed.putString("ip", ip);
                    ed.putString("url", url);
                    ed.putString("lastid", "0");
                    ed.commit();
                    Intent i = new Intent(getApplicationContext(), Login.class);
                    startActivity(i);
                }
            }
        });
    }
}