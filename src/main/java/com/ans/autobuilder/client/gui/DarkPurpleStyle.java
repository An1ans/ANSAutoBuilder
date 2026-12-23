package com.ans.autobuilder.client.gui;

import com.ans.aistudio.editor.Viewport3DRenderer;
import com.ans.aistudio.gui.UiTheme;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.File;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class DarkPurpleStyle {
   public static int PANEL_BG;
   public static int CARD_BG;
   public static int CARD_HOVER;
   public static int BORDER_PURPLE;
   public static int BORDER_MUTED;
   public static int ACCENT_GLOW;
   public static final String[] names = new String[]{
      "Сутінки", "Лагуна", "Льодовик", "Хвоя", "Бурштин", "Космос", "Титан", "Неон", "Гранат", "Аметист", "Як на сервері", "Власна"
   };
   private static final int[][] palettes = new int[][]{
      {0x22242e,0x30333e,0x494c60,0xa499bd},
      {0x051d22,0x0b343b,0x116269,0x39ead4},
      {0x0b152b,0x162c49,0x265588,0x86d7ff},
      {0x081d18,0x14352b,0x23614b,0x71efa1},
      {0x211306,0x38220e,0x714115,0xffbc55},
      {0x090c26,0x171b48,0x383d88,0x969aff},
      {0x101215,0x22272d,0x454f5a,0xd4e4ed},
      {0x180925,0x341041,0x741678,0xff73de},
      {0x210a17,0x42132b,0x79203c,0xff7492},{0x181524,0x292733,0x503581,0xb49aff},
      {0x22242e,0x30333e,0x494c60,0xa499bd}
   };
   public static int theme;
   public static int opacity = 105;
   public static int scalePercent = 84;
   public static int customAccent = 0xa499bd;
   public static int customPanel = 0x22242e;
   public static boolean telemetry = false;
   public static String profile = "Збалансований";
   private static File file;
   private static long frameStart;
   private static int frames;
   private static int fps;
   public static final int GOLD_ACCENT = -1726149;
   public static final int TEXT_PRIMARY = -1906448;
   public static final int TEXT_MUTED = -7035976;

   public static String frameMetrics() {
      if (!telemetry) {
         return "";
      } else {
         long var0 = System.nanoTime();
         if (frameStart == 0L) {
            frameStart = var0;
         }

         frames++;
         if (var0 - frameStart >= 1000000000L) {
            fps = (int)(frames * 1.0E9 / (var0 - frameStart));
            frames = 0;
            frameStart = var0;
         }

         Runtime var2 = Runtime.getRuntime();
         return fps + " FPS · " + (var2.totalMemory() - var2.freeMemory() >> 20) + " MiB";
      }
   }

   public static void load(File var0) {
      file = new File(var0, "ans-builder-theme.txt");

      try {
         List var1 = Files.readAllLines(file.toPath());
         if (var1.size() >= 7) {
            opacity = Math.max(45, Math.min(230, Integer.parseInt((String)var1.get(1))));
            scalePercent = Math.max(65, Math.min(100, Integer.parseInt((String)var1.get(2))));
            customAccent = Integer.parseInt((String)var1.get(3)) & 16777215;
            customPanel = Integer.parseInt((String)var1.get(4)) & 16777215;
            telemetry = Boolean.parseBoolean((String)var1.get(5));
            profile = (String)var1.get(6);
            if (var1.size() > 7) {
               Viewport3DRenderer.fast = Boolean.parseBoolean((String)var1.get(7));
            }
         }

         for(int i=0;i<levels.length && i+8<var1.size();i++) levels[i]=Math.max(50,Math.min(140,Integer.parseInt((String)var1.get(i+8))));
         int old=Integer.parseInt((String)var1.get(0)); apply(var1.size()>16?old:(old==9?11:old==0?10:old));
      } catch (Exception var2) {
         apply(10);
      }
   }

   public static void cycle() {
      select(theme + 1);
   }

   public static void select(int var0) {
      apply(var0);
      save();
   }

   public static void save() {
      if (file != null) {
         try {
            File var0 = new File(file.getParentFile(), file.getName() + ".tmp");
            Files.write(
               var0.toPath(),
               Arrays.asList(
                  "" + theme, "" + opacity, "" + scalePercent, "" + customAccent, "" + customPanel, "" + telemetry, profile, "" + Viewport3DRenderer.fast, ""+levels[0], ""+levels[1], ""+levels[2], ""+levels[3], ""+levels[4], ""+levels[5], ""+levels[6], ""+levels[7],"ui18"
               )
            );

            try {
               Files.move(var0.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException var2) {
               Files.move(var0.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
         } catch (Exception var3) {
            FMLLog.warning("ANS theme save failed", new Object[0]);
         }
      }
   }

   private static int blend(int var0, int var1, float var2) {
      int var3 = 0;

      for (byte var4 = 0; var4 <= 16; var4 += 8) {
         var3 |= (int)((var0 >> var4 & 0xFF) * (1.0F - var2) + (var1 >> var4 & 0xFF) * var2) << var4;
      }

      return var3;
   }

   public static final int[] levels={100,100,100,100,100,100,100,100};
   public static int tone(int rgb,int level){
      int result=rgb&0xff000000;
      for(int i=0;i<=16;i+=8) result |= Math.min(255,((rgb>>i)&255)*levels[level]/100)<<i;
      return result;
   }
   public static void refresh(){ apply(theme); }
   private static int resolved;
   public static boolean amethyst(){
      if(theme==10 && resolved!=com.ans.autobuilder.network.PacketSyncBoundKey.serverTheme)apply(10);
      return resolved==9;
   }
   private static void apply(int var0) {
      theme = Math.floorMod(var0, names.length);
      resolved=theme==10?com.ans.autobuilder.network.PacketSyncBoundKey.serverTheme:theme; int[] var1 = palettes[resolved==11?0:resolved].clone();
      if (theme == names.length - 1) {
         var1[0] = customPanel;
         var1[1] = blend(customPanel, customAccent, 0.18F);
         var1[2] = blend(customPanel, customAccent, 0.45F);
         var1[3] = customAccent;
      }

      if(resolved<9){
         int[] neutral={0x242932,0x313842,0x495360,0xa5adb5};
         for(int i=0;i<4;i++)var1[i]=blend(var1[i],neutral[i],i==3?0.52f:0.64f);
      }
      for(int i=0;i<4;i++)var1[i]=tone(var1[i],i);
      PANEL_BG = -318767104 | var1[0];
      CARD_BG = -671088640 | var1[1];
      CARD_HOVER = -318767104 | var1[2];
      BORDER_PURPLE = -1442840576 | var1[3];
      BORDER_MUTED = -2063597568 | var1[2];
      ACCENT_GLOW = 0xFF000000 | var1[3];
      UiTheme.palette(var1[0], var1[1], var1[2], var1[3]);
   }

   static int translucent(int var0, int var1) {
      return var0 & 16777215 | var1 << 24;
   }

   public static void drawOrnatePanel(int var0, int var1, int var2, int var3) {
      drawOrnatePanel(var0, var1, var2, var3, PANEL_BG, BORDER_PURPLE);
   }

   public static void drawTranslucentOrnatePanel(int var0, int var1, int var2, int var3) {
      drawOrnatePanel(var0, var1, var2, var3, translucent(PANEL_BG, opacity), BORDER_PURPLE);
   }

   public static void drawOrnatePanel(int var0, int var1, int var2, int var3, int var4, int var5) {
      Gui.func_73734_a(var0, var1, var0 + var2, var1 + var3, var4);
      if(amethyst()) frame(var0,var1,var2,var3); else Gui.func_73734_a(var0, var1, var0 + var2, var1 + 1, var5);
   }

   static void box(int x,int y,int w,int h,int c){Gui.func_73734_a(x,y,x+w,y+h,c);}
   public static void frame(int x,int y,int w,int h){
      if(w<24||h<20)return;
      for(int i=0;i<3;i++){
         int a=i==0?0xff090811:i==1?0xff433567:ACCENT_GLOW;
         int b=i==2?0xff7134cf:a;
         box(x+i,y+i,w-2*i,1,a); box(x+i,y+h-i-1,w-2*i,1,b);
         box(x+i,y+i,1,h-2*i,a); box(x+w-i-1,y+i,1,h-2*i,b);
      }
      if(w>=90&&h>=55)for(int u:new int[]{x+1,x+w-2})for(int v:new int[]{y+1,y+h-2}){
         box(u-5,v-5,11,11,0xff090811);box(u-4,v-4,9,9,0xff392c59);
         box(u-3,v-3,7,7,0xff211934);box(u-2,v-2,5,5,ACCENT_GLOW);
         box(u-1,v-1,3,3,0xff8651ef);box(u,v,1,1,0xfff9ebff);
         int sign=u==x+1?1:-1;
         for(int j=8;j<13;j+=4)box(u+sign*j,v-1,1,3,ACCENT_GLOW);
      }
   }
   public static void keycap(int x,int y,int w,int h,int col,boolean on){
      if(w<8||h<7)return;
      int face=on?tone(0xff783de1,2):col;
      box(x+2,y+2,w-4,h-2,on?0xff3f2177:0xff100e16);
      box(x,y+2,w,h-5,face);box(x+1,y+1,w-2,h-3,face);
      box(x+2,y,w-4,1,on?ACCENT_GLOW:0xff50495e);
      box(x+1,y+1,w-2,h/2-1,on?0x26ffffff:0x0dffffff);
   }
   static {
      apply(10);
   }

   public static class StyledButton extends GuiButton {
      private final boolean primary;

      public StyledButton(int var1, int var2, int var3, int var4, int var5, String var6, boolean var7) {
         super(var1, var2, var3, var4, var5, var6);
         this.primary = var7;
      }

      public void func_146112_a(Minecraft var1, int var2, int var3) {
         if (this.field_146125_m) {
            FontRenderer var4 = var1.field_71466_p;
            this.field_146123_n = var2 >= this.field_146128_h
               && var3 >= this.field_146129_i
               && var2 < this.field_146128_h + this.field_146120_f
               && var3 < this.field_146129_i + this.field_146121_g;
            int var5;
            if (!this.field_146124_l) {
               var5 = DarkPurpleStyle.translucent(DarkPurpleStyle.PANEL_BG, 145);
               int var6 = -14208960;
            } else if (this.primary) {
               var5 = this.field_146123_n ? DarkPurpleStyle.translucent(DarkPurpleStyle.ACCENT_GLOW, 165) : DarkPurpleStyle.CARD_HOVER;
               int var11 = DarkPurpleStyle.ACCENT_GLOW;
            } else {
               var5 = this.field_146123_n ? DarkPurpleStyle.CARD_HOVER : DarkPurpleStyle.CARD_BG;
               int var12 = this.field_146123_n ? DarkPurpleStyle.BORDER_PURPLE : DarkPurpleStyle.BORDER_MUTED;
            }

            boolean var7 = var1.field_71462_r instanceof GuiStyledControl;
            if (var7 && !this.field_146123_n) {
               var5 = DarkPurpleStyle.translucent(var5, this.primary ? Math.min(240, DarkPurpleStyle.opacity + 40) : Math.max(35, DarkPurpleStyle.opacity - 17));
            }

            if(amethyst())keycap(field_146128_h,field_146129_i,field_146120_f,field_146121_g,var5,primary&&field_146124_l); else Gui.func_73734_a(
               this.field_146128_h, this.field_146129_i, this.field_146128_h + this.field_146120_f, this.field_146129_i + this.field_146121_g, var5
            );
            if (this.field_146123_n && this.field_146124_l) {
               Gui.func_73734_a(
                  this.field_146128_h,
                  this.field_146129_i + this.field_146121_g - 2,
                  this.field_146128_h + this.field_146120_f,
                  this.field_146129_i + this.field_146121_g,
                  DarkPurpleStyle.ACCENT_GLOW
               );
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            int var8 = !this.field_146124_l ? -9075046 : -1906448;
            String var9 = this.field_146126_j == null ? "" : this.field_146126_j;
            if (var4.func_78256_a(var9) > this.field_146120_f - 4) {
               var9 = var4.func_78269_a(var9, Math.max(1, this.field_146120_f - 8)) + "…";
            }

            int var10 = this.field_146128_h + (this.field_146120_f - var4.func_78256_a(var9)) / 2;
            if (var7) {
               var4.func_78261_a(var9, var10, this.field_146129_i + (this.field_146121_g - 8) / 2, var8);
            } else {
               var4.func_78276_b(var9, var10, this.field_146129_i + (this.field_146121_g - 8) / 2, var8);
            }

            StudioButtonHighlight.draw(this, this.field_146120_f, this.field_146121_g);
         }
      }
   }
}

