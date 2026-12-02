package com.onebell.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.os.PowerManager;

public final class AlarmReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c,Intent i){
        int id=i.getIntExtra(AlarmScheduler.EXTRA_ID,-1);

        if(id>=0){
            AlarmItem item=AlarmStore.get(c,id);
            if(item==null || !item.enabled) return;
            if(item!=null){
                if(item.isAlways() && item.enabled){
                    long next=AlarmScheduler.nextDaily(item.time,System.currentTimeMillis()+1000L);
                    AlarmItem tomorrow=new AlarmItem(item.id,next,AlarmItem.MODE_ALWAYS,true);
                    AlarmStore.upsert(c,tomorrow);
                    AlarmScheduler.schedule(c,tomorrow);
                }else{
                    AlarmStore.upsert(c,new AlarmItem(item.id,item.time,item.mode,false));
                }
            }
        }

        if(id>=0) BellPlayer.play(c,AlarmAudio.uri(c,id),AlarmAudio.name(c,id));
    }

    public static int volume(Context c){
        AudioManager a=(AudioManager)c.getSystemService(Context.AUDIO_SERVICE);
        if(a==null) return 0;
        int max=a.getStreamMaxVolume(AudioManager.STREAM_ALARM);
        return max==0?0:Math.round(100f*a.getStreamVolume(AudioManager.STREAM_ALARM)/max);
    }
}
