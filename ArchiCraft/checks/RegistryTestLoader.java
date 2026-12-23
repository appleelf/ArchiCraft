import java.io.*;
import org.objectweb.asm.*;
// Test-only classloader for the SRG development classpath, without a Forge game launch.
public class RegistryTestLoader extends ClassLoader {
 RegistryTestLoader(){super(RegistryTestLoader.class.getClassLoader());}
 static int widen(int access){return (access & ~(Opcodes.ACC_PRIVATE|Opcodes.ACC_PROTECTED))|Opcodes.ACC_PUBLIC;}
 protected Class<?> loadClass(String name,boolean resolve)throws ClassNotFoundException{
  if(!name.startsWith("net.minecraft.")&&!name.startsWith("net.minecraftforge.")&&!name.startsWith("archicraft."))return super.loadClass(name,resolve);
  synchronized(getClassLoadingLock(name)){
   Class<?> loaded=findLoadedClass(name);if(loaded!=null)return loaded;
   try(var in=getResourceAsStream(name.replace('.','/')+".class")){
    if(in==null)throw new ClassNotFoundException(name);
    byte[] data=in.readAllBytes();
    if(name.startsWith("net.minecraft.")){
     var r=new ClassReader(data);var w=new ClassWriter(r,0);
     r.accept(new ClassVisitor(Opcodes.ASM9,w){
      // Only in this offline test JVM: supply a lightweight Level backed by the test block grid.
      // No changes to SlabBlock, BlockPlaceContext, collision or ray-tracing methods.
      public void visitEnd(){
       if(name.equals("net.minecraft.world.level.Level")&&Boolean.getBoolean("archicraft.slabTest")){
        var m=super.visitMethod(Opcodes.ACC_PUBLIC,"<init>","()V",null,null);
        m.visitCode();m.visitVarInsn(Opcodes.ALOAD,0);m.visitLdcInsn(Type.getObjectType(r.getClassName()));
        m.visitMethodInsn(Opcodes.INVOKESPECIAL,r.getSuperName(),"<init>","(Ljava/lang/Class;)V",false);
        m.visitInsn(Opcodes.RETURN);m.visitMaxs(2,1);m.visitEnd();
       }
       super.visitEnd();
      }
      public void visit(int version,int access,String n,String sig,String sup,String[] interfaces){super.visit(version,widen(access),n,sig,sup,interfaces);}
      public FieldVisitor visitField(int a,String n,String d,String s,Object v){return super.visitField(widen(a),n,d,s,v);}
      public MethodVisitor visitMethod(int a,String n,String d,String s,String[] e){return super.visitMethod(n.equals("<clinit>")||((a&Opcodes.ACC_PRIVATE)!=0&&!n.equals("<init>"))?a:widen(a),n,d,s,e);}
     },0);data=w.toByteArray();
    }
    Class<?> c=defineClass(name,data,0,data.length);if(resolve)resolveClass(c);return c;
   }catch(IOException e){throw new ClassNotFoundException(name,e);}
  }
 }
 public static void main(String[] args)throws Exception{
  var cl=new RegistryTestLoader();Thread.currentThread().setContextClassLoader(cl);
  if(Boolean.getBoolean("archicraft.slabTest")){
   ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);
   String level="net/minecraft/world/level/Level",get="net/minecraft/world/level/BlockGetter",name="archicraft/GridLevel";
   w.visit(Opcodes.V17,Opcodes.ACC_PUBLIC,name,null,level,null);
   w.visitField(Opcodes.ACC_PRIVATE,"grid","L"+get+";",null,null).visitEnd();
   var m=w.visitMethod(Opcodes.ACC_PUBLIC,"<init>","(L"+get+";)V",null,null);
   m.visitCode();m.visitVarInsn(Opcodes.ALOAD,0);m.visitMethodInsn(Opcodes.INVOKESPECIAL,level,"<init>","()V",false);
   m.visitVarInsn(Opcodes.ALOAD,0);m.visitVarInsn(Opcodes.ALOAD,1);m.visitFieldInsn(Opcodes.PUTFIELD,name,"grid","L"+get+";");
   m.visitInsn(Opcodes.RETURN);m.visitMaxs(0,0);m.visitEnd();
   for(String method:new String[]{"m_8055_","m_6425_"}){
    String sig="(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/"+(method.equals("m_8055_")?"block/state/BlockState":"material/FluidState")+";";
    m=w.visitMethod(Opcodes.ACC_PUBLIC,method,sig,null,null);
    m.visitCode();m.visitVarInsn(Opcodes.ALOAD,0);m.visitFieldInsn(Opcodes.GETFIELD,name,"grid","L"+get+";");
    m.visitVarInsn(Opcodes.ALOAD,1);m.visitMethodInsn(Opcodes.INVOKEINTERFACE,get,method,sig,true);
    m.visitInsn(Opcodes.ARETURN);m.visitMaxs(0,0);m.visitEnd();
   }
   w.visitEnd();byte[] bytes=w.toByteArray();
   cl.defineClass("archicraft.GridLevel",bytes,0,bytes.length);
  }
  var test=cl.loadClass(Boolean.getBoolean("archicraft.slabTest")?"archicraft.SlabTrial":"archicraft.RealRegistry").getMethod("main",String[].class);
  test.setAccessible(true);test.invoke(null,(Object)args);
 }
}

