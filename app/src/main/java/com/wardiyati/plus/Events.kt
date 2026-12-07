package com.wardiyati.plus
import org.json.JSONArray
import org.json.JSONObject
data class AlertEvent(val id:String,val at:Long,val title:String,val kind:String,val repeatMs:Long,val mode:String,val wall:JSONObject?,val windows:JSONArray?,val windowIndex:Int)
fun parseEvents(json:String):List<AlertEvent>{ val out=mutableListOf<AlertEvent>(); if(json.isBlank())return out; val arr=JSONArray(json); for(i in 0 until arr.length()){ val o=arr.getJSONObject(i); out.add(AlertEvent(o.optString("id"),o.optLong("at"),o.optString("title"),o.optString("kind","normal"),o.optLong("repeatMs"),o.optString("mode","both"),o.optJSONObject("wall"),o.optJSONArray("windows"),o.optInt("windowIndex",-1))) }; return out }
