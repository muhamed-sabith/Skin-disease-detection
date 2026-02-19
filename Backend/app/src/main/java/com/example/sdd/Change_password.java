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

public class Change_password extends AppCompatActivity {
    EditText ed;
    EditText ed1;
    EditText ed2;
    Button bt;
    String url;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);
        ed=findViewById(R.id.editTextTextPersonName15);
        ed1=findViewById(R.id.editTextTextPersonName16);
        ed2=findViewById(R.id.editTextTextPersonName17);
        bt=findViewById(R.id.button6);

        bt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String un=ed.getText().toString();
                String un1=ed1.getText().toString();
                String un2=ed2.getText().toString();
                int flag=0;
                if (un.equalsIgnoreCase(""))
                {
                    ed.setError("enter the current password");
                    flag++;
                }
                if (un1.isEmpty() || un1.length() < 8)
                {
                    ed1.setError("password must be atleast 8 characters");
                    flag++;
                }
                else if (!un1.equals(un2)) {
                    ed2.setError("Passwords do not match");
                    flag++;
                }
                if (flag==0) {

                    SharedPreferences sh = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
                    url = sh.getString("url", "") + "/change_paswd";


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
                                            Toast.makeText(Change_password.this, "PASSWORD CHANGED", Toast.LENGTH_SHORT).show();

                                            Intent i = new Intent(getApplicationContext(), Login.class);
                                            startActivity(i);


                                        } else if (jsonObj.getString("status").equalsIgnoreCase("mismatch")) {
                                            Toast.makeText(Change_password.this, "LOGIN MISMATCH", Toast.LENGTH_SHORT).show();

                                        } else {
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

                            params.put("current", un);
                            params.put("new", un1);
                            params.put("confirm", un2);
                            params.put("lid", sh.getString("lid", ""));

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

