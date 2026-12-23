const fs=require('fs'),s=fs.readFileSync('Survival.java','utf8'),i=s.indexOf('  if(!Creative.skipMissing&&props'),j=s.indexOf('  if(!path.isEmpty()',i)
if(i<0||j<i)throw Error()
fs.writeFileSync('checks/Shortage.java',`class Shortage{
 static class Creative{static boolean skipMissing;}
 static Object mc,supply=new Object(),climbGoal,jumpGoal;
 static boolean descending,checkStock=true,stopped;
 static int shortage,actual=4;
 static java.util.List<Integer> props=new java.util.ArrayList<>();
 static boolean chest(){return false;}
 static void update(Object x){shortage=actual;}
 static void halt(String why){stopped=true;}
 static void gate(){stopped=false;${s.slice(i,j)}}
 public static void main(String[] args){
 gate();assert stopped; Creative.skipMissing=true;gate();assert !stopped;
 Creative.skipMissing=false;actual=0;gate();assert !stopped;
 checkStock=true;actual=3;props.add(1);gate();assert !stopped;props.clear();gate();assert stopped;
 System.out.println("Pause, skip, restock, scaffold guard OK");
 }}
`)
