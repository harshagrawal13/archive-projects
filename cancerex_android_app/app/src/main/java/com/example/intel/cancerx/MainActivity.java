package com.example.intel.cancerx;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.design.widget.FloatingActionButton;
import android.support.design.widget.Snackbar;
import android.view.View;
import android.support.design.widget.NavigationView;
import android.support.v4.view.GravityCompat;
import android.support.v4.widget.DrawerLayout;
import android.support.v7.app.ActionBarDrawerToggle;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.view.Menu;
import android.view.MenuItem;

import android.graphics.Bitmap;

import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.wonderkiln.camerakit.CameraKitError;
import com.wonderkiln.camerakit.CameraKitEvent;
import com.wonderkiln.camerakit.CameraKitEventListener;
import com.wonderkiln.camerakit.CameraKitImage;
import com.wonderkiln.camerakit.CameraKitVideo;
import com.wonderkiln.camerakit.CameraView;

import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;


public class MainActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {


    // Firebase Variables
    private FirebaseAuth.AuthStateListener mAuthListener;
    private FirebaseAuth mAuth;

    // Declare all the paths
    private static final String MODEL_PATH = "final_pc_quantized_graph.tflite";
    private static final String LABEL_PATH = "pc_retrained_labels.txt";

    // Declare the Input size of the image
    private static final int INPUT_SIZE = 224;

    // Declare the classifier
    private Classifier classifier;
    public Uri imageUri;

    // Don't know what's an executor
    private Executor executor = Executors.newSingleThreadExecutor();

    // Declare the views and buttons
    private Button btnDetectObject;
    private static final int PICK_IMAGE = 100;
    private CameraView cameraView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        mAuth = FirebaseAuth.getInstance();

        // Log Out
        mAuthListener = new FirebaseAuth.AuthStateListener() {
            @Override
            public void onAuthStateChanged(@NonNull FirebaseAuth firebaseAuth) {
                if (firebaseAuth.getCurrentUser() == null){
                    Toast.makeText(MainActivity.this, "Logged Out Successfully", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(MainActivity.this,FirebaseAuth.class));
                }
            }
        };

        // Join the buttons and stuff to the variables
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        btnDetectObject = findViewById(R.id.predictResults);
        Button btnUploadImage = findViewById(R.id.uploadImage);
        cameraView = findViewById(R.id.cameraView);

        // Join the FAB as well
        FloatingActionButton toggleCameraFab = findViewById(R.id.fab);

        DrawerLayout drawer = findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.addDrawerListener(toggle);
        //Get the current state
        toggle.syncState();

        final NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        // Add an event listener if the camera is used
        cameraView.addCameraKitListener(new CameraKitEventListener() {

            // For other event
            @Override
            public void onEvent(CameraKitEvent cameraKitEvent) {
            }
            // For any desired error
            @Override
            public void onError(CameraKitError cameraKitError) {
            }

            @Override
            public void onImage(CameraKitImage cameraKitImage) {

                // Here we first get the image as a Bitmap file from the camera
                Bitmap bitmap = cameraKitImage.getBitmap();

                // Set the display to freeze on the image
                //imageViewResult.setImageBitmap(bitmap);
                uploadBitmapAndPredictResults(bitmap);

                //Toast.makeText(MainActivity.this,bitmap.getByteCount(),Toast.LENGTH_SHORT).show();
            }

            // For video
            @Override
            public void onVideo(CameraKitVideo cameraKitVideo) {
            }
        });

