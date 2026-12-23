class Shortage{
 static class Creative{static boolean skipMissing;}
 static Object mc,supply=new Object(),climbGoal,jumpGoal;
 static boolean descending,checkStock=true,stopped;
 static int shortage,actual=4;
 static java.util.List<Integer> props=new java.util.ArrayList<>();
 static boolean chest(){return false;}
 static void update(Object x){shortage=actual;}
 static void halt(String why){stopped=true;}
 static void gate(){stopped=false;  if(!Creative.skipMissing&&props.isEmpty()&&!descending&&jumpGoal==null&&climbGoal==null&&(checkStock||shortage>0)){
   try{update(mc);}catch(Exception ex){halt("库存核对失败 · F7 重试");return;}
   checkStock=false;
   if(shortage>0){
    halt(supply==null?"缺料 · 背包补齐后 F7":chest()?"缺料 · 白框箱补齐后 F7":"缺料 · 白框放普通箱并补料后 F7");return;
   }
  }
}
 public static void main(String[] args){
 gate();assert stopped; Creative.skipMissing=true;gate();assert !stopped;
 Creative.skipMissing=false;actual=0;gate();assert !stopped;
 checkStock=true;actual=3;props.add(1);gate();assert !stopped;props.clear();gate();assert stopped;
 System.out.println("Pause, skip, restock, scaffold guard OK");
 }}
