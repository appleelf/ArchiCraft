const fs=require('fs'),a=fs.readFileSync('ArchiCraft.java','utf8')
let code=a.slice(a.indexOf(' static BlockPos relocate'),a.indexOf(' static void follow('))
fs.writeFileSync('checks/FollowTest.java',`package archicraft;
class FollowTest{
 record BlockPos(int m_123341_,int m_123342_,int m_123343_){
 BlockPos m_7918_(int x,int y,int z){return new BlockPos(m_123341_+x,m_123342_+y,m_123343_+z);}
 }
${code}
 public static void main(String[] a){
 var start=new Facing(2,-60,-22,-1,0);
 var next=new Facing(2,-60,-23,-1,0);
 assert relocate(new BlockPos(-1,-60,-22),start,next).equals(new BlockPos(-1,-60,-23));
 var front=new Facing(0,0,0,0,1);
 int[][] dirs={{0,1},{-1,0},{0,-1},{1,0}};
 for(int i=0;i<4;i++){
  int dx=dirs[i][0],dz=dirs[i][1];var q=new Facing(-125,24,178,dx,dz);
  assert front.turnTo(q)==i;
  assert Facing.side(i*90,dx,dz,3)==0;
  assert Facing.side(i*90+30,dx,dz,3)==-2;
  var nudged=q.offset(-1,1);
  for(int x=-50;x<=50;x++)for(int z=0;z<=84;z++){
   var p=new BlockPos(x,7,z);
   var b=relocate(p,front,nudged);
   assert b.m_123342_()==31;
   assert b.m_123341_()==-125+dz*(x-1)+dx*(z+1);
   assert b.m_123343_()==178-dx*(x-1)+dz*(z+1);
   assert relocate(b,nudged,front).equals(p);
  }
 }
 System.out.println("Preview regression: west step, elevation, yaw, nudges and 34340 round trips OK");
 }}
`)