        // Fab's onclick listener
        toggleCameraFab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Do the rear/back camera toggle
                cameraView.toggleFacing();
            }
        });

        // Capture button's onClick listener
        btnDetectObject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // If the button is pressed then capture image
                cameraView.captureImage();
            }
        });

        btnUploadImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openGallery();
            }
        });
        // the below called method is written below
        initTensorFlowAndLoadModel();

    }

    public void uploadBitmapAndPredictResults(Bitmap bitmap){
        bitmap = Bitmap.createScaledBitmap(bitmap, INPUT_SIZE, INPUT_SIZE, false);
        // Call the classifier to predict the results of the image & store it in a list
        final List<Classifier.Recognition> results = classifier.recognizeImage(bitmap);

        Intent intent = new Intent(MainActivity.this, results_activity.class);
        String putResults = results.toString();
        putResults = putResults.substring(1, putResults.length()-1);
        char[] charArray = putResults.toCharArray();
        char[] a= new char[3];
        char[] b = new char[3];
        b[0] = '[';
        b[1] = '2';
        b[2] = ']';
        for (int i = 0; i>3; i++){
            a[i] = charArray[i];
        }

        intent.putExtra("results",putResults);
        //Toast.makeText(MainActivity.this, charArray[3], Toast.LENGTH_SHORT).show();
        intent.putExtra("shotImage",bitmap);
        startActivity(intent);
    }

     private void openGallery(){
        Intent galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(galleryIntent, PICK_IMAGE);
     }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
            imageUri = data.getData();
            try {
                Bitmap  bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
                // Scale it to the desired input size
                uploadBitmapAndPredictResults(bitmap);

            } catch (IOException e) {
                e.printStackTrace();
            }
    }

    @Override
    protected void onStart() {
        super.onStart();
        mAuth.addAuthStateListener(mAuthListener);
    }

    // At the start of activity start camera - default is resume
    @Override
    protected void onResume() {
        super.onResume();
        cameraView.start();
    }

    // For onPause we stop the camera
    @Override
    protected void onPause() {
        cameraView.stop();
        super.onPause();
    }

    // Destroy Method - Used to finish every thing and remove the imported model
    @Override
    protected void onDestroy() {

        // Super is the master object or agent, kind of self
        super.onDestroy();

        // Execute a new runnable and close the classifier
        executor.execute(new Runnable() {
            @Override
            public void run() {
                classifier.close();
            }
        });
    }

    // method to create a tensorflow inference
    private void initTensorFlowAndLoadModel() {
        executor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    // create a new classifier by getting model path, label path & input size
                    classifier = TensorFlowImageClassifier.create(
                            getAssets(),
                            MODEL_PATH,
                            LABEL_PATH,
                            INPUT_SIZE);
                    makeButtonVisible();
                } catch (final Exception e) {
                    throw new RuntimeException("Error initializing TensorFlow!", e);
                }


            }
        });
    }

    // method to make the detect button visible
    private void makeButtonVisible() {
        btnDetectObject.setVisibility(View.VISIBLE);
    }

    // For the drawer
    @Override
    public void onBackPressed() {
        DrawerLayout drawer = findViewById(R.id.drawer_layout);
        if (drawer.isDrawerOpen(GravityCompat.START)) {
            drawer.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == R.id.action_settings) {
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @SuppressWarnings("StatementWithEmptyBody")
    @Override
    public boolean onNavigationItemSelected(MenuItem item) {
        // Handle navigation view item clicks here.
        int id = item.getItemId();
        Intent intent = new Intent(MainActivity.this, InfoActivity.class);
        if (id == R.id.about_pc) {
            // About Pancreatic Cancer
            intent.putExtra("which_one",0);
            startActivity(intent);
        } else if (id == R.id.know_more) {
            // Know More
            intent.putExtra("which_one",1);
            startActivity(intent);

        } else if (id == R.id.saved_tests) {
            // Saved Tests
            startActivity(new Intent(MainActivity.this, PastResults.class));

        } else if (id == R.id.nav_manage) {

        } else if (id == R.id.nav_share) {

        } else if (id == R.id.logOutBtn) {
            mAuth.signOut();
        }

        DrawerLayout drawer = findViewById(R.id.drawer_layout);
        drawer.closeDrawer(GravityCompat.START);
        return true;
    }
}
