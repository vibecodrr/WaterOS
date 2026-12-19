package org.water.home;

import android.app.*;
import android.content.*;
import android.media.AudioManager;
import android.os.*;
import android.view.KeyEvent;
import android.widget.Toast;
import java.io.*;
import java.util.concurrent.*;
import org.vosk.*;
import org.vosk.android.*;
import org.json.*;

public class WaterVoice extends Service implements RecognitionListener {
    static volatile boolean active;
    static volatile String status="Hey Water";
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private volatile boolean closing;
    private Model model;
    private Recognizer recognizer;
    private SpeechService speech;
    private PowerManager.WakeLock lock;
    public IBinder onBind(Intent i){return null;}
    public int onStartCommand(Intent i,int flags,int id){
        if(i!=null&&"stop".equals(i.getAction())){stopSelf();return START_NOT_STICKY;}
        if(active)return START_NOT_STICKY;
        active=true;status="Starting…";
        getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel("mic","Voice assistant",2));
        PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,WaterVoice.class).setAction("stop"),PendingIntent.FLAG_IMMUTABLE);
        startForeground(7,new Notification.Builder(this,"mic").setContentTitle("Hey Water · offline microphone")
            .setSmallIcon(R.drawable.drop).setContentText("Tap to stop listening").setContentIntent(stop).setOngoing(true).build());
        lock=getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"WaterOS:Speech");
        lock.acquire();
        worker.execute(()->{
            try{
                File dir=new File(getFilesDir(),"en15");
                File ready=new File(dir,"ready");
                if(!ready.exists()){copy("model",dir);ready.createNewFile();}
                if(closing)return;
                model=new Model(dir.getPath());
                String[] commands={"pause music","play music","next song","volume up","volume down","five minute timer","ten minute timer","fifteen minute timer","cancel timer","stop listening"};
                JSONArray grammar=new JSONArray();
                for(String command:commands)grammar.put("hey water "+command);
                grammar.put("[unk]");
                recognizer=new Recognizer(model,16000,grammar.toString());
                if(closing)return;
                speech=new SpeechService(recognizer,16000);
                if(!speech.startListening(this))throw new IOException("Microphone unavailable");
                if(!closing)status="●  Listening";
            }catch(Exception|LinkageError e){
                android.util.Log.e("WaterOS","Voice initialization",e);
                getMainExecutor().execute(()->onError(new IOException(e)));
            }
        });
        return START_NOT_STICKY;
    }
    void copy(String path,File dest)throws IOException{
        String[] children=getAssets().list(path);
        if(children.length>0){
            dest.mkdirs();
            for(String child:children)copy(path+"/"+child,new File(dest,child));
        }else try(InputStream in=getAssets().open(path);OutputStream out=new FileOutputStream(dest)){
            byte[] buf=new byte[65536];int n;
            while((n=in.read(buf))!=-1)out.write(buf,0,n);
        }
    }
    public void onPartialResult(String text){}
    public void onFinalResult(String text){}
    public void onTimeout(){stopSelf();}
    public void onError(Exception e){
        if(closing)return;
        Toast.makeText(this,"Voice unavailable. Check microphone access.",Toast.LENGTH_LONG).show();stopSelf();
    }
    public void onResult(String json){
        if(closing)return;
        try{
            String text=new JSONObject(json).optString("text");
            if(!text.startsWith("hey water "))return;
            String cmd=text.substring(10);
            AudioManager audio=getSystemService(AudioManager.class);
            int key=0;
            switch(cmd){
                case "stop listening":stopSelf();return;
                case "pause music":key=KeyEvent.KEYCODE_MEDIA_PAUSE;break;
                case "play music":key=KeyEvent.KEYCODE_MEDIA_PLAY;break;
                case "next song":key=KeyEvent.KEYCODE_MEDIA_NEXT;break;
                case "volume up":case "volume down":audio.adjustStreamVolume(3,cmd.endsWith("up")?1:-1,1);return;
                case "five minute timer":Home.alarm(this,5);break;
                case "ten minute timer":Home.alarm(this,10);break;
                case "fifteen minute timer":Home.alarm(this,15);break;
                case "cancel timer":Home.alarm(this,0);break;
                default:return;
            }
            if(key!=0)for(int action=0;action<2;action++)audio.dispatchMediaKeyEvent(new KeyEvent(action,key));
            else Toast.makeText(this,cmd,Toast.LENGTH_SHORT).show();
        }catch(JSONException ignored){}
    }
    public void onDestroy(){
        closing=true;active=false;status="Hey Water";
        worker.execute(()->{
            if(speech!=null){speech.cancel();speech.shutdown();}
            if(recognizer!=null)recognizer.close();
            if(model!=null)model.close();
            if(lock!=null&&lock.isHeld())lock.release();
        });
        worker.shutdown();super.onDestroy();
    }
}
