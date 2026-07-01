package com.alomran.tactics;

import android.Manifest;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private PosterView posterView;
    private EditText formationEt, keeperEt, defendersEt, dmEt, advMidEt, strikerEt, subsEt, teamEt;
    private CheckBox arrowsCb;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT <= 28 && checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 7);
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root.setBackgroundColor(Color.rgb(5, 20, 12));

        ScrollView formScroll = new ScrollView(this);
        formScroll.setFillViewport(false);
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(10), dp(10), dp(10), dp(6));
        form.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        formScroll.addView(form);

        TextView title = new TextView(this);
        title.setText("تطبيق العمران التكتيكي");
        title.setTextColor(Color.WHITE);
        title.setTextSize(20);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        form.addView(title, new LinearLayout.LayoutParams(-1, -2));

        teamEt = addInput(form, "اسم الفريق", "العمران");
        formationEt = addInput(form, "الخطة", "3-3-1");
        keeperEt = addInput(form, "الحارس", "ابو الليث");
        defendersEt = addInput(form, "المدافعين / افصل بينهم بفاصلة", "حسونة، عبدالله، عبدالخالق");
        dmEt = addInput(form, "أمام المدافعين", "جليبيب");
        advMidEt = addInput(form, "الوسط المتقدم", "سلوم، ابو احمد");
        strikerEt = addInput(form, "رأس الحربة", "يوسف");
        subsEt = addInput(form, "البدلاء", "مصطفى عثمان");

        arrowsCb = new CheckBox(this);
        arrowsCb.setText("إظهار أسهم التحركات الهجومية والدفاعية");
        arrowsCb.setTextColor(Color.WHITE);
        arrowsCb.setTextSize(15);
        arrowsCb.setChecked(false);
        form.addView(arrowsCb);

        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        btns.setGravity(Gravity.CENTER);
        btns.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        Button drawBtn = styledButton("رسم الخطة");
        Button saveBtn = styledButton("حفظ الصورة");
        btns.addView(drawBtn, new LinearLayout.LayoutParams(0, dp(44), 1));
        btns.addView(saveBtn, new LinearLayout.LayoutParams(0, dp(44), 1));
        form.addView(btns);

        posterView = new PosterView(this);
        root.addView(formScroll, new LinearLayout.LayoutParams(-1, dp(320)));
        root.addView(posterView, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);

        drawBtn.setOnClickListener(v -> updatePoster());
        saveBtn.setOnClickListener(v -> { updatePoster(); savePoster(); });
        updatePoster();
    }

    private EditText addInput(LinearLayout parent, String hint, String value) {
        TextView label = new TextView(this);
        label.setText(hint);
        label.setTextColor(Color.rgb(216, 180, 81));
        label.setTextSize(14);
        label.setPadding(0, dp(5), 0, 0);
        parent.addView(label);
        EditText e = new EditText(this);
        e.setText(value);
        e.setTextColor(Color.WHITE);
        e.setTextSize(15);
        e.setSingleLine(true);
        e.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.rgb(8, 35, 40));
        bg.setCornerRadius(dp(10));
        bg.setStroke(dp(1), Color.rgb(216, 180, 81));
        e.setBackground(bg);
        e.setPadding(dp(10), 0, dp(10), 0);
        parent.addView(e, new LinearLayout.LayoutParams(-1, dp(42)));
        return e;
    }

    private Button styledButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setTextSize(15);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable bg = new GradientDrawable();
        bg.setOrientation(GradientDrawable.Orientation.LEFT_RIGHT);
        bg.setColors(new int[]{Color.rgb(0, 45, 65), Color.rgb(0, 20, 30)});
        bg.setCornerRadius(dp(12));
        bg.setStroke(dp(1), Color.rgb(216, 180, 81));
        b.setBackground(bg);
        return b;
    }

    private void updatePoster() {
        TacticData d = new TacticData();
        d.teamName = txt(teamEt, "العمران");
        d.formation = txt(formationEt, "3-3-1");
        d.keeper = txt(keeperEt, "ابو الليث");
        d.defenders = splitNames(txt(defendersEt, "حسونة، عبدالله، عبدالخالق"), 3, new String[]{"حسونة", "عبدالله", "عبدالخالق"});
        d.dm = txt(dmEt, "جليبيب");
        d.advanced = splitNames(txt(advMidEt, "سلوم، ابو احمد"), 2, new String[]{"سلوم", "ابو احمد"});
        d.striker = txt(strikerEt, "يوسف");
        d.subs = splitNames(txt(subsEt, "مصطفى عثمان"), 3, new String[]{"مصطفى عثمان"});
        d.showArrows = arrowsCb.isChecked();
        posterView.setData(d);
    }

    private String txt(EditText e, String def) {
        String s = e.getText().toString().trim();
        return s.isEmpty() ? def : s;
    }

    private List<String> splitNames(String s, int max, String[] defaults) {
        String[] parts = s.split("[,،/\\n]+");
        ArrayList<String> out = new ArrayList<>();
        for (String p : parts) {
            String q = p.trim();
            if (!q.isEmpty()) out.add(q);
        }
        for (String d : defaults) if (out.size() < max) out.add(d);
        while (out.size() > max) out.remove(out.size() - 1);
        return out;
    }

    private void savePoster() {
        Bitmap bmp = Bitmap.createBitmap(1080, 1600, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        posterView.drawPoster(c, 1080, 1600);
        String fileName = "AlOmran_Tactic_" + System.currentTimeMillis() + ".png";
        try {
            OutputStream os;
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
                values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
                values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/AlOmranTactics");
                ContentResolver resolver = getContentResolver();
                Uri uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                os = resolver.openOutputStream(uri);
            } else {
                File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "AlOmranTactics");
                if (!dir.exists()) dir.mkdirs();
                os = new FileOutputStream(new File(dir, fileName));
            }
            bmp.compress(Bitmap.CompressFormat.PNG, 100, os);
            if (os != null) os.close();
            Toast.makeText(this, "تم حفظ الصورة في المعرض", Toast.LENGTH_LONG).show();
        } catch (Exception ex) {
            Toast.makeText(this, "تعذر الحفظ: " + ex.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    public static class TacticData {
        String teamName = "العمران";
        String formation = "3-3-1";
        String keeper = "ابو الليث";
        List<String> defenders = new ArrayList<>();
        String dm = "جليبيب";
        List<String> advanced = new ArrayList<>();
        String striker = "يوسف";
        List<String> subs = new ArrayList<>();
        boolean showArrows = false;
    }

    public class PosterView extends View {
        private TacticData data = new TacticData();
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();
        private final Path path = new Path();

        public PosterView(Activity a) { super(a); setLayerType(View.LAYER_TYPE_SOFTWARE, null); }
        public void setData(TacticData d) { data = d; invalidate(); }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float vw = getWidth(), vh = getHeight();
            float aspect = 1080f / 1600f;
            float w = vw, h = w / aspect;
            if (h > vh) { h = vh; w = h * aspect; }
            canvas.save();
            canvas.translate((vw-w)/2f, (vh-h)/2f);
            canvas.scale(w/1080f, h/1600f);
            drawPoster(canvas, 1080, 1600);
            canvas.restore();
        }

        public void drawPoster(Canvas c, float W, float H) {
            drawBackground(c, W, H);
            drawTitleAndStadium(c);
            drawPitch(c);
            drawLogo(c, 540, 152, 68, data.teamName);
            drawBottomPanels(c);
            drawPlayers(c);
            if (data.showArrows) drawMovements(c);
        }

        private void drawBackground(Canvas c, float W, float H) {
            LinearGradient bg = new LinearGradient(0, 0, 0, H, Color.rgb(4, 38, 12), Color.rgb(1, 14, 8), Shader.TileMode.CLAMP);
            p.setShader(bg); c.drawRect(0,0,W,H,p); p.setShader(null);
            p.setColor(Color.argb(70, 0, 0, 0));
            for (int i=0;i<80;i++) c.drawCircle((i*97)%1080, (i*211)%1600, (i%7)+1, p);
        }

        private void drawTitleAndStadium(Canvas c) {
            drawCenteredText(c, "خطة " + data.formation, 540, 86, 60, Color.WHITE, true);
            p.setColor(Color.rgb(210,175,70)); p.setStrokeWidth(3);
            c.drawLine(175, 76, 392, 76, p); c.drawLine(688, 76, 905, 76, p);
            p.setColor(Color.rgb(255,230,110)); c.drawCircle(392,76,5,p); c.drawCircle(688,76,5,p);

            // top stadium stand
            r.set(70, 130, 1010, 235); p.setStyle(Paint.Style.FILL); p.setColor(Color.rgb(224,218,207)); c.drawRoundRect(r, 8,8,p);
            p.setColor(Color.rgb(110,35,45)); c.drawRect(94, 220, 986, 235, p);
            p.setColor(Color.rgb(52,36,39));
            for (int i=0;i<5;i++) c.drawRect(115, 153+i*15, 965, 158+i*15, p);
            r.set(848,150,965,218); p.setColor(Color.rgb(65,45,55)); c.drawRoundRect(r, 6,6,p);
            r.set(500,120,580,218); p.setColor(Color.rgb(230,222,212)); c.drawRoundRect(r, 8,8,p);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(3); p.setColor(Color.rgb(130,42,42)); c.drawRoundRect(r, 8,8,p); p.setStyle(Paint.Style.FILL);
        }

        private void drawPitch(Canvas c) {
            // wall / concrete border
            r.set(42, 235, 1038, 1362); p.setColor(Color.rgb(216,210,199)); p.setStyle(Paint.Style.FILL); c.drawRoundRect(r, 8, 8, p);
            r.set(72, 265, 1008, 1330); p.setColor(Color.rgb(110,25,25)); c.drawRect(r, p);
            float L=100, T=290, R=980, B=1302;
            // grass
            r.set(L,T,R,B); p.setColor(Color.rgb(20,130,18)); c.drawRect(r,p);
            int rows=11, cols=8;
            for (int i=0;i<cols;i++) {
                for(int j=0;j<rows;j++) {
                    int col = ((i+j)%2==0) ? Color.rgb(25,145,20) : Color.rgb(17,115,17);
                    p.setColor(col);
                    c.drawRect(L+i*(R-L)/cols, T+j*(B-T)/rows, L+(i+1)*(R-L)/cols, T+(j+1)*(B-T)/rows, p);
                }
            }
            // pitch lines
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(4); p.setColor(Color.WHITE);
            c.drawRect(L,T,R,B,p);
            c.drawLine(L, (T+B)/2, R, (T+B)/2, p);
            c.drawCircle((L+R)/2, (T+B)/2, 88, p);
            // penalty / boxes
            c.drawRect(374, 1165, 706, B, p);
            c.drawRect(442, 1250, 638, B, p);
            c.drawArc(new RectF(430,1118,650,1268), 200, 140, false, p);
            c.drawRect(374, T, 706, T+135, p);
            c.drawRect(442, T, 638, T+84, p);
            c.drawArc(new RectF(430,T+45,650,T+195), 20, 140, false, p);
            // center spots
            p.setStyle(Paint.Style.FILL); c.drawCircle(540,(T+B)/2,4,p); c.drawCircle(540,1210,4,p); c.drawCircle(540,385,4,p);
            // corners
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(4);
            c.drawArc(new RectF(L-28,T-28,L+28,T+28),0,90,false,p);
            c.drawArc(new RectF(R-28,T-28,R+28,T+28),90,90,false,p);
            c.drawArc(new RectF(L-28,B-28,L+28,B+28),270,90,false,p);
            c.drawArc(new RectF(R-28,B-28,R+28,B+28),180,90,false,p);
            p.setStyle(Paint.Style.FILL);
            // goals
            p.setColor(Color.rgb(230,230,230)); c.drawRect(478,1302,602,1327,p); c.drawRect(478,264,602,290,p);
            p.setColor(Color.rgb(80,80,80)); p.setStrokeWidth(2);
            for(int x=484;x<602;x+=12){ c.drawLine(x,1302,x,1327,p); c.drawLine(x,264,x,290,p); }
            for(int y=1306;y<1327;y+=6)c.drawLine(478,y,602,y,p);
            for(int y=268;y<290;y+=6)c.drawLine(478,y,602,y,p);
        }

        private void drawLogo(Canvas c, float cx, float cy, float rad, String name) {
            p.setStyle(Paint.Style.FILL); p.setColor(Color.rgb(7,28,35)); c.drawCircle(cx, cy, rad, p);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(5); p.setColor(Color.rgb(220,180,80)); c.drawCircle(cx, cy, rad-4, p);
            p.setStrokeWidth(8); p.setColor(Color.rgb(238,201,100));
            c.drawArc(new RectF(cx-38,cy-35,cx+32,cy+35), -85, 180, false, p);
            c.drawLine(cx-30, cy-14, cx+20, cy-14, p);
            c.drawLine(cx-36, cy+4, cx+26, cy+4, p);
            c.drawLine(cx-20, cy+22, cx+38, cy+22, p);
            drawCenteredText(c, name, cx, cy+rad+24, 22, Color.WHITE, true);
            p.setStyle(Paint.Style.FILL);
        }

        private void drawBottomPanels(Canvas c) {
            r.set(58, 1385, 410, 1554); drawPanel(c, r);
            drawCenteredText(c, "مفتاح المراكز", 234, 1424, 25, Color.WHITE, true);
            drawSmallKey(c, 230, 1462, "حارس مرمى", "1");
            drawSmallKey(c, 230, 1492, "مدافعون", "3");
            drawSmallKey(c, 230, 1522, "وسط", "3");
            drawSmallKey(c, 230, 1552, "مهاجم", "1");

            drawLogo(c, 540, 1458, 62, data.teamName);

            r.set(668, 1385, 1022, 1554); drawPanel(c, r);
            drawCenteredText(c, "البدلاء", 845, 1426, 27, Color.WHITE, true);
            int yy=1472; int num=12;
            for(String s: data.subs) {
                if (s == null || s.trim().isEmpty()) continue;
                drawPlayerBubble(c, 720, yy-8, 30, String.valueOf(num));
                drawNameOnlyBox(c, 850, yy, s.trim(), 170, 42);
                yy += 56; num++;
            }
        }

        private void drawSmallKey(Canvas c, int x, int y, String label, String num) {
            text.setTextAlign(Paint.Align.RIGHT); text.setTypeface(Typeface.DEFAULT_BOLD); text.setTextSize(21); text.setColor(Color.WHITE);
            c.drawText(label, x+65, y, text);
            text.setTextAlign(Paint.Align.LEFT); text.setColor(Color.rgb(70,180,255)); c.drawText(num, x+82, y, text);
        }

        private void drawPanel(Canvas c, RectF rr) {
            p.setStyle(Paint.Style.FILL); p.setColor(Color.argb(238, 3, 24, 30)); c.drawRoundRect(rr, 10, 10, p);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2); p.setColor(Color.rgb(210,165,60)); c.drawRoundRect(rr, 10, 10, p);
            p.setStyle(Paint.Style.FILL);
        }

        private void drawPlayers(Canvas c) {
            // keeper
            drawPlayer(c, 540, 1235, "1", data.keeper, 142);
            // defenders
            drawPlayer(c, 260, 1040, "2", safe(data.defenders,0,"حسونة"), 145);
            drawPlayer(c, 540, 1040, "3", safe(data.defenders,1,"عبدالله"), 150);
            drawPlayer(c, 820, 1040, "4", safe(data.defenders,2,"عبدالخالق"), 180);
            // midfield shape: one defensive mid + two advanced mids
            drawPlayer(c, 540, 780, "6", data.dm, 135);
            drawPlayer(c, 305, 610, "5", safe(data.advanced,0,"سلوم"), 130);
            drawPlayer(c, 775, 610, "7", safe(data.advanced,1,"ابو احمد"), 150);
            // striker
            drawPlayer(c, 540, 405, "8", data.striker, 125);
        }

        private String safe(List<String> l, int i, String d) { return (l!=null && l.size()>i && l.get(i)!=null && !l.get(i).trim().isEmpty()) ? l.get(i).trim() : d; }

        private void drawPlayer(Canvas c, float x, float y, String n, String name, int boxW) {
            drawPlayerBubble(c, x, y, 38, n);
            drawNameOnlyBox(c, x, y+48, name, boxW, 40);
        }

        private void drawPlayerBubble(Canvas c, float x, float y, float rad, String number) {
            RadialGradient rg = new RadialGradient(x-rad/3, y-rad/3, rad*1.2f, new int[]{Color.rgb(35,135,255), Color.rgb(0,50,150), Color.rgb(1,22,78)}, null, Shader.TileMode.CLAMP);
            p.setShader(rg); p.setStyle(Paint.Style.FILL); c.drawCircle(x, y, rad, p); p.setShader(null);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(3); p.setColor(Color.WHITE); c.drawCircle(x, y, rad, p);
            p.setStrokeWidth(2); p.setColor(Color.rgb(40,100,210)); c.drawCircle(x, y, rad-6, p);
            drawCenteredText(c, number, x, y+12, rad*0.9f, Color.WHITE, true);
            p.setStyle(Paint.Style.FILL);
        }

        private void drawNameOnlyBox(Canvas c, float x, float y, String name, int boxW, int boxH) {
            r.set(x-boxW/2f, y-boxH/2f, x+boxW/2f, y+boxH/2f);
            p.setStyle(Paint.Style.FILL); p.setColor(Color.rgb(5,28,36)); c.drawRoundRect(r, 8, 8, p);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2); p.setColor(Color.rgb(214,165,56)); c.drawRoundRect(r, 8, 8, p);
            drawCenteredText(c, name, x, y+9, 25, Color.WHITE, true);
            p.setStyle(Paint.Style.FILL);
        }

        private void drawMovements(Canvas c) {
            // yellow attacking movements
            int yellow = Color.rgb(255,220,25);
            int red = Color.rgb(255,72,50);
            arrow(c, 540, 1190, 540, 1112, yellow, false);
            arrow(c, 468, 1230, 402, 1170, yellow, false);
            arrow(c, 612, 1230, 678, 1170, yellow, false);
            arrow(c, 260, 985, 260, 845, yellow, false);
            curvedArrow(c, 305, 1005, 360, 910, yellow, false);
            arrow(c, 820, 985, 820, 845, yellow, false);
            curvedArrow(c, 775, 1005, 720, 910, yellow, true);
            arrow(c, 540, 980, 540, 860, yellow, false);
            arrow(c, 540, 720, 540, 600, yellow, false);
            curvedArrow(c, 500, 755, 410, 690, yellow, true);
            curvedArrow(c, 580, 755, 670, 690, yellow, false);
            arrow(c, 305, 560, 305, 440, yellow, false);
            curvedArrow(c, 270, 600, 230, 500, yellow, true);
            curvedArrow(c, 350, 600, 420, 540, yellow, false);
            arrow(c, 775, 560, 775, 440, yellow, false);
            curvedArrow(c, 810, 600, 850, 500, yellow, false);
            curvedArrow(c, 730, 600, 660, 540, yellow, true);
            arrow(c, 540, 360, 540, 290, yellow, false);
            curvedArrow(c, 505, 390, 390, 330, yellow, true);
            curvedArrow(c, 575, 390, 690, 330, yellow, false);

            // red dashed defensive returns
            arrow(c, 540, 465, 540, 535, red, true);
            arrow(c, 305, 680, 315, 735, red, true);
            arrow(c, 775, 680, 765, 735, red, true);
            arrow(c, 540, 840, 540, 930, red, true);
            curvedArrow(c, 260, 1090, 342, 1160, red, false, true);
            curvedArrow(c, 820, 1090, 738, 1160, red, true, true);
            arrow(c, 540, 1090, 540, 1190, red, true);
            arrow(c, 540, 1280, 540, 1335, red, true);
        }

        private void arrow(Canvas c, float x1, float y1, float x2, float y2, int color, boolean dashed) {
            p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeWidth(dashed ? 5 : 7); p.setColor(color);
            if(dashed) p.setPathEffect(new DashPathEffect(new float[]{14,10},0)); else p.setPathEffect(null);
            c.drawLine(x1,y1,x2,y2,p); p.setPathEffect(null);
            drawArrowHead(c,x1,y1,x2,y2,color,dashed?15:18);
            p.setStyle(Paint.Style.FILL);
        }

        private void curvedArrow(Canvas c, float x1, float y1, float x2, float y2, int color, boolean mirror) { curvedArrow(c,x1,y1,x2,y2,color,mirror,false); }
        private void curvedArrow(Canvas c, float x1, float y1, float x2, float y2, int color, boolean mirror, boolean dashed) {
            p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeWidth(dashed ? 5 : 7); p.setColor(color);
            if(dashed) p.setPathEffect(new DashPathEffect(new float[]{14,10},0)); else p.setPathEffect(null);
            path.reset(); path.moveTo(x1,y1);
            float cx = (x1+x2)/2 + (mirror ? 42 : -42);
            float cy = (y1+y2)/2;
            path.quadTo(cx, cy, x2, y2);
            c.drawPath(path,p); p.setPathEffect(null);
            drawArrowHead(c, cx, cy, x2, y2, color, dashed?15:18);
            p.setStyle(Paint.Style.FILL);
        }

        private void drawArrowHead(Canvas c, float x1, float y1, float x2, float y2, int color, float size) {
            double angle = Math.atan2(y2-y1, x2-x1);
            float a1 = (float)(angle - Math.PI/7), a2 = (float)(angle + Math.PI/7);
            path.reset(); path.moveTo(x2,y2);
            path.lineTo((float)(x2 - size*Math.cos(a1)), (float)(y2 - size*Math.sin(a1)));
            path.lineTo((float)(x2 - size*Math.cos(a2)), (float)(y2 - size*Math.sin(a2)));
            path.close(); p.setStyle(Paint.Style.FILL); p.setColor(color); p.setPathEffect(null); c.drawPath(path,p);
        }

        private void drawCenteredText(Canvas c, String s, float x, float y, float size, int color, boolean bold) {
            text.setShader(null); text.setColor(color); text.setTextSize(size); text.setTextAlign(Paint.Align.CENTER);
            text.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            text.setShadowLayer(4, 2, 2, Color.BLACK);
            c.drawText(s, x, y, text);
            text.clearShadowLayer();
        }
    }
}
