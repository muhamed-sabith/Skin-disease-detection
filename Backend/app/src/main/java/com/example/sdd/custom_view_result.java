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
import android.widget.ImageView;
import android.widget.TextView;

import com.squareup.picasso.Picasso;

public class custom_view_result extends BaseAdapter {
    String[]id,result,date,image;
    private Context context;


    public custom_view_result(Context applicationContext, String[] id, String[] result, String[] date, String[] image) {
        this.context = applicationContext;
        this.id = id;
        this.result = result;
        this.date = date;
        this.image = image;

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
    public View getView(int i, View view, ViewGroup viewGroup) {

        LayoutInflater inflator=(LayoutInflater)context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        View gridView;
        if(view==null)
        {
            gridView=new View(context);
            //gridView=inflator.inflate(R.layout.customview, null);
            gridView=inflator.inflate(R.layout.activity_custom_view_result,null);

        }
        else
        {
            gridView=(View)view;

        }
        TextView tv1=(TextView)gridView.findViewById(R.id.textView49);
        TextView tv2=(TextView)gridView.findViewById(R.id.textView18);

        ImageView im=(ImageView) gridView.findViewById(R.id.imageView2);
        Button b=(Button) gridView.findViewById(R.id.button12);
        b.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SharedPreferences sh= PreferenceManager.getDefaultSharedPreferences(context.getApplicationContext());
                SharedPreferences.Editor ed=sh.edit();
                ed.putString("rsid",id[i]);
                ed.commit();
                Intent i=new Intent(context.getApplicationContext(),view_suggestion.class);
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(i);
            }
        });



        tv1.setTextColor(Color.BLACK);
        tv2.setTextColor(Color.BLACK);


        tv1.setText(result[i]);
        tv2.setText(date[i]);


       SharedPreferences sh= PreferenceManager.getDefaultSharedPreferences(context);
       String ip=sh.getString("ip","");

                String url="http://" + ip + ":7000"+image[i];


       Picasso.with(context).load(url).transform(new CircleTransform()). into(im);

        return gridView;
    }
}