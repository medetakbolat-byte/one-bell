package com.onebell.app;
import android.app.*;
import android.content.*;
import android.content.res.AssetFileDescriptor;
import android.media.*;
import android.net.Uri;
import android.os.*;
import java.util.HashSet;
public final class BellPlayer extends Service {
 private static final String CHANNEL="one_bell_playback";
 private static volatile boolean active=false;
 public static boolean isActive(){return active;}
 public static void stop(Context c){active=false;c.stopService(new Intent(c,BellPlayer.class));}
 private final HashSet<MediaPlayer> players=new HashSet<>();
 public static void play(Context c,String uri,String name){
   Intent i=new Intent(c,BellPlayer.class).putExtra("uri",uri).putExtra("name",name);
   active=true;
   try{if(Build.VERSION.SDK_INT>=26)c.startForegroundService(i);else c.startService(i);}catch(RuntimeException e){active=false;throw e;}
 }
 public static void playOnce(Context c,Runnable done){play(c,"","One Bell");}
 @Override public IBinder onBind(Intent i){return null;}
 @Override public int onStartCommand(Intent i,int flags,int startId){
   if(i!=null && "STOP".equals(i.getAction())){stopSelf();return START_NOT_STICKY;}
   NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
   if(Build.VERSION.SDK_INT>=26){NotificationChannel ch=new NotificationChannel(CHANNEL,"Bell playback",NotificationManager.IMPORTANCE_LOW);ch.setSound(null,null);nm.createNotificationChannel(ch);}
   Intent stop=new Intent(this,BellPlayer.class).setAction("STOP");
   PendingIntent pi=PendingIntent.getService(this,44,stop,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
   Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(this,CHANNEL):new Notification.Builder(this);
   startForeground(44,b.setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("One Bell").setContentText(i==null?"Playing":i.getStringExtra("name")).setOngoing(true).addAction(android.R.drawable.ic_media_pause,"Stop",pi).build());
   if(i==null){if(players.isEmpty())stopSelf();return START_NOT_STICKY;}
   active=true;
   String uri=i.getStringExtra("uri");
   MediaPlayer p=new MediaPlayer();players.add(p);
   try{
    p.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
    p.setWakeMode(this,PowerManager.PARTIAL_WAKE_LOCK);
    if(uri!=null&&!uri.isEmpty())p.setDataSource(this,Uri.parse(uri));
    else try(AssetFileDescriptor fd=getResources().openRawResourceFd(R.raw.one_bell)){p.setDataSource(fd.getFileDescriptor(),fd.getStartOffset(),fd.getLength());}
    float v=BellSettings.volume(this);p.setVolume(v,v);p.setLooping(false);
    p.setOnCompletionListener(this::finish);
    p.setOnErrorListener((mp,w,e)->{finish(mp);return true;});
    p.setOnPreparedListener(mp->{if(players.contains(mp))mp.start();});
    p.prepareAsync();
   }catch(Exception e){finish(p);}
   return START_NOT_STICKY;
 }
 private void finish(MediaPlayer p){if(players.remove(p)){try{p.release();}catch(Exception ignored){}}if(players.isEmpty()){active=false;stopSelf();}}
 @Override public void onDestroy(){for(MediaPlayer p:players){try{p.release();}catch(Exception ignored){}}players.clear();active=false;stopForeground(true);super.onDestroy();}
}