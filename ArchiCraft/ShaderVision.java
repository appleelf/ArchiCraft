package archicraft;
import java.nio.file.*;
import java.io.IOException;

public final class ShaderVision {
 private static final Path file=Path.of("config","archicraft-nightvision.txt");
 private static int percent=load();
 private static int load(){
  try {return Math.max(0,Math.min(100,Integer.parseInt(Files.readString(file).trim())));}
  catch(IOException|NumberFormatException|SecurityException e){return 0;}
 }
 public static float apply(float original){
  return percent==0?original:Math.max(original,percent/100f);
 }
 static int value(){return percent;}
 static boolean change(int step){
  percent=step==0?(percent==0?100:0):Math.max(0,Math.min(100,percent+step));
  try{Files.createDirectories(file.getParent());Files.writeString(file,Integer.toString(percent));return true;}
  catch(IOException|SecurityException e){return false;}
 }
}
