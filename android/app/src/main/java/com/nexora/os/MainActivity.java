package com.nexora.os;
import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.webkit.*;
import android.content.Intent;
import android.net.Uri;
import androidx.webkit.WebViewAssetLoader;
public class MainActivity extends Activity {
 WebView web, browser; android.widget.FrameLayout root; ValueCallback<Uri[]> picker;
 @Override public void onCreate(Bundle b){super.onCreate(b); web=new WebView(this); root=new android.widget.FrameLayout(this); root.addView(web); setContentView(root); immersive();
 WebViewAssetLoader loader=new WebViewAssetLoader.Builder().addPathHandler("/assets/",new WebViewAssetLoader.AssetsPathHandler(this)).build();
 WebSettings s=web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setMediaPlaybackRequiresUserGesture(false); s.setAllowFileAccess(false); s.setAllowContentAccess(false);
 web.setWebViewClient(new WebViewClient(){ @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){return loader.shouldInterceptRequest(r.getUrl());} @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){if(!r.isForMainFrame())return false; Uri u=r.getUrl(); if("https".equals(u.getScheme())&&"appassets.androidplatform.net".equals(u.getHost())&&u.getPath()!=null&&u.getPath().startsWith("/assets/"))return false; if("https".equals(u.getScheme())){try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception ignored){}}return true;} });
 web.setWebChromeClient(new WebChromeClient(){@Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){if(picker!=null)picker.onReceiveValue(null);picker=cb;try{startActivityForResult(p.createIntent(),7);return true;}catch(Exception e){picker=null;cb.onReceiveValue(null);return true;}}});
 if(androidx.webkit.WebViewFeature.isFeatureSupported(androidx.webkit.WebViewFeature.WEB_MESSAGE_LISTENER)){androidx.webkit.WebViewCompat.addWebMessageListener(web,"NexoraBrowser",java.util.Collections.singleton("https://appassets.androidplatform.net"),(view,message,origin,isMainFrame,reply)->{if(isMainFrame&&message.getData()!=null)runOnUiThread(()->openBrowser(message.getData()));});} web.loadUrl("https://appassets.androidplatform.net/assets/index.html");}
 @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==7&&picker!=null){picker.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(c,d));picker=null;}}
 void immersive(){getWindow().getDecorView().setSystemUiVisibility(5894);}
 @Override public void onWindowFocusChanged(boolean f){super.onWindowFocusChanged(f);if(f)immersive();}
 void openBrowser(String url){Uri u=Uri.parse(url);if(!"https".equals(u.getScheme())||u.getHost()==null)return;
 if(browser!=null)return;
 android.widget.LinearLayout panel=new android.widget.LinearLayout(this);panel.setOrientation(1);panel.setBackgroundColor(0xff171023);
 android.widget.LinearLayout bar=new android.widget.LinearLayout(this);
 browser=new WebView(this);browser.getSettings().setJavaScriptEnabled(true);browser.getSettings().setDomStorageEnabled(true);browser.getSettings().setAllowFileAccess(false);browser.getSettings().setAllowContentAccess(false);
 android.widget.EditText address=new android.widget.EditText(this);address.setSingleLine(true);address.setTextColor(0xffffffff);address.setText(url);
 browser.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return !"https".equals(r.getUrl().getScheme());}@Override public void onPageFinished(WebView v,String s){address.setText(s);}});
 String[] labels={"Close","Back","Forward","Reload","Go"};for(String label:labels){android.widget.Button b=new android.widget.Button(this);b.setText(label);b.setOnClickListener(v->{switch(label){case "Close":closeBrowser();break;case "Back":if(browser.canGoBack())browser.goBack();break;case "Forward":if(browser.canGoForward())browser.goForward();break;case "Reload":browser.reload();break;case "Go":String q=address.getText().toString().trim();browser.loadUrl(q.startsWith("https://")?q:"https://www.google.com/search?q="+Uri.encode(q));break;}});bar.addView(b);}
 bar.addView(address,new android.widget.LinearLayout.LayoutParams(0,-2,1));panel.addView(bar);panel.addView(browser,new android.widget.LinearLayout.LayoutParams(-1,0,1));root.addView(panel,new android.widget.FrameLayout.LayoutParams(-1,-1));browser.loadUrl(url);}
 void closeBrowser(){if(browser!=null){root.removeView((View)browser.getParent());browser.destroy();browser=null;immersive();}}
 @Override public void onBackPressed(){if(browser!=null){if(browser.canGoBack())browser.goBack();else closeBrowser();}else if(web.canGoBack())web.goBack();else super.onBackPressed();}
}