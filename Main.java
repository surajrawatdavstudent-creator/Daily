package local.daybook.planner;
import android.app.*;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.widget.*;
import android.view.*;
import android.graphics.drawable.GradientDrawable;
import android.graphics.Typeface;
import java.time.LocalDate;

import java.util.*;
import org.json.JSONArray;

public class Main extends Activity {
    LocalDate date=LocalDate.now();
    int mode;
    SharedPreferences db;
    LinearLayout body;
    ScrollView scroll;
    int INK=0xff202f2c,GREEN=0xff176557,PAPER=0xfff6f5ef,MINT=0xffcfebdf,MUTED=0xff596964,WHITE=-1;
    public void onCreate(Bundle b){
        super.onCreate(b);
        db=getSharedPreferences("days",0);
        if(b!=null){date=LocalDate.parse(b.getString("date")); mode=b.getInt("mode");}
        getWindow().setStatusBarColor(PAPER);
        getWindow().setNavigationBarColor(PAPER);
        getWindow().getDecorView().setSystemUiVisibility(8208);
        draw(false);
    }
    protected void onSaveInstanceState(Bundle b){
        super.onSaveInstanceState(b);
        b.putString("date",date.toString()); b.putInt("mode",mode);
    }
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    LinearLayout box(boolean horizontal){
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(horizontal?0:1);l.setGravity(Gravity.CENTER_VERTICAL);return l;
    }
    void tint(View v,int color,int radius){
        GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));v.setBackground(g);
    }
    TextView label(LinearLayout parent,String s,int size,int color,boolean stretch){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL); t.setPadding(dp(6),dp(6),dp(6),dp(6));
        parent.addView(t,new LinearLayout.LayoutParams(stretch?0:-2,-2,stretch?1:0));return t;
    }
    TextView action(LinearLayout p,String s,boolean flex,int bg,Runnable run){
        TextView t=label(p,s,16,bg==GREEN?WHITE:GREEN,flex);
        t.setGravity(Gravity.CENTER);t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setMinHeight(dp(48));t.setMinWidth(dp(48));tint(t,bg,12);
        t.setOnClickListener(v->run.run());return t;
    }
    Plan plan;
    JSONArray tasks(){
        try{return new JSONArray(db.getString(plan.key,"[]"));}
        catch(Exception e){throw new IllegalStateException(e);}
    }
    int done(JSONArray a){
        int n=0;for(int i=0;i<a.length();i++)if(a.optJSONArray(i).optBoolean(1))n++;return n;
    }
    void save(JSONArray a){
        db.edit().putString(plan.key,a.toString()).apply();draw(true);
    }
    void shift(int n){
        date=mode==0?date.plusDays(n):mode==1?date.plusWeeks(n):date.plusMonths(n);draw(false);
    }
    void pickDate(){
        DatePickerDialog picker=new DatePickerDialog(this,(v,a,b,c)->{
            date=LocalDate.of(a,b+1,c);draw(false);
        },date.getYear(),date.getMonthValue()-1,date.getDayOfMonth());
        picker.getDatePicker().setFirstDayOfWeek(Calendar.MONDAY);
        picker.show();
    }
    final int HONEY=0xffffebc6, BLUE=0xffdceaf6, CLAY=0xffa54b2e;
    void motivation(LocalDate day,Runnable refresh){
        String key="mood/"+day;
        new AlertDialog.Builder(this).setTitle("How motivated did you feel?")
            .setSingleChoiceItems(new String[]{"Clear rating","1   Very low","2   Low","3   Steady","4   High","5   Very high"},
            db.getInt(key,0),(d,i)->{
                db.edit().putInt(key,i).apply();d.dismiss();refresh.run();
            }).show();
    }
    String mood(LocalDate day){
        int n=db.getInt("mood/"+day,0);
        return n==0?"Rate":n+" / 5";
    }
    void heading(LinearLayout parent,String title){
        TextView h=label(parent,title,19,INK,false);
        h.setTypeface(Typeface.SERIF,Typeface.BOLD);
        h.setPadding(dp(6),dp(18),0,dp(6));
    }
    void tile(LinearLayout parent,String title,String value,int color){
        LinearLayout card=box(false);tint(card,color,14);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
        lp.setMargins(dp(2),dp(6),dp(2),dp(4));parent.addView(card,lp);
        card.setPadding(dp(3),dp(3),dp(3),dp(3));
        label(card,title,13,INK,false);
        label(card,value,21,INK,false).setTypeface(Typeface.DEFAULT_BOLD);
    }
    class Trend extends View {
        final MonthData m;
        Trend(MonthData data){super(Main.this);m=data;setContentDescription("Completed tasks by day. Values in daily log below.");}
        protected void onDraw(android.graphics.Canvas c){
            android.graphics.Paint p=new android.graphics.Paint(1);
            p.setTextSize(dp(12));p.setTextAlign(android.graphics.Paint.Align.CENTER);
            float l=dp(35),r=getWidth()-dp(18),b=getHeight()-dp(27),h=b-dp(16);
            float dx=(r-l)/(m.days-1),dy=h/m.ceiling();
            for(int i=0;i<=4;i++){
                float y=b-h*i/4;
                p.setColor(0xffdfe5e1);p.setStrokeWidth(dp(1));c.drawLine(l,y,r,y,p);
                p.setColor(MUTED);c.drawText(""+(i*m.ceiling()/4),dp(16),y+dp(4),p);
            }
            for(int i:new int[]{0,6,13,20,m.days-1})c.drawText(""+(i+1),l+i*dx,b+dp(18),p);
            if(m.elapsed==0)return;
            p.setColor(CLAY);
            float avg=b-(float)m.average()*dy;
            for(float x=l;x<r;x+=dp(9))c.drawLine(x,avg,x+dp(5),avg,p);
            p.setStrokeWidth(dp(2));p.setColor(GREEN);
            for(int i=0;i<m.elapsed;i++){
                float x=l+i*dx,y=b-m.done[i]*dy;
                if(i>0)c.drawLine(x-dx,b-m.done[i-1]*dy,x,y,p);
                c.drawCircle(x,y,dp(i==m.elapsed-1?4:2),p);
            }
        }
    }
    void report(LocalDate month){
        Dialog window=new Dialog(this,android.R.style.Theme_Material_Light_NoActionBar);
        window.getWindow().setStatusBarColor(GREEN);
        populate(window,month,0);window.show();
    }
    void populate(Dialog window,LocalDate month,int offset){
        MonthData m=new MonthData(month,LocalDate.now());
        for(int i=0;i<m.days;i++){
            JSONArray list=readList(m.first.plusDays(i).toString());
            for(int j=0;j<list.length();j++){
                JSONArray task=list.optJSONArray(j);
                m.add(i,task.optString(0),task.optBoolean(1));
            }
        }
        LinearLayout page=box(false);page.setBackgroundColor(PAPER);
        page.setPadding(dp(12),dp(6),dp(12),0);
        LinearLayout header=box(true);page.addView(header);
        action(header,"‹",false,MINT,()->populate(window,month.minusMonths(1),0)).setContentDescription("Previous month");
        label(header,month.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy",Locale.ENGLISH)),19,INK,true).setGravity(Gravity.CENTER);
        action(header,"›",false,MINT,()->populate(window,month.plusMonths(1),0)).setContentDescription("Next month");
        ScrollView pane=new ScrollView(this);page.addView(pane,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout content=box(false);pane.addView(content);
        LinearLayout cards=box(true);content.addView(cards);
        tile(cards,"Daily avg",m.elapsed==0?"—":String.format(Locale.ENGLISH,"%.1f",m.average()),MINT);
        tile(cards,"Best day",m.elapsed==0?"—":""+m.peak,HONEY);
        tile(cards,"Done",m.total+"/"+m.count,BLUE);
        heading(content,"Daily productivity");
        label(content,"Completed daily tasks by date · dashed line shows the average",14,MUTED,false);
        Trend chart=new Trend(m);tint(chart,WHITE,14);content.addView(chart,-1,dp(186));
        label(content,"Average includes all "+m.elapsed+" elapsed days, even days with no tasks. Future dates are excluded.",13,MUTED,false);
        heading(content,"Task chart");
        if(m.tasks.isEmpty())label(content,"Add daily tasks to see them here.",15,MUTED,false);
        else{
            label(content,"Swipe across for dates. Each cell shows completed / planned. Grey means upcoming.",13,MUTED,false);
            LinearLayout matrix=box(true);content.addView(matrix);
            LinearLayout names=box(false);matrix.addView(names,new LinearLayout.LayoutParams(dp(112),-2));
            HorizontalScrollView slider=new HorizontalScrollView(this);matrix.addView(slider,new LinearLayout.LayoutParams(0,-2,1));
            LinearLayout grid=box(false);slider.addView(grid);
            cell(names,"Task · rate",112,MINT);
            LinearLayout dates=box(true);grid.addView(dates);
            for(int i=0;i<m.days;i++)cell(dates,""+(i+1),48,BLUE);
            for(MonthData.Task t:m.tasks.values()){
                String rate=t.count==0?"—":Math.round(100f*t.total/t.count)+"%";
                TextView name=cell(names,rate+"\n"+t.name,112,WHITE);
                name.setOnClickListener(v->new AlertDialog.Builder(this).setTitle(t.name).setMessage(t.total+" of "+t.count+" completed through this period · "+rate).setPositiveButton("OK",null).show());
                LinearLayout line=box(true);grid.addView(line);
                for(int i=0;i<m.days;i++){
                    int n=t.planned[i],k=t.done[i];
                    cell(line,n==0?"·":i>=m.elapsed?"–/"+n:k+"/"+n,48,
                        n==0?WHITE:i>=m.elapsed?0xffe7e9ea:k==n?MINT:HONEY);
                }
            }
        }
        heading(content,"Daily log");
        label(content,"Tap a date to open its list. Rate motivation from 1 to 5.",14,MUTED,false);
        for(int i=-1;i<m.days;i++){
            LinearLayout line=box(true);content.addView(line);
            tint(line,i<0?BLUE:i%2==0?WHITE:PAPER,9);
            if(i<0){
                for(String title:new String[]{"Date","Done","Rate","Mood"})label(line,title,14,INK,true);
                continue;
            }
            LocalDate day=m.first.plusDays(i);
            boolean future=i>=m.elapsed;
            action(line,day.format(java.time.format.DateTimeFormatter.ofPattern("d EEE",Locale.ENGLISH)),true,0,()->{
                window.dismiss();date=day;mode=0;draw(false);
            }).setTextSize(14);
            label(line,(future?"–":""+m.done[i])+"/"+m.planned[i],14,INK,true);
            label(line,future||m.planned[i]==0?"—":Math.round(100f*m.done[i]/m.planned[i])+"%",14,INK,true);
            if(future)label(line,"—",14,MUTED,true);
            else action(line,mood(day),true,0,()->motivation(day,()->{
                populate(window,month,pane.getScrollY());draw(true);
            })).setTextSize(14);
        }
        action(page,"Back to planner",false,GREEN,window::dismiss).getLayoutParams().width=-1;
        window.setContentView(page);pane.post(()->pane.scrollTo(0,offset));
    }
    TextView cell(LinearLayout parent,String s,int width,int color){
        TextView t=label(parent,s,13,INK,false);t.setGravity(Gravity.CENTER);
        t.setPadding(dp(2),0,dp(2),0);t.setMaxLines(2);t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(width-2),dp(54));
        lp.setMargins(dp(1),dp(1),dp(1),dp(1));t.setLayoutParams(lp);tint(t,color,7);return t;
    }
    boolean preview;
    String previous(){
        return new Plan(mode==0?date.minusDays(1):mode==1?date.minusWeeks(1):date.minusMonths(1),mode).key;
    }
    JSONArray readList(String key){
        try{return new JSONArray(db.getString(key,"[]"));}
        catch(Exception e){throw new IllegalStateException(e);}
    }
    void copyTasks(String key,boolean unfinished){
        JSONArray source=readList(key),dest=tasks();
        Set<String> seen=new HashSet<>();
        for(int i=0;i<dest.length();i++)seen.add(dest.optJSONArray(i).optString(0));
        int count=0;
        for(int i=0;i<source.length();i++){
            JSONArray item=source.optJSONArray(i);
            String name=item.optString(0);
            if((!unfinished||!item.optBoolean(1))&&seen.add(name)){
                dest.put(new JSONArray().put(name).put(false));count++;
            }
        }
        if(count>0)save(dest);
        Toast.makeText(this,count==0?"No new tasks to add":"Added "+count,Toast.LENGTH_SHORT).show();
    }
    void write(String title,String key,String hint){
        EditText input=new EditText(this);
        input.setHint(hint);input.setText(db.getString(key,""));input.setMinLines(3);input.setMaxLines(7);
        input.setGravity(Gravity.TOP);input.setSelection(input.length());
        LinearLayout holder=box(false);holder.setPadding(dp(20),dp(8),dp(20),0);holder.addView(input);
        new AlertDialog.Builder(this).setTitle(title).setView(holder).setNegativeButton("Cancel",null)
            .setPositiveButton("Save",(d,w)->{
                db.edit().putString(key,input.getText().toString().trim()).apply();draw(true);
            }).show();
    }
    void template(){
        String key="template/"+mode;
        new AlertDialog.Builder(this).setTitle("My routine").setItems(new String[]{
            "Add saved routine ("+readList(key).length()+")","Save this list as my routine"
        },(d,w)->{
            if(w==0)copyTasks(key,false);
            else if(tasks().length()==0)Toast.makeText(this,"Add tasks first",Toast.LENGTH_SHORT).show();
            else new AlertDialog.Builder(this).setMessage("Replace the saved routine for this tab? Tasks will start unchecked when added.")
                .setPositiveButton("Save",(x,y)->db.edit().putString(key,tasks().toString()).apply())
                .setNegativeButton("Cancel",null).show();
        }).show();
    }
    void insights(){
        StringBuilder report=new StringBuilder();
        int total=0,completed=0;
        for(int i=6;i>=0;i--){
            LocalDate day=date.minusDays(i);
            JSONArray list=readList(day.toString());
            int n=done(list);total+=list.length();completed+=n;
            report.append(new Plan(day,0).title).append("    ").append(list.length()==0?"—":n+" / "+list.length()).append("\n");
        }
        new AlertDialog.Builder(this).setTitle("Daily tasks · 7 days").setMessage(report+"\n"+completed+" of "+total+" completed")
            .setPositiveButton("Done",null).show();
    }
    void premium(){
        AlertDialog.Builder b=new AlertDialog.Builder(this).setTitle("Daybook Premium");
        if(!preview){
            b.setMessage("Planned price  ₹25 once · No subscription\n\nTry three colour themes, private notes, reusable routines, unfinished task carryover, seven-day progress and personal rewards.\n\nThis offline preview is free. Purchases are unavailable.")
                .setPositiveButton("Try free preview",(d,w)->toggle(true)).setNegativeButton("Close",null).show();
            return;
        }
        b.setTitle("Premium · Free preview").setItems(new String[]{
            "Colour theme","Note for "+plan.title,"My routine","Copy unfinished from last "+new String[]{"day","week","month"}[mode],
            "Seven days ending "+new Plan(date,0).title,"My surprise rewards","End preview"
        },(d,i)->{
            switch(i){
                case 0:new AlertDialog.Builder(this).setTitle("Paper colour").setSingleChoiceItems(
                    new String[]{"Mint","Lavender","Peach"},db.getInt("theme",0),(x,j)->{
                        db.edit().putInt("theme",j).apply();x.dismiss();draw(true);
                    }).show();break;
                case 1:write(plan.title,"note/"+plan.key,"What matters most?");break;
                case 2:template();break;
                case 3:copyTasks(previous(),true);break;
                case 4:insights();break;
                case 5:write("My rewards","treats","One reward per line. Clear for defaults.");break;
                case 6:toggle(false);break;
            }
        }).show();
    }
    void toggle(boolean on){
        db.edit().putBoolean("preview",on).apply();draw(true);
        if(on)premium();
    }

    void draw(boolean preserve){
        preview=db.getBoolean("preview",false);
        int palette=preview?db.getInt("theme",0):0;
        GREEN=new int[]{0xff176557,0xff604587,0xff91462b}[palette];
        MINT=new int[]{0xffcfebdf,0xffede3fa,0xffffe4d5}[palette];
        PAPER=new int[]{0xfff6f5ef,0xfffaf8ff,0xfffff8f1}[palette];
        getWindow().setStatusBarColor(PAPER);getWindow().setNavigationBarColor(PAPER);
        int y=preserve?scroll.getScrollY():0;
        LinearLayout root=box(false);root.setBackgroundColor(PAPER);root.setPadding(dp(14),dp(10),dp(14),dp(12));
        LinearLayout top=box(true);root.addView(top);
        label(top,"Daybook",27,INK,true).setTypeface(Typeface.SERIF,1);
        action(top,"Today",false,PAPER,()->{date=LocalDate.now();draw(false);});
        action(top,"Pick date",false,MINT,this::pickDate);
        LinearLayout tabs=box(true);root.addView(tabs);tint(tabs,MINT,12);
        for(int i=0;i<3;i++){
            int m=i;action(tabs,new String[]{"Day","Week","Month"}[i],true,m==mode?GREEN:0,()->{mode=m;draw(false);});
        }
        plan=new Plan(date,mode);
        LinearLayout nav=box(true); root.addView(nav);
        action(nav,"‹",false,PAPER,()->shift(-1)).setContentDescription("Previous period");
        action(nav,plan.title,true,PAPER,this::pickDate).setGravity(Gravity.CENTER);
        action(nav,"›",false,PAPER,()->shift(1)).setContentDescription("Next period");
        JSONArray a=tasks();
        int total=a.length(),finished=done(a);
        LinearLayout stats=box(true); root.addView(stats);tint(stats,MINT,12);
        stats.setPadding(dp(6),dp(3),dp(6),dp(3));
        label(stats,finished+" of "+total+" done",15,INK,true);
        label(stats,total==0?"":Math.round(100f*finished/total)+"%",15,GREEN,false).setTypeface(Typeface.DEFAULT_BOLD);
        ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        bar.setProgressTintList(android.content.res.ColorStateList.valueOf(GREEN));
        bar.setProgress(total==0?0:finished*100/total);root.addView(bar,-1,dp(12));
        scroll=new ScrollView(this);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        body=box(false);scroll.addView(body);
        LinearLayout tools=row(PAPER);
        action(tools,"Monthly report",true,BLUE,()->report(date));
        if(mode==0&&!date.isAfter(LocalDate.now())){
            tools.addView(new View(this),dp(6),1);
            action(tools,"Motivation · "+mood(date),true,HONEY,()->motivation(date,()->draw(true))).setTextSize(14);
        }
        String memo=db.getString("note/"+plan.key,"");
        if(preview&&!memo.isEmpty()){
            TextView note=label(row(MINT),memo,16,INK,true);
            note.setMaxLines(4);note.setEllipsize(android.text.TextUtils.TruncateAt.END);
            note.setOnClickListener(v->write(plan.title,"note/"+plan.key,"What matters most?"));
        }
        if(total==0){
            TextView empty=label(body,"No tasks for this "+new String[]{"day","week","month"}[mode],17,MUTED,false);
            empty.setGravity(Gravity.CENTER);empty.setMinHeight(dp(120));empty.getLayoutParams().width=-1;
        }
        for(int i=0;i<total;i++){
            int j=i;JSONArray item=a.optJSONArray(i);
            String name=item.optString(0);boolean checked=item.optBoolean(1);
            LinearLayout row=row(checked?MINT:WHITE);
            CheckBox check=new CheckBox(this);check.setChecked(checked);
            check.setButtonTintList(android.content.res.ColorStateList.valueOf(GREEN));
            check.setMinWidth(dp(48));check.setMinHeight(dp(52));check.setContentDescription(name);row.addView(check);
            TextView text=label(row,name,17,checked?MUTED:INK,true);
            if(checked)text.setPaintFlags(text.getPaintFlags()|16);
            text.setOnClickListener(v->check.performClick());
            action(row,"⋯",false,0,()->edit(j)).setContentDescription("Edit "+name);
            check.setOnClickListener(v->{
                try{item.put(1,!checked);}catch(Exception e){throw new IllegalStateException(e);}
                save(a);if(done(a)==a.length())reward();
            });
        }
        if(total>0&&total==finished)action(row(MINT),"Open your surprise",true,MINT,this::reward);
        LinearLayout footer=box(true);root.addView(footer);
        footer.setPadding(0,dp(8),0,0);
        action(footer,preview?"✦  Preview":"✦  Premium",true,PAPER,this::premium);
        action(footer,"＋  Add task",true,GREEN,()->edit(-1));
        setContentView(root);int target=y;ScrollView current=scroll;current.post(()->current.scrollTo(0,target));
    }
    LinearLayout row(int color){
        LinearLayout r=box(true);tint(r,color,12);r.setMinimumHeight(dp(52));r.setPadding(dp(5),0,dp(5),0);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(6);body.addView(r,p);return r;
    }
    void edit(int index){
        JSONArray a=tasks();EditText input=new EditText(this);input.setHint("Task name");input.setSingleLine();
        LinearLayout holder=box(false);holder.setPadding(dp(20),dp(10),dp(20),0);holder.addView(input);
        AlertDialog.Builder b=new AlertDialog.Builder(this).setTitle(plan.title).setView(holder).setNegativeButton("Cancel",null).setPositiveButton("Save",null);
        if(index>=0){
            input.setText(a.optJSONArray(index).optString(0));input.setSelection(input.length());
            b.setNeutralButton("Delete",(v,w)->new AlertDialog.Builder(this).setMessage("Delete this task?").setNegativeButton("Cancel",null).setPositiveButton("Delete",(x,z)->{a.remove(index);save(a);}).show());
        }
        AlertDialog dialog=b.create();dialog.getWindow().setSoftInputMode(5);input.requestFocus();dialog.show();
        dialog.getButton(-1).setOnClickListener(v->{
            String s=input.getText().toString().trim();if(s.isEmpty()){input.setError("Enter a task");return;}
            try{if(index<0)a.put(new JSONArray().put(s).put(false));else a.optJSONArray(index).put(0,s);}
            catch(Exception e){throw new IllegalStateException(e);}
            dialog.dismiss();save(a);
            if(index<0)scroll.post(()->scroll.fullScroll(View.FOCUS_DOWN));
        });
        input.setOnEditorActionListener((v,id,e)->{dialog.getButton(-1).performClick();return true;});
    }
    void reward(){
        String[] treats={"🌙  Moonlit walk\n\nTake a short walk or enjoy the view from a window.","🎧  Private concert\n\nPick three favorite songs and play them back to back.","🌿  Quiet corner\n\nTake ten minutes for yourself with a favorite book.","🎨  Tiny gallery\n\nDraw the best moment of your day in one minute.","🍿  Film night\n\nMake time for a favorite show.","📷  Time capsule\n\nTake a photo of something that made you happy today.","☀  Free time\n\nSpend fifteen minutes on anything you love."};
        String personal=db.getString("treats","").trim();
        if(preview&&!personal.isEmpty())treats=personal.split("\\s*\\n+\\s*");
        new AlertDialog.Builder(this).setTitle("All done!").setMessage(treats[Math.floorMod(plan.key.hashCode(),treats.length)]).setPositiveButton("Nice",null).show();
    }
}
