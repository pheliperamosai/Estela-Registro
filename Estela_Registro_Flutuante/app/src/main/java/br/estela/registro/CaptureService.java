package br.estela.registro;

import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.graphics.*;
import android.hardware.display.*;
import android.media.*;
import android.media.projection.*;
import android.os.*;
import android.view.WindowManager;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.*;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

/** User-authorized screen capture. Only reads explicit result labels; never sends input. */
public final class CaptureService extends Service {
    static boolean active=false;
    static String message="desligado";
    private final Handler main=new Handler(Looper.getMainLooper());
    private final ResultReader.Gate gate=new ResultReader.Gate();
    private MediaProjection projection;
    private VirtualDisplay display;
    private ImageReader reader;
    private TextRecognizer recognizer;
    private boolean busy, destroyed;
    private int width,height,density,generation;
    private long nextRead;
    @Override public IBinder onBind(Intent intent){return null;}
    private void state(String s){if(!s.equals(message)){message=s;OverlayService.updateCapture();}}
    @Override public int onStartCommand(Intent intent,int flags,int id){
        if(intent==null||"stop".equals(intent.getAction())){stopSelf();return START_NOT_STICKY;}
        if(active)return START_NOT_STICKY;
        Intent data=Build.VERSION.SDK_INT>=33?intent.getParcelableExtra("data",Intent.class):intent.getParcelableExtra("data");
        if(data==null){stopSelf();return START_NOT_STICKY;}
        try{
            NotificationManager nm=getSystemService(NotificationManager.class);
            nm.createNotificationChannel(new NotificationChannel("estela_ocr","Leitura de resultados",NotificationManager.IMPORTANCE_LOW));
            PendingIntent stop=PendingIntent.getService(this,22,new Intent(this,CaptureService.class).setAction("stop"),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
            Notification n=new Notification.Builder(this,"estela_ocr").setSmallIcon(android.R.drawable.ic_menu_camera).setContentTitle("Estela: leitura de resultados ativa").setContentText("Captura autorizada; OCR local. Toque em Parar para encerrar.").setOngoing(true).addAction(new Notification.Action.Builder(null,"Parar",stop).build()).build();
            if(Build.VERSION.SDK_INT>=29)startForeground(2,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);else startForeground(2,n);
            projection=getSystemService(MediaProjectionManager.class).getMediaProjection(intent.getIntExtra("result",Activity.RESULT_CANCELED),data);
            if(projection==null)throw new IllegalStateException("Sem autorização");
            recognizer=TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
            density=getResources().getDisplayMetrics().densityDpi;
            projection.registerCallback(callback,main);
            WindowManager wm=getSystemService(WindowManager.class);
            android.util.DisplayMetrics metrics=new android.util.DisplayMetrics();
            wm.getDefaultDisplay().getRealMetrics(metrics);
            resize(metrics.widthPixels,metrics.heightPixels);
            display=projection.createVirtualDisplay("Estela OCR",width,height,density,DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,reader.getSurface(),null,main);
            active=true;state("procurando resultados");
        }catch(RuntimeException e){android.util.Log.e("EstelaOCR","Falha ao iniciar",e);state("falha ao iniciar");Toast.makeText(this,"OCR não iniciou: "+e.getClass().getSimpleName(),Toast.LENGTH_LONG).show();stopSelf();}
        return START_NOT_STICKY;
    }
    private final MediaProjection.Callback callback=new MediaProjection.Callback(){
        @Override public void onStop(){stopSelf();}
        @Override public void onCapturedContentResize(int w,int h){if(!destroyed&&w>0&&h>0)try{resize(w,h);}catch(RuntimeException e){state("falha ao redimensionar");stopSelf();}}
    };
    private void resize(int w,int h){
        float scale=Math.min(1f,1600f/Math.max(w,h));int nw=Math.max(1,Math.round(w*scale)),nh=Math.max(1,Math.round(h*scale));
        if(reader!=null&&width==nw&&height==nh)return;
        generation++;gate.resetPending();
        ImageReader old=reader;
        width=nw;height=nh;reader=ImageReader.newInstance(width,height,PixelFormat.RGBA_8888,2);
        reader.setOnImageAvailableListener(this::frame,main);
        if(display!=null){display.setSurface(null);display.resize(width,height,density);display.setSurface(reader.getSurface());}
        if(old!=null)old.close();
    }
    @Override public void onConfigurationChanged(android.content.res.Configuration c){super.onConfigurationChanged(c);if(Build.VERSION.SDK_INT<34&&active){android.util.DisplayMetrics m=new android.util.DisplayMetrics();getSystemService(WindowManager.class).getDefaultDisplay().getRealMetrics(m);resize(m.widthPixels,m.heightPixels);}}
    private void frame(ImageReader source){
        if(destroyed||source!=reader)return;
        Bitmap raw=null, bitmap=null;
        try(Image img=source.acquireLatestImage()){
            if(img==null||!active||busy||SystemClock.elapsedRealtime()<nextRead)return;
            Image.Plane p=img.getPlanes()[0];int stride=p.getRowStride(),pixel=p.getPixelStride();
            if(pixel!=4||stride%4!=0)return;
            raw=Bitmap.createBitmap(stride/4,img.getHeight(),Bitmap.Config.ARGB_8888);p.getBuffer().rewind();raw.copyPixelsFromBuffer(p.getBuffer());
            bitmap=Bitmap.createBitmap(raw,0,0,img.getWidth(),img.getHeight());
            if(raw!=bitmap)raw.recycle();
        }catch(RuntimeException e){if(raw!=null&&!raw.isRecycled())raw.recycle();if(bitmap!=null&&!bitmap.isRecycled())bitmap.recycle();nextRead=SystemClock.elapsedRealtime()+3000;return;}
        if(bitmap==null)return;
        busy=true;nextRead=SystemClock.elapsedRealtime()+2000;
        final Bitmap frame=bitmap;final int gen=generation;
        SharedPreferences prefs=getSharedPreferences("estela",0);final int f=prefs.getInt("fps",0),a=prefs.getInt("aim",0);
        try{recognizer.process(InputImage.fromBitmap(frame,0)).addOnCompleteListener(task->{
            try{
                if(destroyed||gen!=generation)return;
                if(!task.isSuccessful()){state("erro de leitura; nova tentativa automática");return;}
                if(f!=prefs.getInt("fps",0)||a!=prefs.getInt("aim",0)){gate.resetPending();return;}
                ResultReader.Result found=ResultReader.parse(task.getResult().getText());
                ResultReader.Result result=gate.accept(found,f+":"+a);
                if(result!=null){LogBook book=new LogBook(prefs.getString("csv",""));book.add(f,a,"lote",result.damage,result.rate);prefs.edit().putString("csv",book.csv()).apply();message="salvo: "+result.damage+" / "+result.rate+"%";OverlayService.updateCapture();}
                else if(found==null)state("procurando resultados");
                else if(!message.startsWith("salvo:"))state("confirmando resultado");
            }catch(RuntimeException e){android.util.Log.e("EstelaOCR","Falha na leitura",e);state("resultado não salvo");}
            finally{frame.recycle();busy=false;}
        });}catch(RuntimeException e){frame.recycle();busy=false;state("erro de leitura");}
    }
    @Override public void onDestroy(){destroyed=true;active=false;if(display!=null)display.release();if(reader!=null)reader.close();if(projection!=null){projection.unregisterCallback(callback);projection.stop();}if(recognizer!=null)recognizer.close();stopForeground(STOP_FOREGROUND_REMOVE);state("desligado");super.onDestroy();}
}
