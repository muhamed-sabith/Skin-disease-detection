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
import android.widget.TextView;

public class custom_view_doctors extends BaseAdapter {
    String[]id,name,email,phn,pin,post,place;
    private Context context;

    public custom_view_doctors(Context applicationContext, String[] id, String[] name, String[] email, String[] phn, String[] pin, String[] post, String[] place) {
        this.context = applicationContext;
        this.id = id;
        this.name = name;
        this.email = email;
        this.phn = phn;
        this.pin = pin;
        this.post = post;
        this.place = place;
    }




    @Override
    public int getCount() {
        return name.length;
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
            gridView=inflator.inflate(R.layout.activity_custom_view_doctors,null);

        }
        else
        {
            gridView=(View)view;

        }
        TextView tv1=(TextView)gridView.findViewById(R.id.textView31);
        TextView tv2=(TextView)gridView.findViewById(R.id.textView32);
        TextView tv3=(TextView)gridView.findViewById(R.id.textView33);
        TextView tv4=(TextView)gridView.findViewById(R.id.textView34);
        TextView tv5=(TextView)gridView.findViewById(R.id.textView30);
        TextView tv6=(TextView)gridView.findViewById(R.id.textView44);
        Button bt=(Button) gridView.findViewById(R.id.button9);
        Button bt1=(Button) gridView.findViewById(R.id.button11);
        bt1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SharedPreferences sh= PreferenceManager.getDefaultSharedPreferences(context.getApplicationContext());
                SharedPreferences.Editor ed=sh.edit();
                ed.putString("did",id[i]);
                ed.commit();
                Intent i=new Intent(context.getApplicationContext(),view_dr_rating.class);
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(i);
            }
        });

        bt.setTag(i);
        bt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int pos=(int)view.getTag();
                SharedPreferences sh= PreferenceManager.getDefaultSharedPreferences(context.getApplicationContext());
                SharedPreferences.Editor ed=sh.edit();
                ed.putString("did",id[pos]);
                ed.commit();
                Intent i=new Intent(context.getApplicationContext(),view_schedule.class);
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(i);
            }
        });

//        ImageView im=(ImageView) gridView.findViewById(R.id.imageView10);

        tv1.setTextColor(Color.BLACK);
        tv2.setTextColor(Color.BLACK);
        tv3.setTextColor(Color.BLACK);
        tv4.setTextColor(Color.BLACK);
        tv5.setTextColor(Color.BLACK);
        tv6.setTextColor(Color.BLACK);


        tv1.setText(name[i]);
        tv2.setText(email[i]);
        tv3.setText(phn[i]);
        tv4.setText(pin[i]);
        tv5.setText(post[i]);
        tv6.setText(place[i]);


//        SharedPreferences sh= PreferenceManager.getDefaultSharedPreferences(context);
//        String ip=sh.getString("ip","");
//
//        String url="http://" + ip + ":5000/static/game/"+gamecode[i]+".jpg";
//
//
//        Picasso.with(context).load(url).transform(new CircleTransform()). into(im);

        return gridView;
    }
}