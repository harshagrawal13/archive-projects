package com.example.intel.cancerx;

import android.support.annotation.NonNull;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.ListView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class PastResults extends AppCompatActivity {

    private ListView listViewResutls;
    List<Results> resutlsList;
    DatabaseReference databaseResults;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_past_results);
        listViewResutls= findViewById(R.id.listViewResults);

        // Firebase Database
        resutlsList = new ArrayList<>();
        databaseResults = FirebaseDatabase.getInstance().getReference("results");
    }

    @Override
    protected void onStart() {
        super.onStart();
        databaseResults.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                resutlsList.clear();
                for(DataSnapshot resultSnapshot: dataSnapshot.getChildren()){
                    Results results = resultSnapshot.getValue(Results.class);
                    resutlsList.add(results);
                }

                ResultsList adapter = new ResultsList(PastResults.this, resutlsList);
                listViewResutls.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });
    }
}
