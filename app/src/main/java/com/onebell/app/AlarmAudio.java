package com.onebell.app;
import android.content.Context;
import android.content.SharedPreferences;
public final class AlarmAudio {
 private static SharedPreferences p(Context c){return c.getSharedPreferences("alarm_audio_v2",0);}
 public static String uri(Context c,int id){return p(c).getString("uri_"+id,BellSettings.soundUri(c));}
 public static String name(Context c,int id){return p(c).getString("name_"+id,BellSettings.soundName(c));}
 public static void set(Context c,int id,String uri,String name){p(c).edit().putString("uri_"+id,uri).putString("name_"+id,name).apply();}
 public static void clear(Context c,int id){p(c).edit().remove("uri_"+id).remove("name_"+id).apply();}
}