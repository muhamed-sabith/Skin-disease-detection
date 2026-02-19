package com.example.sdd;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class custom_view_booking extends BaseAdapter {
    String[]id,date,start,end,drname,drphno,status,token;
    private Context context;


    public custom_view_booking(Context applicationContext, String[] id, String[] date, String[] start, String[] end, String[] drname, String[] drphno, String[] status, String[] token) {
        this.context = applicationContext;
        this.id = id;
        this.date = date;
        this.start = start;
        this.end = end;
        this.drname = drname;
        this.drphno = drphno;
        this.status = status;
        this.token = token;

    }



    @Override
    public int getCount() {
        return id.length;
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
            gridView=inflator.inflate(R.layout.activity_custom_view_booking,null);

        }
        else
        {
            gridView=(View)view;

        }
        TextView tv1=(TextView)gridView.findViewById(R.id.textView22);
        TextView tv2=(TextView)gridView.findViewById(R.id.textView26);
        TextView tv3=(TextView)gridView.findViewById(R.id.textView27);
        TextView tv4=(TextView)gridView.findViewById(R.id.textView51);
        TextView tv5=(TextView)gridView.findViewById(R.id.textView53);
        TextView tv6=(TextView)gridView.findViewById(R.id.textView67);
        Button b1=(Button)gridView.findViewById(R.id.button7);
        Button b2=(Button)gridView.findViewById(R.id.button13);


        b1.setTag(i);
        b1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int pos=(int)view.getTag();
                SharedPreferences sh= PreferenceManager.getDefaultSharedPreferences(context.getApplicationContext());
                SharedPreferences.Editor ed=sh.edit();
                ed.putString("bid",id[pos]);
                ed.commit();
                Intent i=new Intent(context.getApplicationContext(),Send_rating_rev.class);
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(i);
            }

        });
        b2.setTag(i);
        b2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int pos = (int) view.getTag();
                String phoneNumber = drphno[pos]; // Get the doctor's phone number

                // Ensure the phone number is in international format (WhatsApp requires country code)
                if (!phoneNumber.startsWith("+")) {
                    phoneNumber = "+91" + phoneNumber; // Assuming it's an Indian number, change accordingly
                }

                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    String url = "https://api.whatsapp.com/send?phone=" + phoneNumber;
                    intent.setPackage("com.whatsapp");
                    intent.setData(android.net.Uri.parse(url));
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(context, "WhatsApp not installed", Toast.LENGTH_SHORT).show();
                }
            }
        });

//        ImageView im=(ImageView) gridView.findViewById(R.id.imageView10);

        tv1.setTextColor(Color.BLACK);
        tv2.setTextColor(Color.BLACK);
        tv3.setTextColor(Color.BLACK);
        tv4.setTextColor(Color.BLACK);
        tv5.setTextColor(Color.BLACK);
        tv6.setTextColor(Color.BLACK);


        tv1.setText(date[i]);
        tv2.setText(start[i]);
        tv3.setText(end[i]);
        tv4.setText(drname[i]);
        tv5.setText(drphno[i]);
        tv6.setText(token[i]);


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