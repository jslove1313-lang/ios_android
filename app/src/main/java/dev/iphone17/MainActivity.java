package dev.iphone17;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.widget.*;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipEntry;
public class MainActivity extends Activity {
 TextView status;
 @Override public void onCreate(Bundle b) {
 super.onCreate(b);
 LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(32,48,32,32);
 TextView title=new TextView(this); title.setText("Project iPhone 17"); title.setTextSize(28); root.addView(title);
 status=new TextView(this); status.setText("Firmware research • Runtime not implemented"); root.addView(status);
 Button pick=new Button(this); pick.setText("Import IPSW"); root.addView(pick);
 pick.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,1);});
 setContentView(root);
 }
 @Override protected void onActivityResult(int req,int result,Intent data){
 super.onActivityResult(req,result,data);
 if(req!=1||result!=RESULT_OK||data==null||data.getData()==null)return;
 android.net.Uri uri=data.getData(); status.setText("Inspecting archive...");
 new Thread(()->{String message;
 try(java.io.InputStream in=getContentResolver().openInputStream(uri);ZipInputStream zip=new ZipInputStream(in)){
 boolean found=false; int count=0; ZipEntry e;
 while((e=zip.getNextEntry())!=null && ++count<=10000){if("BuildManifest.plist".equals(e.getName())){found=true;break;}}
 message=found?"BuildManifest found. Model, version and signature not yet verified.":"BuildManifest not found.";
 }catch(Exception e){message="Archive inspection failed: "+e.getClass().getSimpleName();}
 final String output=message;runOnUiThread(()->status.setText(output));
 }).start();
 }
}
