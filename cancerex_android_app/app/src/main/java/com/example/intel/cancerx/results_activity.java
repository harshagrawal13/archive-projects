package com.example.intel.cancerx;

import android.content.Intent;
import android.graphics.Bitmap;
import android.icu.text.SimpleDateFormat;
import android.support.annotation.NonNull;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class results_activity extends AppCompatActivity {

    public DatabaseReference databaseResults;
    public List<Results> resutlsList;
    public String displayResults;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_results);

        // Initialize views and Buttons
        ImageView setImageView = findViewById(R.id.setImageView);
        TextView setResultsView = findViewById(R.id.setResultsView);
        Button saveBtn = findViewById(R.id.saveBtn);
        Button viewSavedBtn = findViewById(R.id.viewSavedBtn);

        // Display results
        Bundle ex = getIntent().getExtras();
        displayResults = getIntent().getStringExtra("results");
        Bitmap imageToDisplay = ex.getParcelable("shotImage");
        setImageView.setImageBitmap(imageToDisplay);
        setResultsView.setText(displayResults);

        // Firebase Database
        resutlsList = new ArrayList<>();
        databaseResults = FirebaseDatabase.getInstance().getReference("results");

        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                uploadResults();
            }
        });
        viewSavedBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(results_activity.this, PastResults.class);
                startActivity(intent);
            }
        });

    }

    private void uploadResults() {
        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String results = displayResults;
        String id = databaseResults.push().getKey();
        Results results1 = new Results(id, results, date);
        databaseResults.child(id).setValue(results1);
        Toast.makeText(results_activity.this, "Successfully added", Toast.LENGTH_SHORT).show();
    }

}
