package br.estela.registro;
import android.app.*; import android.os.*; import android.content.*; import android.net.Uri; import android.provider.Settings; import android.widget.*; import android.graphics.Color;
import java.util.Locale;

public class MainActivity extends Activity {
    TextView summary;
    @Override public void onCreate(Bundle b){super.onCreate(b); LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(24,30,24,24);l.setBackgroundColor(Color.rgb(20,29,39));
        TextView title=new TextView(this);title.setText("ESTELA · Registro de testes");title.setTextSize(23);title.setTextColor(Color.WHITE);l.addView(title);
        TextView desc=new TextView(this);desc.setText("Registro por OCR local, mediante autorização de captura de tela. Sem alteração do jogo ou automação de comandos.\n\nArraste a barra ESTELA para mover. Toque para abrir ou recolher. O modo automático registra resultados reconhecidos; o modo manual continua disponível.");desc.setTextColor(Color.LTGRAY);l.addView(desc);
        add(l,"1. Permitir sobreposição",()->startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName()))));
        add(l,"2. Abrir painel flutuante",()->{if(!Settings.canDrawOverlays(this)){Toast.makeText(this,"Autorize a sobreposição primeiro",Toast.LENGTH_LONG).show();return;} if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},10); startForegroundService(new Intent(this,OverlayService.class));moveTaskToBack(true);});
        add(l,"3. Iniciar leitura automática",()->{if(!Settings.canDrawOverlays(this)){Toast.makeText(this,"Autorize a sobreposição primeiro",Toast.LENGTH_LONG).show();return;} if(CaptureService.active){Toast.makeText(this,"Leitura já ativa",Toast.LENGTH_SHORT).show();return;} startActivityForResult(getSystemService(android.media.projection.MediaProjectionManager.class).createScreenCaptureIntent(),20);});
        add(l,"Parar leitura automática",()->stopService(new Intent(this,CaptureService.class)));
        add(l,"Fechar painel",()->{stopService(new Intent(this,CaptureService.class));stopService(new Intent(this,OverlayService.class));});
        add(l,"Copiar CSV",()->{String csv=getSharedPreferences("estela",0).getString("csv",LogBook.HEADER+"\n");((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Estela CSV",csv));Toast.makeText(this,"CSV copiado",Toast.LENGTH_SHORT).show();});
        add(l,"Compartilhar CSV como texto",()->{Intent i=new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,getSharedPreferences("estela",0).getString("csv",LogBook.HEADER+"\n"));startActivity(Intent.createChooser(i,"Enviar resultados"));});
        summary=new TextView(this);summary.setTextColor(Color.WHITE);l.addView(summary);ScrollView sc=new ScrollView(this);sc.addView(l);setContentView(sc);}
    @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==20&&result==RESULT_OK&&data!=null){startForegroundService(new Intent(this,OverlayService.class));startForegroundService(new Intent(this,CaptureService.class).putExtra("result",result).putExtra("data",data));moveTaskToBack(true);}}
    void add(LinearLayout l,String text,Runnable r){Button b=new Button(this);b.setText(text);b.setAllCaps(false);b.setOnClickListener(v->r.run());l.addView(b);}
    @Override protected void onResume(){super.onResume();if(summary!=null){LogBook b=new LogBook(getSharedPreferences("estela",0).getString("csv",""));summary.setText("Registros salvos: "+b.size()+"\nPermissão: "+(Settings.canDrawOverlays(this)?"concedida":"pendente"));}}
}
