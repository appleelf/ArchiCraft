package archicraft;
public class VisionTest {
 public static void main(String[] args) {
  if(args.length>0){assert ShaderVision.value()==60;return;}
  assert ShaderVision.apply(.15f)==.15f;
  assert ShaderVision.change(0)&&ShaderVision.apply(0)==1;
  assert ShaderVision.change(10)&&ShaderVision.value()==100;
  assert ShaderVision.change(0)&&ShaderVision.value()==0;
  assert ShaderVision.change(-10)&&ShaderVision.value()==0;
  assert ShaderVision.change(60)&&ShaderVision.apply(0)==.6f&&ShaderVision.apply(.9f)==.9f;
 }
}
