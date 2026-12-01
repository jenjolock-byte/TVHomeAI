package com.tvhome.launcher
import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.net.wifi.*
import android.os.Build
import android.widget.*
import android.provider.Settings
import android.graphics.Color

private fun styled(d: AlertDialog) { d.show(); d.window?.setBackgroundDrawableResource(android.R.color.background_dark); listOf(-1,-2,-3).forEach { d.getButton(it)?.setTextColor(0xffff6b65.toInt()) } }
object WifiTools {
 fun show(a: Activity) {
 val w=a.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
 if(a.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED){a.requestPermissions(arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION,android.Manifest.permission.ACCESS_COARSE_LOCATION),71);return}
 val networks=try{w.scanResults.filter{it.SSID.isNotEmpty()}.distinctBy{it.SSID}.sortedByDescending{it.level}}catch(e:Exception){emptyList()}
 val d=AlertDialog.Builder(a).setTitle("Wi-Fi").setItems(networks.map{it.SSID}.toTypedArray()){_,i->connect(a,w,networks[i])}.setNeutralButton("Refresh"){_,_->try{w.startScan()}catch(_:Exception){};show(a)}.setPositiveButton("System settings"){_,_->a.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))}.setNegativeButton("Close",null).create();styled(d)
 }
 private fun connect(a:Activity,w:WifiManager,s:ScanResult){
 if(Build.VERSION.SDK_INT<29||s.capabilities.contains("EAP")||s.capabilities.contains("WEP")||s.capabilities.contains("OWE")){a.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS));return}
 val secure=s.capabilities.contains("PSK")||s.capabilities.contains("SAE")
 val input=EditText(a).apply{hint="Wi-Fi password";inputType=129;setSingleLine(true)}
 val b=AlertDialog.Builder(a).setTitle(s.SSID).setNegativeButton("Cancel",null)
 if(secure)b.setView(input)
 b.setPositiveButton("Connect"){_,_->try{val builder=WifiNetworkSuggestion.Builder().setSsid(s.SSID);if(secure){if(s.capabilities.contains("SAE")&&!s.capabilities.contains("PSK"))builder.setWpa3Passphrase(input.text.toString())else builder.setWpa2Passphrase(input.text.toString())};val result=w.addNetworkSuggestions(listOf(builder.build()));Toast.makeText(a,if(result==0)"Connection requested; approve Android prompt if shown" else "Request rejected: "+result,Toast.LENGTH_LONG).show()}catch(e:Exception){Toast.makeText(a,"Unable to request connection",Toast.LENGTH_LONG).show()}}
 styled(b.create())
 }
}
object SpeedTools {
 fun show(c:Context){
 val label=TextView(c).apply{text="Ready";textSize=24f;setTextColor(0xffff6b65.toInt());setPadding(32,24,32,24)}
 val d=AlertDialog.Builder(c).setTitle("Speedtest").setView(label).setPositiveButton("Start",null).setNegativeButton("Close",null).create();styled(d)
 d.getButton(-1).setOnClickListener{d.getButton(-1).isEnabled=false;label.text="Testing download…";Thread{try{val conn=java.net.URL("https://speed.cloudflare.com/__down?bytes=10000000").openConnection() as java.net.HttpURLConnection;conn.connectTimeout=10000;conn.readTimeout=10000;val start=System.nanoTime();var count=0L;conn.inputStream.use{stream->val buf=ByteArray(32768);while(true){val n=stream.read(buf);if(n<0)break;count+=n}};val speed=count*8000.0/(System.nanoTime()-start);conn.disconnect();label.post{label.text=String.format(java.util.Locale.US,"%.2f Mbps download",speed);d.getButton(-1).isEnabled=true}}catch(e:Exception){label.post{label.text="Test failed";d.getButton(-1).isEnabled=true}}}.start()}
 }
}
