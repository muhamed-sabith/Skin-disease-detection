package com.example.sdd;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.RatingBar;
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

public class custom_viewdr_rating extends BaseAdapter {
String[]r_id,date,name,review,r1;
private Context context;
    public custom_viewdr_rating(Context applicationContext, String[] r_id, String[] date, String[] name, String[] review, String[] r1) {

        this.context= applicationContext;
        this.r_id=r_id;
        this.date=date;
        this.name=name;
        this.review=review;
        this.r1=r1;


    }

    @Override
    public int getCount() {
        return date.length;
    }

    @Override
    public Object getItem(int i) {
        return null;
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }


        @Override
        public View getView ( int i, View view, ViewGroup viewGroup){
            LayoutInflater inflator = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

            View gridView;
            if (view == null) {
                gridView = new View(context);
                //gridView=inflator.inflate(R.layout.customview, null);
                gridView = inflator.inflate(R.layout.activity_custom_viewdr_rating, null);

            } else {
                gridView = (View) view;

            }
            TextView tv1 = (TextView) gridView.findViewById(R.id.textView56);
            TextView tv2 = (TextView) gridView.findViewById(R.id.textView58);
            TextView tv3 = (TextView) gridView.findViewById(R.id.textView60);
            RatingBar tv4 = (RatingBar) gridView.findViewById(R.id.ratingBar2);
            tv4.setEnabled(false);
//
//        ImageView im=(ImageView) gridView.findViewById(R.id.imageView10);

            tv1.setTextColor(Color.BLACK);
            tv2.setTextColor(Color.BLACK);
            tv3.setTextColor(Color.BLACK);


            tv1.setText(date[i]);
            tv2.setText(name[i]);
            tv3.setText(review[i]);
            tv4.setRating(Float.parseFloat(r1[i]));
            return gridView;

        }
    }