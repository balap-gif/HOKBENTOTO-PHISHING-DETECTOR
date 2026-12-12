package com.hokbentoto.phishingdetector;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.content.SharedPreferences;
import org.json.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;

public class MainActivity extends Activity {
  private final int gold=Color.rgb(255,196,0), navy=Color.rgb(12,13,20), muted=Color.rgb(190,195,207), white=Color.WHITE;
  private EditText serverInput, domainsInput;
  private TextView status, progress, results;
  private Button start, stop;
  private ExecutorService executor=Executors.newSingleThreadExecutor();
  private volatile boolean cancelled=false;
  private SharedPreferences prefs;

  @Override public void onCreate(Bundle b){ super.onCreate(b); getWindow().setStatusBarColor(navy); getWindow().setNavigationBarColor(navy); prefs=getSharedPreferences("detector",MODE_PRIVATE); buildUi(); }
  private void buildUi(){
    ScrollView sc=new ScrollView(this); LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(22,24,22,28); root.setBackgroundColor(navy); sc.addView(root); setContentView(sc);
    add(root,"♛ HOKBENTOTO",27,gold,true,Gravity.CENTER); add(root,"PHISHING DETECTOR",19,white,true,Gravity.CENTER); add(root,"BRAND PROTECTION MONITOR • V3.0",11,muted,true,Gravity.CENTER); gap(root,20);
    add(root,"ALAMAT SERVER SCANNER (HTTPS)",12,muted,true,Gravity.LEFT);
    serverInput=new EditText(this); serverInput.setSingleLine(true); serverInput.setTextColor(white); serverInput.setHintTextColor(muted); serverInput.setHint("https://server-anda.example"); serverInput.setText(prefs.getString("server","")); root.addView(serverInput,lp());
    add(root,"DOMAIN RESMI (pisahkan dengan koma)",12,muted,true,Gravity.LEFT);
    domainsInput=new EditText(this); domainsInput.setTextColor(white); domainsInput.setHintTextColor(muted); domainsInput.setHint("contoh: domainresmi.com, domainresmi.id"); domainsInput.setText(prefs.getString("domains","")); root.addView(domainsInput,lp());
    TextView note=add(root,"Kunci API pencarian disimpan di server, bukan di APK. Daftarkan semua domain resmi sebelum pemindaian.",11,muted,false,Gravity.LEFT); gap(root,14);
    status=card(root,"STATUS","SIAP"); gap(root,10); progress=card(root,"PROGRES","0 / 10 HASIL"); gap(root,16);
    start=new Button(this); start.setText("▶  START SCANNING"); start.setAllCaps(false); start.setTextColor(Color.BLACK); start.setTextSize(16); start.setBackgroundTintList(android.content.res.ColorStateList.valueOf(gold)); root.addView(start,lp());
    stop=new Button(this); stop.setText("■  STOP"); stop.setAllCaps(false); stop.setEnabled(false); root.addView(stop,lp()); gap(root,16);
    add(root,"HASIL PEMERIKSAAN",16,white,true,Gravity.LEFT);
    results=add(root,"Belum ada pemindaian. Isi alamat server HTTPS dan domain resmi, lalu tekan START.",13,muted,false,Gravity.LEFT);
    start.setOnClickListener(v->beginScan()); stop.setOnClickListener(v->{cancelled=true; status.setText("DIHENTIKAN"); stop.setEnabled(false); start.setEnabled(true);});
  }
  private void beginScan(){
    String server=serverInput.getText().toString().trim().replaceAll("/$",""); String domains=domainsInput.getText().toString().trim();
    if(!server.startsWith("https://")){ status.setText("PERIKSA SERVER"); results.setText("Masukkan URL server yang diawali https://. Jangan masukkan kunci API di sini."); return; }
    if(domains.isEmpty()){ status.setText("DOMAIN RESMI DIPERLUKAN"); results.setText("Masukkan minimal satu domain resmi HOKBENTOTO agar situs resmi tidak salah ditandai."); return; }
    prefs.edit().putString("server",server).putString("domains",domains).apply(); cancelled=false; start.setEnabled(false); stop.setEnabled(true); status.setText("MENGHUBUNGI SERVER..."); progress.setText("0 / 10 HASIL"); results.setText("Memulai pemeriksaan. Chrome tidak dibuka dan tab lain tidak disentuh.");
    executor.execute(()->{ try{
      JSONObject req=new JSONObject(); req.put("query","HOKBENTOTO"); req.put("officialDomains",domains); req.put("limit",10);
      HttpURLConnection c=(HttpURLConnection)new URL(server+"/scan").openConnection(); c.setRequestMethod("POST"); c.setConnectTimeout(15000); c.setReadTimeout(45000); c.setDoOutput(true); c.setRequestProperty("Content-Type","application/json; charset=utf-8");
      try(OutputStream os=c.getOutputStream()){os.write(req.toString().getBytes(StandardCharsets.UTF_8));}
      int code=c.getResponseCode(); InputStream is=(code>=200&&code<300)?c.getInputStream():c.getErrorStream(); String body=read(is); c.disconnect(); if(code<200||code>=300) throw new Exception("Server HTTP "+code+": "+body);
      JSONObject data=new JSONObject(body); JSONArray items=data.optJSONArray("results"); if(items==null) items=new JSONArray(); final JSONArray arr=items;
      runOnUiThread(()->{ if(cancelled)return; status.setText("PEMERIKSAAN SELESAI"); progress.setText(arr.length()+" / 10 HASIL"); render(arr); start.setEnabled(true); stop.setEnabled(false); });
    }catch(Exception e){runOnUiThread(()->{status.setText("GAGAL MENGHUBUNGI SERVER"); results.setText("Pemindaian belum berjalan: "+e.getMessage()+"\nPeriksa server, API key, dan koneksi internet."); start.setEnabled(true); stop.setEnabled(false);});}});
  }
  private void render(JSONArray a){ StringBuilder s=new StringBuilder(); if(a.length()==0){s.append("Tidak ada hasil organik yang dikembalikan provider.");} for(int i=0;i<a.length();i++){JSONObject x=a.optJSONObject(i); if(x==null)continue; s.append("\n#").append(x.optInt("rank",i+1)).append("  ").append(x.optString("verdict","PERLU DITINJAU")).append("\n").append(x.optString("title","(tanpa judul)")).append("\nDomain: ").append(x.optString("domain","-")).append("\nURL hasil: ").append(x.optString("url","-")).append("\nURL akhir: ").append(x.optString("finalUrl","belum diperiksa")).append("\nAlasan: ").append(x.optString("reason","Tidak ada alasan tambahan")).append("\n-------------------------\n");} results.setText(s.toString()); }
  private String read(InputStream in)throws Exception{ if(in==null)return ""; ByteArrayOutputStream b=new ByteArrayOutputStream(); byte[] buf=new byte[4096]; int n; while((n=in.read(buf))!=-1)b.write(buf,0,n); return b.toString("UTF-8"); }
  private TextView card(LinearLayout root,String label,String value){LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(16,13,16,13);box.setBackgroundColor(Color.rgb(31,32,43));TextView a=add(box,label,11,muted,true,Gravity.LEFT);TextView b=add(box,value,21,gold,true,Gravity.LEFT);root.addView(box,lp());return b;}
  private TextView add(LinearLayout p,String t,int z,int c,boolean bold,int g){TextView v=new TextView(this);v.setText(t);v.setTextSize(z);v.setTextColor(c);v.setGravity(g);v.setPadding(0,5,0,5);if(bold)v.setTypeface(null,Typeface.BOLD);p.addView(v,lp());return v;}
  private void gap(LinearLayout p,int h){View v=new View(this);p.addView(v,new LinearLayout.LayoutParams(1,h));}
  private LinearLayout.LayoutParams lp(){return new LinearLayout.LayoutParams(-1,-2);}
  @Override protected void onDestroy(){super.onDestroy();cancelled=true;executor.shutdownNow();}
}
