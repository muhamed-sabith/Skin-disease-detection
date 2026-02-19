package com.example.sdd;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.Menu;
import android.widget.Toast;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.navigation.NavigationView;

import androidx.annotation.NonNull;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AppCompatActivity;

import com.example.sdd.databinding.ActivityHomeBinding;

public class Home extends AppCompatActivity {

    private AppBarConfiguration mAppBarConfiguration;
    private ActivityHomeBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.appBarHome.toolbar);
//        binding.appBarHome.fab.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Snackbar.make(view, "Replace with your own action", Snackbar.LENGTH_LONG)
//                        .setAction("Action", null).show();
//            }
//        });
        DrawerLayout drawer = binding.drawerLayout;
        NavigationView navigationView = binding.navView;
        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.
        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_home, R.id.nav_gallery, R.id.nav_slideshow)
                .setOpenableLayout(drawer)
                .build();
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_home);
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        NavigationUI.setupWithNavController(navigationView, navController);
        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {


                int id=item.getItemId();

                if(id==R.id.id1){
                    Intent i=new Intent(getApplicationContext(),Viewprofile.class);
                    startActivity(i);
                }
                if(id==R.id.id2){
                    Intent i=new Intent(getApplicationContext(),View_doctors.class);
                    startActivity(i);
                }
                if(id==R.id.id3){
                    Intent i=new Intent(getApplicationContext(),view_booking.class);
                    startActivity(i);
                } if(id==R.id.id4){
                    Intent i=new Intent(getApplicationContext(),View_reply.class);
                    startActivity(i);
                }
                if(id==R.id.id5){
                    Intent i=new Intent(getApplicationContext(),Change_password.class);
                    startActivity(i);
                }



                if(id==R.id.id7){
                    Intent i=new Intent(getApplicationContext(),Upload_img.class);
                    startActivity(i);
                }


                if(id==R.id.id6) {
                    Intent i = new Intent(getApplicationContext(),Login.class);
                    Toast.makeText(Home.this, "Logout Success", Toast.LENGTH_SHORT).show();
                    startActivity(i);
                }
                if(id==R.id.id8) {
                    Intent i = new Intent(getApplicationContext(),View_result.class);
                    startActivity(i);


                }
                return false;
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.home, menu);
        return true;
    }

    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_home);
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }
}