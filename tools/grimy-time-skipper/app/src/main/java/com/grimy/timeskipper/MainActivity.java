package com.grimy.timeskipper;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.view.Gravity;
import android.view.inputmethod.EditorInfo;
import android.webkit.*;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import java.util.Locale;

public class MainActivity extends Activity {
    private WebView web;
    private EditText address;
    private TextView status, mode;
    private int multiplier = 1;
    private boolean simulation = false;
    private final String startUrl = "https://smoothcam.web.id/#rilis";

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    private GradientDrawable bg(int color, int radius, int stroke) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius));
        if (stroke != 0) d.setStroke(dp(1), stroke); return d;
    }
    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL); return t;
    }
    private LinearLayout.LayoutParams lp(int w, int h) { return new LinearLayout.LayoutParams(w < 0 ? w : dp(w), h < 0 ? h : dp(h)); }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(8,8,12));
        getWindow().setNavigationBarColor(Color.rgb(8,8,12));
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(14), dp(12), dp(14), dp(8)); root.setBackgroundColor(Color.rgb(8,8,12));
        setContentView(root);

        TextView brand = text("GRIMY  /  TIME SKIPPER", 17, Color.WHITE);
        brand.setTypeface(Typeface.DEFAULT_BOLD); root.addView(brand, lp(-1,42));
        TextView sub = text("COUNTDOWN LAB  •  LOCAL TEST MODE", 10, 0xFFFF7DA8);
        root.addView(sub, lp(-1,24));

        LinearLayout bar = new LinearLayout(this); bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(10),0,dp(6),0); bar.setBackground(bg(0xFF1B1B25,18,0xFF494052));
        address = new EditText(this); address.setSingleLine(true); address.setTextColor(Color.WHITE);
        address.setHintTextColor(0xFFAAA4B2); address.setText(startUrl); address.setHint("Website URL");
        address.setTextSize(13); address.setBackgroundColor(Color.TRANSPARENT); address.setSelectAllOnFocus(false);
        address.setImeOptions(EditorInfo.IME_ACTION_GO); bar.addView(address,new LinearLayout.LayoutParams(0,dp(48),1));
        Button go = button("GO"); bar.addView(go,lp(48,42)); go.setOnClickListener(v -> loadAddress());
        address.setOnEditorActionListener((v,a,e)->{if(a==EditorInfo.IME_ACTION_GO){loadAddress();return true;}return false;});
        LinearLayout.LayoutParams bp=lp(-1,50); bp.topMargin=dp(10); root.addView(bar,bp);

        TextView label=text("SIMULATION SPEED",11,0xFFBEB6C7); label.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lab=lp(-1,30); lab.topMargin=dp(8); root.addView(label,lab);
        LinearLayout speeds=new LinearLayout(this); speeds.setGravity(Gravity.CENTER); 
        int[] values={2,5,10,100};
        for(int n:values){ Button btt=button(n+"×"); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(42),1); p.setMargins(dp(3),0,dp(3),0); speeds.addView(btt,p); btt.setOnClickListener(v->{multiplier=n;refreshMode();}); }
        root.addView(speeds,lp(-1,48));

        LinearLayout actions=new LinearLayout(this); actions.setGravity(Gravity.CENTER_VERTICAL);
        Button toggle=button("START LOCAL SIM"); actions.addView(toggle,new LinearLayout.LayoutParams(0,dp(46),1));
        toggle.setOnClickListener(v->{simulation=!simulation; applySimulation(); toggle.setText(simulation?"STOP SIMULATION":"START LOCAL SIM");refreshMode();});
        Button zero=button("ZERO"); LinearLayout.LayoutParams zp=lp(72,46); zp.leftMargin=dp(8); actions.addView(zero,zp);
        zero.setOnClickListener(v->{simulation=true;multiplier=100;applySimulation();web.evaluateJavascript("window.__grimyFastForward && window.__grimyFastForward()",null);refreshMode();});
        LinearLayout.LayoutParams ap=lp(-1,52); ap.topMargin=dp(6); root.addView(actions,ap);

        mode=text("SIMULATION OFF  •  REAL SERVER STATE UNCHANGED",10,0xFFFFB1C8);
        mode.setPadding(dp(10),0,dp(10),0); mode.setBackground(bg(0xFF281722,12,0xFF65324B));
        LinearLayout.LayoutParams mp=lp(-1,34); mp.topMargin=dp(5); root.addView(mode,mp);

        web=new WebView(this); web.setBackgroundColor(Color.BLACK);
        WebSettings ws=web.getSettings(); ws.setJavaScriptEnabled(true); ws.setDomStorageEnabled(true);
        ws.setLoadWithOverviewMode(true); ws.setUseWideViewPort(true);
        web.setWebViewClient(new WebViewClient(){
            @Override public void onPageFinished(WebView view,String url){
                address.setText(url); applySimulation();
                view.evaluateJavascript("(function(){var t=document.body?document.body.innerText:'';var server=/api|fetch\\(|XMLHttpRequest|graphql/i.test(document.documentElement.innerHTML);return 'Page loaded. Server-backed requests may control release access; local timer changes cannot authorize downloads.'})()",null);
                status.setText("PAGE LOADED  •  CHECK DOWNLOAD BUTTON ON SITE");
            }
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r){return false;}
        });
        status=text("READY  •  OPEN A COUNTDOWN PAGE",10,0xFFBEB6C7);
        LinearLayout.LayoutParams sp=lp(-1,28); sp.topMargin=dp(3); root.addView(status,sp);
        LinearLayout.LayoutParams wp=new LinearLayout.LayoutParams(-1,0,1); wp.topMargin=dp(5); root.addView(web,wp);
        web.loadUrl(startUrl);
    }
    private Button button(String s){
        Button b=new Button(this); b.setText(s); b.setTextSize(11); b.setTextColor(Color.WHITE);
        b.setAllCaps(false); b.setTypeface(Typeface.DEFAULT_BOLD); b.setPadding(dp(4),0,dp(4),0);
        b.setBackground(bg(0xFF302637,14,0xFF725064)); return b;
    }
    private void loadAddress(){
        String u=address.getText().toString().trim(); if(!u.matches("(?i)^https?://.*"))u="https://"+u;
        web.loadUrl(u);
    }
    private void refreshMode(){
        mode.setText((simulation?"LOCAL SIMULATION ON":"SIMULATION OFF")+"  •  "+multiplier+"×  •  SERVER ACCESS NOT BYPASSED");
    }
    private void applySimulation(){
        if(web==null)return;
        String js="(function(){if(!window.__grimyOriginalSetInterval){window.__grimyOriginalSetInterval=window.setInterval;window.__grimyOriginalSetTimeout=window.setTimeout;window.__grimyFastForward=function(){document.querySelectorAll('[data-countdown],.countdown,#countdown').forEach(function(e){e.textContent='00:00:00'});};}var f="+(simulation?multiplier:1)+";window.setInterval=function(fn,ms){return window.__grimyOriginalSetInterval(fn,Math.max(1,Number(ms||0)/f));};window.setTimeout=function(fn,ms){return window.__grimyOriginalSetTimeout(fn,Math.max(1,Number(ms||0)/f));};})();";
        web.evaluateJavascript(js,null);
    }
    @Override public void onBackPressed(){if(web!=null&&web.canGoBack())web.goBack();else super.onBackPressed();}
    @Override protected void onDestroy(){if(web!=null)web.destroy();super.onDestroy();}
}
