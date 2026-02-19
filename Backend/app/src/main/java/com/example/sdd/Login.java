package com.example.sdd;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class Login extends AppCompatActivity
{
    EditText ed;
    EditText ed1;
    Button b;
    String url;
    TextView tv;


    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        ed=findViewById(R.id.editTextTextPersonName4);
        ed1=findViewById(R.id.editTextTextPersonName5);
        b=findViewById(R.id.button2);
        tv = findViewById(R.id.textView20);
        tv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(getApplicationContext(),register.class);
                startActivity(i);
            }
        });



        b.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String un=ed.getText().toString();
                String password=ed1.getText().toString();
                int flag=0;
                if(un.equalsIgnoreCase("")){
                    ed.setError("required");
                    flag++;
                }
                if(password.equalsIgnoreCase("")){
                    ed1.setError("required");
                    flag++;
                }
                if(flag==0) {

                SharedPreferences sh= PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
                url = sh.getString("url","")+"/usr_login";

                Toast.makeText(getApplicationContext(), "URL:"+url+un+password, Toast.LENGTH_SHORT).show();
                RequestQueue requestQueue = Volley.newRequestQueue(getApplicationContext());
                StringRequest postRequest = new StringRequest(Request.Method.POST, url,
                        new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                //  Toast.makeText(getApplicationContext(), response, Toast.LENGTH_LONG).show();

                                // response
                                try {
                                    JSONObject jsonObj = new JSONObject(response);
                                    if (jsonObj.getString("status").equalsIgnoreCase("ok")) {
//                                        Toast.makeText(Login.this, "LOGIN SUCCESSFULL", Toast.LENGTH_SHORT).show();


                                        String id=jsonObj.getString("lid");
                                        String uid=jsonObj.getString("uid");
                                        String type=jsonObj.getString("type");


                                        SharedPreferences sh= PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
                                        SharedPreferences.Editor ed=sh.edit();
                                        ed.putString("lid",id);
                                        ed.putString("uid",uid);
                                        ed.commit();

                                        startService(new Intent(getApplicationContext(),NotificationService.class));

                                        if(type.equalsIgnoreCase("user"));
                                        {
                                            Toast.makeText(Login.this, "login successfulyy", Toast.LENGTH_SHORT).show();
                                            startService(new Intent(getApplicationContext(),gpstracker.class));
                                            Intent i = new Intent(getApplicationContext(),Home.class);
                                            startActivity(i);

                                        }

                                    }


                                    // }
                                    else {
                                        Toast.makeText(getApplicationContext(), "Not found", Toast.LENGTH_LONG).show();
                                    }

                                }    catch (Exception e) {
                                    Toast.makeText(getApplicationContext(), "Error" + e.getMessage().toString(), Toast.LENGTH_SHORT).show();
                                }
                            }
                        },
                        new Response.ErrorListener() {
                            @Override
                            public void onErrorResponse(VolleyError error) {
                                // error
                                Toast.makeText(getApplicationContext(),  error.toString(), Toast.LENGTH_SHORT).show();
                            }
                        }
                ) {
                    @Override
                    protected Map<String, String> getParams() {
                        SharedPreferences sh = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
                        Map<String, String> params = new HashMap<String, String>();

                        params.put("username",un);
                        params.put("password",password);

                        return params;
                    }
                };

                int MY_SOCKET_TIMEOUT_MS=100000;

                postRequest.setRetryPolicy(new DefaultRetryPolicy(
                        MY_SOCKET_TIMEOUT_MS,
                        DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                        DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
                requestQueue.add(postRequest);



            }
                else{
                    Toast.makeText(getApplicationContext(), "Something wrong", Toast.LENGTH_SHORT).show();
                }

        }
    });
}
}