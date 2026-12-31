package com.example.olymtrade;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.graphics.*;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import java.util.Locale;

public class MainActivity extends Activity {
    int bg=Color.rgb(16,23,34), panel=Color.rgb(28,39,54), white=Color.WHITE;
    Bitmap bitmap; ChartView chart; TextView result,detail; Button scan;
    int dp(float x){return (int)(x*getResources().getDisplayMetrics().density+0.5f);}
    TextView text(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextColor(white);t.setTextSize(size);return t;}
    Button button(String s){Button b=new Button(this);b.setText(s);b.setTextColor(white);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(panel));return b;}
    void add(LinearLayout l,View v){l.addView(v,new LinearLayout.LayoutParams(-1,-2));}
    @Override public void onCreate(Bundle b){super.onCreate(b);
        LinearLayout outer=new LinearLayout(this);outer.setOrientation(1);outer.setPadding(dp(16),dp(12),dp(16),dp(16));outer.setBackgroundColor(bg);setContentView(outer);
        TextView title=text("OLYM SCANNER",25);add(outer,title);
        TextView sub=text("Analisis visual candle • offline • eksperimental",13);add(outer,sub);
        Button auto=button("TANGKAP LAYAR OTOMATIS");add(outer,auto);auto.setOnClickListener(v->{android.media.projection.MediaProjectionManager m=(android.media.projection.MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE);startActivityForResult(m.createScreenCaptureIntent(),2);});
        Button stop=button("STOP TANGKAP LAYAR");add(outer,stop);stop.setOnClickListener(v->{stopService(new Intent(this,CaptureService.class));});
        Button pick=button("1. PILIH SCREENSHOT");add(outer,pick);
        chart=new ChartView();outer.addView(chart,new LinearLayout.LayoutParams(-1,dp(310)));
        Spinner durasi=new Spinner(this);String[] pilihan={"5 detik","10 detik","15 detik","30 detik","1 menit","2 menit","3 menit","5 menit","10 menit","15 menit","30 menit","1 jam"};ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,pilihan);durasi.setAdapter(adapter);durasi.setBackgroundColor(Color.WHITE);add(outer,durasi);
        long[] waktu={5,10,15,30,60,120,180,300,600,900,1800,3600};TextView timer=text("00:00",24);add(outer,timer);Button mulai=button("MULAI HITUNG MUNDUR");add(outer,mulai);mulai.setOnClickListener(v->{mulai.setEnabled(false);new android.os.CountDownTimer(waktu[durasi.getSelectedItemPosition()]*1000,1000){public void onTick(long ms){long s=(ms+999)/1000;timer.setText(String.format(Locale.US,"%02d:%02d",s/60,s%60));}public void onFinish(){timer.setText("PERIODE SELESAI");mulai.setEnabled(true);}}.start();});
        TextView hint=text("2. Seret pada gambar untuk memilih area grafik saja (hindari tombol, teks dan indikator).",13);add(outer,hint);
        scan=button("3. SCAN CANDLE");scan.setEnabled(false);add(outer,scan);
        ScrollView scroll=new ScrollView(this);outer.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout results=new LinearLayout(this);results.setOrientation(1);results.setPadding(0,dp(12),0,0);scroll.addView(results);
        result=text("BELUM DIANALISIS",23);add(results,result);
        detail=text("Pilih screenshot grafik candle. Gunakan timeframe dan jenis candle yang terlihat jelas.",15);add(results,detail);
        pick.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("image/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,1);});
        scan.setOnClickListener(v->analyze());
    }
    @Override protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);if(req==2){if(res==RESULT_OK && data!=null){Intent service=new Intent(this,CaptureService.class);service.putExtra("result_code",res);service.putExtra("capture_data",data);if(android.os.Build.VERSION.SDK_INT>=26)startForegroundService(service);else startService(service);}else{Toast.makeText(this,"Izin tangkap layar dibatalkan",Toast.LENGTH_SHORT).show();}return;}if(req!=1||res!=RESULT_OK||data==null)return;
        try {Uri uri=data.getData();BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;
            try(java.io.InputStream s=getContentResolver().openInputStream(uri)){BitmapFactory.decodeStream(s,null,o);}
            o.inJustDecodeBounds=false;o.inSampleSize=1;while(Math.max(o.outWidth,o.outHeight)/o.inSampleSize>1600)o.inSampleSize*=2;
            try(java.io.InputStream s=getContentResolver().openInputStream(uri)){bitmap=BitmapFactory.decodeStream(s,null,o);}
            if(bitmap==null)throw new Exception();chart.setImage(bitmap);scan.setEnabled(true);result.setText("SIAP DI-SCAN");detail.setText("Pilih area grafik dengan menyeret gambar, lalu tekan SCAN.");
        }catch(Exception e){bitmap=null;scan.setEnabled(false);result.setText("GAGAL MEMBUKA GAMBAR");detail.setText("Pilih file screenshot lain.");}}
    void analyze(){if(bitmap==null)return; Rect r=chart.selection();
        int w=r.width(),h=r.height(); if(w<30||h<30){result.setText("WAIT / TIDAK TERBACA");detail.setText("Area grafik terlalu kecil.");return;}
        // Estimate vertical center of saturated green/red candle-colored pixels in two equal time windows.
        int start=r.left+w/2, mid=(start+r.right)/2;double[] sums=new double[2];int[] counts=new int[2],greens=new int[2],reds=new int[2];float[] hsv=new float[3];
        for(int y=r.top;y<r.bottom;y++)for(int x=start;x<r.right;x++){int c=bitmap.getPixel(x,y);Color.colorToHSV(c,hsv);
            boolean green=hsv[0]>=65&&hsv[0]<=170&&hsv[1]>.38f&&hsv[2]>.30f;
            boolean red=(hsv[0]<=18||hsv[0]>=342)&&hsv[1]>.45f&&hsv[2]>.32f;
            if(green||red){int k=x<mid?0:1;counts[k]++;sums[k]+=y;if(green)greens[k]++;else reds[k]++;}}
        int threshold=Math.max(18,w*h/5000);if(counts[0]<threshold||counts[1]<threshold){result.setText("WAIT / DATA TIDAK CUKUP");detail.setText("Warna candle terdeteksi terlalu sedikit. Pilih area grafik yang lebih tepat atau gunakan screenshot lebih jelas.");return;}
        double oldY=sums[0]/counts[0],newY=sums[1]/counts[1],delta=(oldY-newY)/h;
        String trend=delta>.035?"POTENSI NAIK":delta<-.035?"POTENSI TURUN":"WAIT / SIDEWAYS";
        result.setText(trend);result.setTextColor(delta>.035?0xff49c6a1:delta<-.035?0xffff7474:0xffffca64);
        detail.setText(String.format(Locale.US,"Perubahan posisi visual: %.1f%% tinggi area\nPiksel warna lama: %d hijau / %d merah\nPiksel warna baru: %d hijau / %d merah\n\nMetode: membandingkan posisi rata-rata piksel warna candle pada dua bagian terakhir area. Ini bukan pembacaan harga, RSI, EMA, pola candle, atau sinyal terverifikasi. Warna indikator dan objek lain dapat mengacaukan hasil.\n\nHasil hanya untuk latihan/demo; jangan gunakan sebagai dasar tunggal transaksi. Tidak terhubung ke Olymp Trade dan tidak menjamin keuntungan.",delta*100,greens[0],reds[0],greens[1],reds[1]));
    }
    class ChartView extends View {
        Paint p=new Paint(3);RectF dst=new RectF(),sel=new RectF();float sx,sy;boolean dragging=false;
        ChartView(){super(MainActivity.this);setBackgroundColor(panel);}
        void setImage(Bitmap b){sel.setEmpty();invalidate();}
        void fit(){if(bitmap==null)return;float scale=Math.min((float)getWidth()/bitmap.getWidth(),(float)getHeight()/bitmap.getHeight());float w=bitmap.getWidth()*scale,h=bitmap.getHeight()*scale;dst.set((getWidth()-w)/2,(getHeight()-h)/2,(getWidth()+w)/2,(getHeight()+h)/2);}
        protected void onDraw(Canvas c){super.onDraw(c);if(bitmap==null){p.setColor(0xffaab5c4);p.setTextSize(dp(15));c.drawText("Belum ada screenshot",dp(15),dp(35),p);return;}fit();p.setColor(Color.WHITE);p.setStyle(Paint.Style.FILL);c.drawBitmap(bitmap,null,dst,p);if(!sel.isEmpty()){p.setColor(0xff49c6a1);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));c.drawRect(sel,p);p.setStyle(Paint.Style.FILL);}}
        public boolean onTouchEvent(android.view.MotionEvent e){if(bitmap==null)return false;float x=Math.max(dst.left,Math.min(dst.right,e.getX())),y=Math.max(dst.top,Math.min(dst.bottom,e.getY()));if(e.getAction()==0){sx=x;sy=y;dragging=true;sel.setEmpty();return true;}if(e.getAction()==1||e.getAction()==2){if(!dragging)return false;sel.set(Math.min(sx,x),Math.min(sy,y),Math.max(sx,x),Math.max(sy,y));if(e.getAction()==1)dragging=false;invalidate();return true;}return true;}
        Rect selection(){if(sel.isEmpty())return new Rect(0,0,bitmap.getWidth(),bitmap.getHeight());float ax=bitmap.getWidth()/dst.width(),ay=bitmap.getHeight()/dst.height();return new Rect(Math.max(0,(int)((sel.left-dst.left)*ax)),Math.max(0,(int)((sel.top-dst.top)*ay)),Math.min(bitmap.getWidth(),(int)((sel.right-dst.left)*ax)),Math.min(bitmap.getHeight(),(int)((sel.bottom-dst.top)*ay)));}
    }
}