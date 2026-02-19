package com.example.sdd;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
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

public class register extends AppCompatActivity {

    EditText ed1;
    EditText ed2;
    EditText ed3;
    EditText ed4;
    EditText ed5;
    EditText ed6;
    EditText ed7;
    EditText ed8;
    String url;


    Button bt;




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        ed1=findViewById(R.id.editTextTextPersonName);
        ed2=findViewById(R.id.editTextTextPersonName2);
        ed3=findViewById(R.id.editTextTextPersonName6);
        ed4=findViewById(R.id.editTextTextPersonName7);
        ed5=findViewById(R.id.editTextTextPersonName8);
        ed6=findViewById(R.id.editTextTextPersonName9);
        ed7=findViewById(R.id.editTextTextPersonName10);
        ed8=findViewById(R.id.editTextTextPersonName11);

        bt=findViewById(R.id.button3);

        bt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String un = ed1.getText().toString();
                String un1 = ed2.getText().toString();
                String un2 = ed3.getText().toString();
                String un3 = ed4.getText().toString();
                String un4 = ed5.getText().toString();
                String un5 = ed6.getText().toString();
                String un6 = ed7.getText().toString();
                String un7 = ed8.getText().toString();


                int flag = 0;

                // Name validation
                if (un.isEmpty()) {
                    ed1.setError("Enter valid username");
                    flag++;
                }

                // Email validation
                if (un1.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(un1).matches()) {
                    ed2.setError("Enter valid email");
                    flag++;
                }

                // Phone validation
                if (un2.isEmpty() || un2.length() != 10 || !un2.matches("[0-9]+")) {
                    ed3.setError("Enter valid 10-digit phone number");
                    flag++;
                }

                // Post validation
                if (un5.isEmpty()) {
                    ed6.setError("Enter valid post");
                    flag++;
                }

                // Pin validation
                if (un3.isEmpty() || un3.length() != 6 || !un3.matches("[0-9]+")) {
                    ed4.setError("Enter valid 6-digit pin code");
                    flag++;
                }

                // Place validation
                if (un4.isEmpty()) {
                    ed5.setError("Enter valid place");
                    flag++;
                }

                // Password validation
                if (un6.isEmpty() || un6.length() < 8) {
                    ed7.setError("Password must be at least 8 characters");
                    flag++;
                } else if (!un6.equals(un7)) {
                    ed8.setError("Passwords do not match");
                    flag++;
                }

                if (flag == 0) {

                    SharedPreferences sh = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
                    url = sh.getString("url", "") + "/usr_register";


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

                                            Toast.makeText(register.this, "REGISTER SUCCESS", Toast.LENGTH_SHORT).show();
                                            Intent i = new Intent(getApplicationContext(), Login.class);
                                            startActivity(i);


                                        }

                                        // }
                                        else {
                                            Toast.makeText(getApplicationContext(), "Not found", Toast.LENGTH_LONG).show();
                                        }

                                    } catch (Exception e) {
                                        Toast.makeText(getApplicationContext(), "Error" + e.getMessage().toString(), Toast.LENGTH_SHORT).show();
                                    }
                                }
                            },
                            new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    // error
                                    Toast.makeText(getApplicationContext(), "eeeee" + error.toString(), Toast.LENGTH_SHORT).show();
                                }
                            }
                    ) {
                        @Override
                        protected Map<String, String> getParams() {
                            SharedPreferences sh = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
                            Map<String, String> params = new HashMap<String, String>();

                            params.put("name", un);
                            params.put("email", un1);
                            params.put("phno", un2);
                            params.put("PIN", un3);
                            params.put("place", un4);
                            params.put("post", un5);
                            params.put("passwd", un6);
                            params.put("cnfrmpass", un7);
                            params.put("longitude", gpstracker.lati);
                            params.put("latitude", gpstracker.longi);

                            return params;
                        }
                    };

                    int MY_SOCKET_TIMEOUT_MS = 100000;

                    postRequest.setRetryPolicy(new DefaultRetryPolicy(
                            MY_SOCKET_TIMEOUT_MS,
                            DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                            DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
                    requestQueue.add(postRequest);
                }








            }
        });
    }
}