package org.water.home;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.provider.Settings;
import android.media.*;
import java.util.*;
import java.text.SimpleDateFormat;

public class Home extends Activity {
    static final String SPOT="com.spotify.music";
    static final int WHITE=0xfff6fbff, MUTED=0xffbad4e4, MINT=0xff93f2d8;
    LinearLayout root;
    TextView clock,date,voice,timer;
    Dialog sheet;
    int unit(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    TextView label(String s,int size,int color){
        TextView t=new TextView(this);
        t.setText(s);t.setTextSize(size);t.setTextColor(color);
        t.setTypeface(Typeface.create("sans-serif-medium",0));
        t.setGravity(Gravity.CENTER_VERTICAL);t.setIncludeFontPadding(false);
        return t;
    }
    GradientDrawable pill(int color,int r){
        GradientDrawable g=new GradientDrawable();g.setCornerRadius(unit(r));g.setColor(color);return g;
    }
    LinearLayout row(boolean vertical){
        LinearLayout l=new LinearLayout(this);l.setOrientation(vertical?1:0);l.setGravity(Gravity.CENTER_VERTICAL);return l;
    }
    void put(LinearLayout l,View v,int w,int h,float weight){
        l.addView(v,new LinearLayout.LayoutParams(w>0?unit(w):w,h>0?unit(h):h,weight));
    }
    void gap(LinearLayout l,int n){put(l,new Space(this),n,n,0);}
    TextView button(String s,int bg,Runnable action){
        TextView t=label(s,16,bg==MINT?0xff073633:WHITE);
        t.setPadding(unit(16),0,unit(16),0);t.setGravity(Gravity.CENTER);
        t.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x40ffffff),pill(bg,32),null));
        t.setOnClickListener(v->{v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);action.run();});
        return t;
    }
    void edge(){
        getWindow().getInsetsController().setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        getWindow().getInsetsController().hide(WindowInsets.Type.systemBars());
    }
    public void onCreate(Bundle b){
        super.onCreate(b);
        FrameLayout base=new FrameLayout(this);
        base.addView(new Cove(this));
        root=row(true);int p=unit(28);root.setPadding(p,unit(18),p,unit(22));base.addView(root);
        setContentView(base);edge();
        LinearLayout top=row(false);put(root,top,-1,52,0);
        TextView logo=label("WaterOS",21,WHITE);
        logo.setCompoundDrawablesWithIntrinsicBounds(R.drawable.drop,0,0,0);
        logo.setCompoundDrawablePadding(unit(6));put(top,logo,0,-1,1);
        voice=button("Hey Water",0x9820344a,this::listen);put(top,voice,-2,48,0);
        gap(top,10);put(top,button("Settings",0x9820344a,()->open(new Intent(Settings.ACTION_SETTINGS))),-2,48,0);
        LinearLayout hero=row(true);put(root,hero,-1,0,1);
        clock=label("",110,WHITE);clock.setLetterSpacing(-.065f);
        clock.setTypeface(Typeface.create("sans-serif-light",0));
        clock.setAutoSizeTextTypeUniformWithConfiguration(36,124,2,2);
        clock.setGravity(Gravity.BOTTOM);put(hero,clock,-1,0,3);
        date=label("",21,WHITE);date.setGravity(Gravity.TOP);put(hero,date,-1,0,1);
        TextView hint=label("Hold Spotify to search     •     Try “Hey Water, next song”",14,MUTED);
        hint.setGravity(Gravity.CENTER);put(root,hint,-1,36,0);
        LinearLayout dock=row(false);dock.setBackground(pill(0xd9112337,30));
        int pad=unit(12);dock.setPadding(pad,pad,pad,pad);put(root,dock,-1,100,0);
        TextView music=button("  Spotify",0xff18453c,()->spotify(""));
        Drawable icon=getDrawable(R.drawable.drop);
        try{icon=getPackageManager().getApplicationIcon(SPOT);}catch(Exception e){icon=null;}
        if(icon!=null){icon.setBounds(0,0,unit(34),unit(34));music.setCompoundDrawables(icon,null,null,null);}
        else music.setText("♫   Spotify");
        music.setOnLongClickListener(v->{search();return true;});
        put(dock,music,0,-1,1.15f);gap(dock,10);
        timer=button("Timer",0xff233b52,this::timers);put(dock,timer,0,-1,1);gap(dock,10);
        put(dock,button("All apps  ↗",MINT,this::apps),0,-1,1);
        root.setAlpha(0);root.animate().alpha(1).setDuration(280);
    }
    public void onNewIntent(Intent i){super.onNewIntent(i);if(sheet!=null)sheet.dismiss();}
    public void onWindowFocusChanged(boolean focus){super.onWindowFocusChanged(focus);if(focus)edge();}
    Runnable refresh=new Runnable(){public void run(){
        Date d=new Date();clock.setText(new SimpleDateFormat("HH:mm",Locale.getDefault()).format(d));
        date.setText(new SimpleDateFormat("EEEE, MMMM d",Locale.getDefault()).format(d));
        voice.setText(WaterVoice.status);
        long remaining=getSharedPreferences("water",0).getLong("end",0)-System.currentTimeMillis();
        timer.setText(remaining>0?android.text.format.DateUtils.formatElapsedTime((remaining+999)/1000):"Timer");
        root.postDelayed(this,1000);
    }};
    public void onResume(){super.onResume();refresh.run();}
    public void onPause(){root.removeCallbacks(refresh);super.onPause();}
    void open(Intent i){try{startActivity(i);}catch(Exception e){note("App unavailable on this device");}}
    void note(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    void spotify(String q){
        Intent i=getPackageManager().getLaunchIntentForPackage(SPOT);
        if(i==null){note("Install Spotify for Android first");return;}
        if(!q.isEmpty())i=new Intent(Intent.ACTION_VIEW,Uri.parse("spotify:search:"+Uri.encode(q))).setPackage(SPOT);
        open(i);
    }
    void search(){
        EditText q=new EditText(this);q.setHint("Artist, album or song");q.setSingleLine();
        new AlertDialog.Builder(this).setTitle("Search Spotify").setView(q).setPositiveButton("Search",(d,k)->spotify(q.getText().toString())).show();
    }
    void apps(){
        PackageManager pm=getPackageManager();
        List<ResolveInfo> all=pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0);
        all.removeIf(r->r.activityInfo.packageName.equals(getPackageName()));
        all.sort(new ResolveInfo.DisplayNameComparator(pm));
        sheet=new Dialog(this,android.R.style.Theme_Material_NoActionBar);
        LinearLayout panel=row(true);panel.setBackgroundColor(0xff0c2032);int p=unit(22);panel.setPadding(p,p,p,p);
        LinearLayout bar=row(false);put(panel,bar,-1,56,0);put(bar,label("All apps",28,WHITE),0,-1,1);
        put(bar,button("Done",0xff264054,()->sheet.dismiss()),-2,48,0);
        GridView grid=new GridView(this);grid.setColumnWidth(unit(126));grid.setNumColumns(GridView.AUTO_FIT);
        grid.setAdapter(new BaseAdapter(){
            public int getCount(){return all.size();}
            public Object getItem(int i){return all.get(i);}
            public long getItemId(int i){return i;}
            public View getView(int i,View old,ViewGroup parent){
                ResolveInfo r=all.get(i);TextView t=label(r.loadLabel(pm).toString(),14,WHITE);
                t.setGravity(Gravity.CENTER);t.setMaxLines(1);t.setEllipsize(android.text.TextUtils.TruncateAt.END);
                Drawable icon=r.loadIcon(pm);icon.setBounds(0,0,unit(52),unit(52));
                t.setCompoundDrawables(null,icon,null,null);t.setCompoundDrawablePadding(unit(10));
                t.setPadding(6,unit(18),6,unit(18));return t;
            }
        });
        grid.setOnItemClickListener((a,v,i,id)->{
            ActivityInfo info=all.get(i).activityInfo;sheet.dismiss();
            open(Intent.makeMainActivity(new ComponentName(info.packageName,info.name)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED));
        });
        put(panel,grid,-1,0,1);sheet.setContentView(panel);sheet.show();
        grid.setTranslationY(unit(24));grid.setAlpha(0);grid.animate().translationY(0).alpha(1).setDuration(230);
    }
    void timers(){
        int[] mins={5,10,15,25,0};
        new AlertDialog.Builder(this).setTitle("Timer").setItems(new String[]{"5 minutes","10 minutes","15 minutes","25 minutes","Cancel timer"},(d,i)->alarm(this,mins[i])).show();
    }
    static void alarm(Context c,int minutes){
        AlarmManager am=c.getSystemService(AlarmManager.class);
        PendingIntent pi=PendingIntent.getBroadcast(c,0,new Intent(c,Bell.class),PendingIntent.FLAG_IMMUTABLE);
        long end=minutes==0?0:System.currentTimeMillis()+minutes*60000L;
        am.cancel(pi);if(end>0)am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,end,pi);
        c.getSharedPreferences("water",0).edit().putLong("end",end).apply();
    }
    public static class Bell extends BroadcastReceiver{
        public void onReceive(Context c,Intent i){
            NotificationManager nm=c.getSystemService(NotificationManager.class);
            nm.createNotificationChannel(new NotificationChannel("timer","Timers",4));
            nm.notify(9,new Notification.Builder(c,"timer").setSmallIcon(R.drawable.drop).setContentTitle("Time’s up").build());
        }
    }
    void listen(){
        Intent i=new Intent(this,WaterVoice.class);
        if(WaterVoice.active){stopService(i);return;}
        if(checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=0){
            requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO},1);return;
        }
        startForegroundService(i);
    }
    public void onRequestPermissionsResult(int code,String[] permissions,int[] result){
        if(code==1&&result.length>0&&result[0]==0)listen();
    }
}
