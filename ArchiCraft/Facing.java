package archicraft;
// Origin is the player's grid cell, adjusted for aim and local keypad offsets.
record Facing(int x,int y,int z,int dx,int dz) {
 static int side(double yaw,int dx,int dz,int distance){
  double rad=Math.toRadians(yaw),a=-Math.sin(rad),b=Math.cos(rad);
  return (int)Math.round(distance*(a*dz-b*dx)/Math.max(.70710678,a*dx+b*dz));
 }
 Facing offset(int right,int forward){
  return new Facing(x+right*dz+forward*dx,y,z-right*dx+forward*dz,dx,dz);
 }
 int turnTo(Facing next){
  int dot=dx*next.dx+dz*next.dz;
  return dot==1?0:dot==-1?2:dx*next.dz-dz*next.dx>0?1:3;
 }
 int localX(int px,int pz){return (px-x)*dz-(pz-z)*dx;}
 int localZ(int px,int pz){return (px-x)*dx+(pz-z)*dz;}
}
