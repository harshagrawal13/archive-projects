package com.example.intel.cancerx;

import android.content.Intent;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class InfoActivity extends AppCompatActivity {

    int getVal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_info);

        Intent b_intent = getIntent();
        getVal = b_intent.getIntExtra("which_one",0);

        String[] infoPages = {"https://www.mayoclinic.org/diseases-conditions/pancreatic-cancer/symptoms-causes/syc-20355421?p=1",
        "https://drive.google.com/open?id=17wCOduRp0o9DzGS-A_qKDuIZRrBID-nk"};

        WebView myWebView = findViewById(R.id.webView);
        myWebView.setWebViewClient(new WebViewClient());
        myWebView.loadUrl(infoPages[getVal]);
    }
}
