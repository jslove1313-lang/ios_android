package dev.iphone17;

import android.app.*;
import android.os.*;
import android.content.*;
import android.net.Uri;
import android.database.Cursor;
import android.provider.OpenableColumns;
import android.app.DownloadManager;
import android.widget.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.*;
import java.io.*;
import java.net.*;
import java.util.zip.*;

public class MainActivity extends Activity {
    private LinearLayout root, body;
    private TextView status;
    private static final int PICK_IPSW=101, PICK_APK=102, PICK_IMAGE=103, PICK_CONTACT=104;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(244,246,250));
        getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        showHome();
    }
    private TextView text(String value,int size,int color,boolean bold) {
        TextView t=new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        t.setPadding(0,6,0,6); return t;
    }
    private void base(String subtitle) {
        root=new LinearLayout(this); root.setOrientation(1); root.setBackgroundColor(Color.rgb(244,246,250)); root.setPadding(24,28,24,12);
        root.addView(text("Project iPhone 17",27,Color.rgb(24,29,42),true));
        root.addView(text(subtitle,13,Color.rgb(105,113,128),false));
        ScrollView scroll=new ScrollView(this); body=new LinearLayout(this); body.setOrientation(1); body.setPadding(0,18,0,20); scroll.addView(body);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout nav=new LinearLayout(this); nav.setBackgroundColor(Color.WHITE);
        String[][] tabs={{"Home","⌂"},{"Firmware","↓"},{"Connect","⌁"},{"Apps","▦"},{"Settings","⚙"}};
        for(String[] tab:tabs){Button b=new Button(this);b.setText(tab[1]+"\n"+tab[0]);b.setTextSize(10);b.setAllCaps(false);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.WHITE));b.setOnClickListener(v->navigate(tab[0]));nav.addView(b,new LinearLayout.LayoutParams(0,58,1));}
        root.addView(nav); setContentView(root);
    }
    private void card(String title,String detail,Runnable action) {
        LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(16,12,16,12);box.setBackgroundColor(Color.WHITE);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=10;body.addView(box,lp);
        box.addView(text(title,17,Color.rgb(30,37,53),true));box.addView(text(detail,12,Color.rgb(105,113,128),false));
        Button b=new Button(this);b.setText("Open");b.setAllCaps(false);b.setOnClickListener(v->action.run());box.addView(b);
    }
    private void navigate(String page){switch(page){case "Home":showHome();break;case "Firmware":showFirmware();break;case "Connect":showConnect();break;case "Apps":showApps();break;default:showSettings();}}
    private void showHome(){
        base("Independent Android environment · iOS-inspired interface");
        body.addView(text("Hello.",25,Color.rgb(34,45,70),true));
        body.addView(text("A unified mobile workspace for Galaxy S26.",14,Color.DKGRAY,false));
        card("Firmware Manager","Download official firmware files or import an IPSW archive.",this::showFirmware);
        card("Phone & Messages","Open Galaxy system dialer and messaging apps.",this::showConnect);
        card("Apps & Camera","Open Android apps, camera, photos and package installer.",this::showApps);
        card("System settings","Network, display, permissions and device information.",this::showSettings);
        body.addView(text("Compatibility note: this is an Android application. It does not boot Apple's iOS kernel or authenticate as genuine iPhone hardware.",12,Color.GRAY,false));
    }
    private void showFirmware(){
        base("Firmware · official sources and local IPSW inspection");
        card("Import IPSW","Choose an .ipsw file. The app scans its ZIP entries and looks for BuildManifest.plist.",()->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,PICK_IPSW);});
        card("Browse Apple firmware catalog","Open the public firmware catalog in your browser. Downloads and signing status depend on Apple's current availability.",()->open("https://ipsw.me/"));
        card("Download a firmware URL","Paste an official HTTPS firmware URL and hand the download to Android Download Manager.",()->downloadDialog());
        card("Firmware limitations","IPSW files can be stored and inspected here; they cannot be installed or booted as iOS on Galaxy S26.",()->message("An IPSW is built for Apple hardware, boot chain and security components. Importing it does not make it executable on Android."));
        status=text("No firmware selected.",12,Color.rgb(70,90,120),false);body.addView(status);
    }
    private void downloadDialog(){
        EditText input=new EditText(this);input.setSingleLine(true);input.setHint("https://...");
        new AlertDialog.Builder(this).setTitle("Firmware download URL").setView(input).setNegativeButton("Cancel",null).setPositiveButton("Download",(d,w)->{
            String u=input.getText().toString().trim();
            try{Uri uri=Uri.parse(u);if(!"https".equalsIgnoreCase(uri.getScheme()))throw new IllegalArgumentException("HTTPS required");
                DownloadManager.Request req=new DownloadManager.Request(uri).setTitle("Project iPhone 17 firmware").setDescription("Downloading firmware archive").setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED).setAllowedOverMetered(true).setAllowedOverRoaming(false);
                req.setDestinationInExternalFilesDir(this,Environment.DIRECTORY_DOWNLOADS,"firmware.ipsw");
                ((DownloadManager)getSystemService(DOWNLOAD_SERVICE)).enqueue(req);message("Download queued in Android Download Manager.");
            }catch(Exception e){message("Invalid URL. Use a complete HTTPS firmware URL.");}
        }).show();
    }
    private void showConnect(){
        base("Galaxy hardware bridge · Android-supported intents");
        card("Phone","Open the system dialer. Call control remains with Android's phone app.",()->launch(Intent.ACTION_DIAL,null));
        card("Messages","Open the default SMS app. Sending and receiving remain under Android permissions/default-app rules.",()->launch(Intent.ACTION_SENDTO,Uri.parse("smsto:")));
        card("Contacts","Open the system contacts picker.",()->launch(Intent.ACTION_PICK,android.provider.ContactsContract.Contacts.CONTENT_URI));
        card("Camera","Launch the installed camera app.",()->launchMedia());
        card("Photos","Open the system photo picker.",()->{Intent i=new Intent(Intent.ACTION_GET_CONTENT);i.setType("image/*");startActivityForResult(i,PICK_IMAGE);});
        card("Network settings","Open Android network settings; cellular-data controls are system-owned.",()->launch(android.provider.Settings.ACTION_WIRELESS_SETTINGS,null));
    }
    private void launchMedia(){try{Intent i=new Intent("android.media.action.IMAGE_CAPTURE");startActivity(i);}catch(Exception e){message("No camera application is available.");}}
    private void showApps(){
        base("Android app ecosystem");
        card("Browse Google Play","Open Play Store search. Availability depends on Google Play services and account.",()->open("https://play.google.com/store/apps"));
        card("Install APK","Choose an APK and pass it to Android's package installer. Android may require user confirmation.",()->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("application/vnd.android.package-archive");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,PICK_APK);});
        card("Installed apps","Open Android application settings to manage installed apps.",()->launch(android.provider.Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS,null));
    }
    private void showSettings(){
        base("Application and device settings");
        card("Android settings","Open the system Settings app.",()->launch(android.provider.Settings.ACTION_SETTINGS,null));
        card("App permissions","Review permissions granted to Project iPhone 17.",()->launch(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+getPackageName())));
        card("About this project","Independent Android app with iOS-inspired UI. Not an Apple operating system, iPhone emulator or Apple-certified client.",()->message("Project iPhone 17 · version 0.2.0\nTarget device: Galaxy S26\nRoot: not required"));
    }
    private void launch(String action,Uri uri){try{Intent i=new Intent(action);if(uri!=null)i.setData(uri);startActivity(i);}catch(Exception e){message("The requested Android app or activity is unavailable.");}}
    private void open(String url){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(Exception e){message("No browser available.");}}
    private void message(String s){new AlertDialog.Builder(this).setMessage(s).setPositiveButton("OK",null).show();}
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);if(result!=RESULT_OK||data==null||data.getData()==null)return;
        Uri uri=data.getData();
        if(request==PICK_IPSW){inspectIpsw(uri);}
        else if(request==PICK_APK){try{Intent i=new Intent(Intent.ACTION_VIEW);i.setDataAndType(uri,"application/vnd.android.package-archive");i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(i);}catch(Exception e){message("Unable to open APK installer.");}}
        else if(request==PICK_IMAGE){message("Photo selected: "+uri.getLastPathSegment());}
    }
    private void inspectIpsw(Uri uri){
        status.setText("Inspecting archive…");
        new Thread(()->{String msg;int count=0;boolean manifest=false,restore=false;
            try(InputStream raw=getContentResolver().openInputStream(uri);ZipInputStream zip=new ZipInputStream(new BufferedInputStream(raw))){
                ZipEntry e;while((e=zip.getNextEntry())!=null&&count<100000){count++;if("BuildManifest.plist".equals(e.getName()))manifest=true;if(e.getName().toLowerCase().contains("restore.plist"))restore=true;zip.closeEntry();}
                msg="Archive scan complete\nEntries scanned: "+count+"\nBuildManifest.plist: "+(manifest?"found":"not found in scanned entries")+"\nRestore metadata: "+(restore?"found":"not found in scanned entries")+"\nSignature and device compatibility: not verified.";
            }catch(Exception ex){msg="Could not read archive: "+ex.getClass().getSimpleName();}
            final String result=msg;runOnUiThread(()->message(result));
        }).start();
    }
}
