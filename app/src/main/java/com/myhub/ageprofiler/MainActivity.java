package com.myhub.ageprofiler;
import android.app.Activity;import android.content.*;import android.graphics.Color;import android.os.Bundle;
import android.view.View;import android.widget.*;import java.util.*;import java.util.regex.*;
public class MainActivity extends Activity{
 EditText input;TextView out;LinearLayout candBox;SharedPreferences prefs;
 static Set<String> S(String s){return new HashSet<>(Arrays.asList(s.split(" ")));}
 static Set<String> SLANG=S("fr ngl lowkey highkey cap bussin rizz gyat skibidi sigma ohio bruh bro lol lmao omg idk tbh imo rn btw pls thx u ur gonna wanna gotta kinda sorta yeah yep nah dude sick dope lit fam bet deadass periodt slay vibe vibes cringe sus");
 static Set<String> SWEAR=S("fuck shit damn hell bitch ass crap");
 static Set<String> SOCIAL=S("friend friends school party game gaming guys everyone hang hanging text snap insta tiktok");
 static Set<String> POS=S("grateful thankful appreciate wonderful lovely pleasant enjoy enjoyed happy glad fortunate");
 static Set<String> ART=S("the a an of in on with for to from by at as into about through after over between");
 double rate(List<String> w,Set<String> s){int c=0;for(String x:w)if(s.contains(x))c++;return (double)c/Math.max(w.size(),1);}
 Map<String,String> learned(){Map<String,String> m=new HashMap<>();String raw=prefs.getString("learned","");for(String e:raw.split(";")){String[] p=e.split("=");if(p.length==2)m.put(p[0],p[1]);}return m;}
 void saveLearned(Map<String,String> m){StringBuilder b=new StringBuilder();for(Map.Entry<String,String> e:m.entrySet())b.append(e.getKey()).append("=").append(e.getValue()).append(";");prefs.edit().putString("learned",b.toString()).apply();}
 public void onCreate(Bundle b){super.onCreate(b);prefs=getSharedPreferences("profiler",MODE_PRIVATE);
  ScrollView sv=new ScrollView(this);LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(40,40,40,40);root.setBackgroundColor(Color.rgb(11,15,20));sv.addView(root);
  TextView title=new TextView(this);title.setText("Forensic Age Profiler");title.setTextSize(26);title.setTextColor(Color.WHITE);root.addView(title);
  TextView sub=new TextView(this);sub.setText("Age from writing style - learns new phrases");sub.setTextColor(Color.GRAY);root.addView(sub);
  input=new EditText(this);input.setHint("Paste text here... 100+ words works best");input.setMinLines(8);input.setTextColor(Color.WHITE);input.setHintTextColor(Color.GRAY);root.addView(input);
  LinearLayout row=new LinearLayout(this);
  Button analyze=new Button(this);analyze.setText("Analyze");analyze.setOnClickListener(v->analyze());row.addView(analyze);
  Button sample=new Button(this);sample.setText("Teen sample");sample.setOnClickListener(v->{input.setText("omg bro i literally cant rn lol school was so cringe today fr. my friends were texting me in class and i was trying not to laugh but ngl it was actually kinda funny. idk why everyone is acting so sus lately. we gonna hang after school or nah? i wanna play games and just chill bc im so tired of homework tbh");analyze();});row.addView(sample);
  Button clear=new Button(this);clear.setText("Clear");clear.setOnClickListener(v->{input.setText("");out.setText("");candBox.removeAllViews();});row.addView(clear);
  root.addView(row);
  out=new TextView(this);out.setTextColor(Color.WHITE);out.setTextSize(16);root.addView(out);
  candBox=new LinearLayout(this);candBox.setOrientation(LinearLayout.VERTICAL);root.addView(candBox);
  setContentView(sv);}
 void analyze(){String raw=input.getText().toString().trim();candBox.removeAllViews();
  List<String> w=new ArrayList<>();Matcher m=Pattern.compile("[a-z']+").matcher(raw.toLowerCase());while(m.find())w.add(m.group());
  int n=w.size();if(n<5){out.setText("Need more text");return;}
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
  StringBuilder sb=new StringBuilder();
  sb.append("\nBracket: ").append(br[best][0]).append("-").append(br[best][1]==65?"50+":br[best][1]);
  sb.append("  ~").append(Math.round(score)).append(" yrs  ").append(Math.round(pr[best])).append("%  ").append(n).append(" words\n\n");
  for(int i=0;i<5;i++){String lab=br[i][1]==65?"50+":br[i][0]+"-"+br[i][1];sb.append(String.format("%6s %5.1f%% ",lab,pr[i]));for(int j=0;j<pr[i]/2.5;j++)sb.append("#");sb.append("\n");}
  sb.append(String.format("\nslang %.3f younger | I/me/my %.3f younger\n",rate(w,SLANG),rate(w,S("i me my"))));
  sb.append(String.format("avg word %.2f older | avg sent %.1f older | diversity %.3f older\n",avgw,avgs,ttr));
  if(!hits.isEmpty())sb.append("learned matched: ").append(hits).append("\n");
  out.setText(sb.toString());
  Map<String,Integer> counts=new HashMap<>();
  for(int len=2;len<=3;len++)for(int i=0;i+len<=n;i++){String p=String.join(" ",w.subList(i,i+len));counts.put(p,counts.getOrDefault(p,0)+1);}
  List<Map.Entry<String,Integer>> cand=new ArrayList<>();
  for(Map.Entry<String,Integer> e:counts.entrySet())if(e.getValue()>=2&&!learned.containsKey(e.getKey()))cand.add(e);
  cand.sort((a,b2)->b2.getValue()-a.getValue());
  if(!cand.isEmpty()){TextView h=new TextView(this);h.setText("\nNew phrases - teach it");h.setTextColor(Color.YELLOW);h.setTextSize(18);candBox.addView(h);}
  for(int i=0;i<Math.min(8,cand.size());i++){String phrase=cand.get(i).getKey();int c=cand.get(i).getValue();
   TextView t=new TextView(this);t.setText("\""+phrase+"\" x"+c);t.setTextColor(Color.WHITE);candBox.addView(t);
   LinearLayout r=new LinearLayout(this);
   Button teen=new Button(this);teen.setText("Teen slang");teen.setOnClickListener(v->{Map<String,String> mm=learned();mm.put(phrase,"teen");saveLearned(mm);analyze();});r.addView(teen);
   Button older=new Button(this);older.setText("Older phrasing");older.setOnClickListener(v->{Map<String,String> mm=learned();mm.put(phrase,"older");saveLearned(mm);analyze();});r.addView(older);
   candBox.addView(r);}}
}