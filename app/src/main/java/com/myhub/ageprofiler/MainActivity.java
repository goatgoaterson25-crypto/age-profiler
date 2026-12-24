package com.myhub.ageprofiler;
import android.app.Activity;import android.content.*;import android.graphics.*;import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;import android.view.*;import android.widget.*;import java.util.*;import java.util.regex.*;
public class MainActivity extends Activity{
 EditText input;LinearLayout resultBox,candBox;SharedPreferences prefs;
 int BG=Color.rgb(11,15,20),CARD=Color.rgb(17,22,29),LINE=Color.rgb(38,49,61),GREEN=Color.rgb(46,160,67),TXT=Color.rgb(230,237,243),MUT=Color.rgb(139,148,158),YEL=Color.rgb(210,153,34);
 int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
 GradientDrawable round(int fill,int stroke,int r){GradientDrawable d=new GradientDrawable();d.setColor(fill);d.setCornerRadius(dp(r));if(stroke!=0)d.setStroke(dp(1),stroke);return d;}
 TextView tv(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setTypeface(Typeface.MONOSPACE,bold?Typeface.BOLD:Typeface.NORMAL);return t;}
 LinearLayout card(){LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);c.setBackground(round(CARD,LINE,16));c.setPadding(dp(16),dp(16),dp(16),dp(16));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(8),0,dp(8));c.setLayoutParams(p);return c;}
 Button btn(String s,int bg,int fg){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(fg);b.setTypeface(Typeface.MONOSPACE,Typeface.BOLD);b.setBackground(round(bg,bg==GREEN?0:LINE,12));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(dp(4),dp(4),dp(4),dp(4));b.setLayoutParams(p);return b;}
 static Set<String> S(String s){return new HashSet<>(Arrays.asList(s.split(" ")));}
 static Set<String> SLANG=S("fr ngl lowkey highkey cap bussin rizz gyat skibidi sigma ohio bruh bro lol lmao omg idk tbh imo rn btw pls thx u ur gonna wanna gotta kinda sorta yeah yep nah dude sick dope lit fam bet deadass periodt slay vibe vibes cringe sus");
 static Set<String> SWEAR=S("fuck shit damn hell bitch ass crap");
 static Set<String> SOCIAL=S("friend friends school party game gaming guys everyone hang hanging text snap insta tiktok");
 static Set<String> POS=S("grateful thankful appreciate wonderful lovely pleasant enjoy enjoyed happy glad fortunate");
 static Set<String> ART=S("the a an of in on with for to from by at as into about through after over between");
 double rate(List<String> w,Set<String> s){int c=0;for(String x:w)if(s.contains(x))c++;return (double)c/Math.max(w.size(),1);}
 Map<String,String> learned(){Map<String,String> m=new HashMap<>();for(String e:prefs.getString("learned","").split(";")){String[] p=e.split("=");if(p.length==2)m.put(p[0],p[1]);}return m;}
 void saveLearned(Map<String,String> m){StringBuilder b=new StringBuilder();for(Map.Entry<String,String> e:m.entrySet())b.append(e.getKey()).append("=").append(e.getValue()).append(";");prefs.edit().putString("learned",b.toString()).apply();}
 public void onCreate(Bundle b){super.onCreate(b);prefs=getSharedPreferences("profiler",MODE_PRIVATE);
  ScrollView sv=new ScrollView(this);sv.setBackgroundColor(BG);
  LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(18),dp(22),dp(18),dp(22));sv.addView(root);
  root.addView(tv("FORENSIC",13,GREEN,true));
  root.addView(tv("Age Profiler",32,TXT,true));
  root.addView(tv("age from writing style - learns new phrases",13,MUT,false));
  LinearLayout inCard=card();root.addView(inCard);
  input=new EditText(this);input.setHint("Paste text here...\n100+ words works best");input.setMinLines(8);input.setGravity(Gravity.TOP);
  input.setTextColor(TXT);input.setHintTextColor(MUT);input.setTypeface(Typeface.MONOSPACE);input.setBackground(round(BG,LINE,12));input.setPadding(dp(14),dp(14),dp(14),dp(14));inCard.addView(input);
  LinearLayout row=new LinearLayout(this);inCard.addView(row);
  Button analyze=btn("Analyze",GREEN,Color.BLACK);analyze.setOnClickListener(v->analyze());row.addView(analyze);
  Button sample=btn("Teen sample",Color.rgb(33,38,45),TXT);sample.setOnClickListener(v->{input.setText("omg bro i literally cant rn lol school was so cringe today fr. my friends were texting me in class and i was trying not to laugh but ngl it was actually kinda funny. idk why everyone is acting so sus lately. we gonna hang after school or nah? i wanna play games and just chill bc im so tired of homework tbh");analyze();});row.addView(sample);
  Button clear=btn("Clear",Color.rgb(33,38,45),TXT);clear.setOnClickListener(v->{input.setText("");resultBox.removeAllViews();candBox.removeAllViews();});row.addView(clear);
  resultBox=new LinearLayout(this);resultBox.setOrientation(LinearLayout.VERTICAL);root.addView(resultBox);
  candBox=new LinearLayout(this);candBox.setOrientation(LinearLayout.VERTICAL);root.addView(candBox);
  LinearLayout how=card();root.addView(how);
  how.addView(tv("HOW IT WORKS",12,GREEN,true));
  how.addView(tv("Pennebaker / LIWC function words + Argamon stylometry: pronouns, articles, word length, lexical diversity, sentence complexity, slang, tense and emotion words. New repeated phrases get surfaced so you can teach it current phrasing.",13,MUT,false));
  setContentView(sv);}
 void analyze(){String raw=input.getText().toString().trim();resultBox.removeAllViews();candBox.removeAllViews();
  List<String> w=new ArrayList<>();Matcher m=Pattern.compile("[a-z']+").matcher(raw.toLowerCase());while(m.find())w.add(m.group());
  int n=w.size();if(n<5){LinearLayout c=card();c.addView(tv("Need more text",16,YEL,true));resultBox.addView(c);return;}
  int sents=Math.max(1,raw.split("[.!?]+").length);double avgw=0;for(String x:w)avgw+=x.length();avgw/=n;
  double avgs=(double)n/sents;double ttr=(double)new HashSet<>(w).size()/n;
  double score=32-rate(w,SLANG)*260-rate(w,SWEAR)*180-rate(w,S("i me my"))*90-rate(w,SOCIAL)*120;
  score+=(avgw-4.2)*7+(avgs-14)*0.45+(ttr-0.55)*18+rate(w,ART)*55+rate(w,POS)*120;
  Map<String,String> learned=learned();List<String> hits=new ArrayList<>();
  for(Map.Entry<String,String> e:learned.entrySet())if(raw.toLowerCase().contains(e.getKey())){hits.add(e.getKey());score+=e.getValue().equals("older")?4:-4;}
  score=Math.max(13,Math.min(62,score));
  int[][] br={{13,17},{18,24},{25,34},{35,49},{50,65}};double[] pr=new double[5];double sum=0;
  for(int i=0;i<5;i++){double mid=(br[i][0]+br[i][1])/2.0;pr[i]=Math.exp(-Math.pow(score-mid,2)/162);sum+=pr[i];}
  int best=0;for(int i=0;i<5;i++){pr[i]=pr[i]/sum*100;if(pr[i]>pr[best])best=i;}
  LinearLayout c=card();resultBox.addView(c);
  c.addView(tv("ESTIMATED AGE BRACKET",11,MUT,true));
  c.addView(tv(br[best][0]+"-"+(br[best][1]==65?"50+":br[best][1]),44,GREEN,true));
  c.addView(tv("~"+Math.round(score)+" yrs   "+Math.round(pr[best])+"% confidence   "+n+" words",14,TXT,false));
  for(int i=0;i<5;i++){String lab=br[i][1]==65?"50+":br[i][0]+"-"+br[i][1];
   LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER_VERTICAL);LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2);rp.setMargins(0,dp(10),0,0);r.setLayoutParams(rp);
   TextView l=tv(lab,13,i==best?GREEN:TXT,i==best);l.setLayoutParams(new LinearLayout.LayoutParams(dp(56),-2));r.addView(l);
   TextView pct=tv(String.format("%.1f%%",pr[i]),13,TXT,false);pct.setLayoutParams(new LinearLayout.LayoutParams(dp(64),-2));r.addView(pct);c.addView(r);
   LinearLayout bar=new LinearLayout(this);bar.setBackground(round(Color.rgb(33,38,45),0,99));bar.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(14)));
   View fill=new View(this);fill.setBackground(round(i==best?GREEN:Color.rgb(88,166,255),0,99));fill.setLayoutParams(new LinearLayout.LayoutParams(0,-1,(float)Math.max(pr[i],0.5)));bar.addView(fill);
   View spacer=new View(this);spacer.setLayoutParams(new LinearLayout.LayoutParams(0,-1,(float)Math.max(100-pr[i],0.5)));bar.addView(spacer);c.addView(bar);}
  LinearLayout bd=card();resultBox.addView(bd);bd.addView(tv("FORENSIC BREAKDOWN",12,GREEN,true));
  bd.addView(tv(String.format("slang/abbrev      %.3f  younger\nswear             %.3f  younger\nI/me/my           %.3f  younger\nsocial            %.3f  younger\navg word length   %.2f   older\navg sentence      %.1f   older\nlexical diversity %.3f  older\narticles/prep     %.3f  older",rate(w,SLANG),rate(w,SWEAR),rate(w,S("i me my")),rate(w,SOCIAL),avgw,avgs,ttr,rate(w,ART)),13,TXT,false));
  if(!hits.isEmpty())bd.addView(tv("learned matched: "+hits,13,YEL,false));
  Map<String,Integer> counts=new HashMap<>();
  for(int len=2;len<=3;len++)for(int i=0;i+len<=n;i++){String p=String.join(" ",w.subList(i,i+len));counts.put(p,counts.getOrDefault(p,0)+1);}
  List<Map.Entry<String,Integer>> cand=new ArrayList<>();
  for(Map.Entry<String,Integer> e:counts.entrySet())if(e.getValue()>=2&&!learned.containsKey(e.getKey()))cand.add(e);
  cand.sort((a,b2)->b2.getValue()-a.getValue());
  if(!cand.isEmpty()){LinearLayout cc=card();candBox.addView(cc);cc.addView(tv("NEW PHRASES - TEACH IT",12,YEL,true));
   for(int i=0;i<Math.min(8,cand.size());i++){String phrase=cand.get(i).getKey();int cnt=cand.get(i).getValue();
    cc.addView(tv("\""+phrase+"\"  x"+cnt,15,TXT,false));
    LinearLayout r=new LinearLayout(this);
    Button teen=btn("Teen slang",GREEN,Color.BLACK);teen.setOnClickListener(v->{Map<String,String> mm=learned();mm.put(phrase,"teen");saveLearned(mm);analyze();});r.addView(teen);
    Button older=btn("Older phrasing",Color.rgb(33,38,45),TXT);older.setOnClickListener(v->{Map<String,String> mm=learned();mm.put(phrase,"older");saveLearned(mm);analyze();});r.addView(older);
    cc.addView(r);}}}
}