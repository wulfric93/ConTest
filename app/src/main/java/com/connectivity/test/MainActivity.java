package com.connectivity.test;

import android.app.Activity;
import android.content.Intent;
import android.content.Context;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.print.PrintManager;
import android.print.PrintAttributes;
import android.webkit.*;
import android.widget.*;
import android.view.*;
import java.io.IOException;

public class MainActivity extends Activity {
    private static final String HOME = "https://appassets.androidplatform.net/index.html";
    private WebView main, preview;
    private FrameLayout root;
    private LinearLayout reportScreen;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(8,9,12));
        if(android.os.Build.VERSION.SDK_INT>=35) root.setOnApplyWindowInsetsListener((v,i)->{android.graphics.Insets s=i.getInsets(WindowInsets.Type.systemBars());v.setPadding(s.left,s.top,s.right,s.bottom);return i;});
        setContentView(root);
        main = new WebView(this);
        configure(main, true);
        main.addJavascriptInterface(new Bridge(), "Android");
        main.setWebViewClient(new WebViewClient(){
            @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r){
                if(HOME.equals(r.getUrl().toString())) try {return new WebResourceResponse("text/html","UTF-8",getAssets().open("index.html"));}catch(IOException ignored){}
                return null;
            }
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r){if(!r.isForMainFrame())return false;if(HOME.equals(r.getUrl().toString()))return false;openExternal(r.getUrl());return true;}
        });
        // New-window links are handled in the default browser; PDF reports use the native bridge.
        main.setWebChromeClient(new WebChromeClient());
        root.addView(main,new FrameLayout.LayoutParams(-1,-1));
        main.loadUrl(HOME);
    }
    private void configure(WebView w, boolean js){
        WebSettings s=w.getSettings();s.setJavaScriptEnabled(js);s.setDomStorageEnabled(js);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setSupportMultipleWindows(false);s.setJavaScriptCanOpenWindowsAutomatically(false);w.setBackgroundColor(js?Color.rgb(8,9,12):Color.WHITE);
    }
    private void openExternal(Uri uri){if(!"https".equals(uri.getScheme())&&!"http".equals(uri.getScheme()))return;try{startActivity(new Intent(Intent.ACTION_VIEW,uri));}catch(Exception e){Toast.makeText(this,"No browser available",Toast.LENGTH_SHORT).show();}}
    private class Bridge {
        @JavascriptInterface public void report(String html){runOnUiThread(()->showReport(html));}
        @JavascriptInterface public void shareLog(String value){runOnUiThread(()->{Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_TEXT,value);startActivity(Intent.createChooser(i,"Share diagnostic log"));});}
    }
    private void showReport(String html){
        closeReport();reportScreen=new LinearLayout(this);reportScreen.setOrientation(LinearLayout.VERTICAL);reportScreen.setBackgroundColor(Color.WHITE);
        LinearLayout bar=new LinearLayout(this);bar.setBackgroundColor(Color.rgb(17,24,34));
        Button back=new Button(this);back.setText("Close");back.setOnClickListener(v->closeReport());bar.addView(back,new LinearLayout.LayoutParams(0,-2,1));
        Button print=new Button(this);print.setText("Save PDF / Print");print.setEnabled(false);bar.addView(print,new LinearLayout.LayoutParams(0,-2,2));reportScreen.addView(bar);
        preview=new WebView(this);configure(preview,false);preview.getSettings().setUseWideViewPort(true);preview.getSettings().setLoadWithOverviewMode(true);
        preview.setWebViewClient(new WebViewClient(){@Override public void onPageFinished(WebView w,String url){print.setEnabled(true);}@Override public boolean shouldOverrideUrlLoading(WebView w,WebResourceRequest r){return true;}});
        print.setOnClickListener(v->{PrintManager pm=(PrintManager)getSystemService(Context.PRINT_SERVICE);pm.print("Connectivity Report",preview.createPrintDocumentAdapter("Connectivity Report"),new PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4).setColorMode(PrintAttributes.COLOR_MODE_COLOR).build());});
        reportScreen.addView(preview,new LinearLayout.LayoutParams(-1,0,1));root.addView(reportScreen,new FrameLayout.LayoutParams(-1,-1));main.setVisibility(View.GONE);
        preview.loadDataWithBaseURL(HOME,html.replace("<button onclick=\"window.print()\">Print / Save as PDF</button>","").replace("<button onclick=\"window.print()\">Save as PDF / Print</button>",""),"text/html","UTF-8",null);
    }
    private void closeReport(){if(reportScreen!=null){root.removeView(reportScreen);preview.destroy();preview=null;reportScreen=null;main.setVisibility(View.VISIBLE);}}
    @Override public void onBackPressed(){if(reportScreen!=null)closeReport();else super.onBackPressed();}
    @Override protected void onDestroy(){closeReport();if(main!=null){root.removeView(main);main.destroy();}super.onDestroy();}
}
