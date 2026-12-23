package com.ans.aistudio.gui;
import net.minecraft.client.gui.*;
import com.ans.autobuilder.client.gui.DarkPurpleStyle;

final class LightPanel extends GuiScreen {
   private final GuiScreen parent;
   private final int[] initial=DarkPurpleStyle.levels.clone();
   private final String[] labels={"Панелі","Картки","Наведення","Акценти","Тло","Шапка","Поля вводу","Текст"};
   LightPanel(GuiScreen parent){this.parent=parent;}
   public void func_73866_w_(){
      field_146292_n.clear();
      int x=field_146294_l/2-144,y=field_146295_m/2-86;
      for(int i=0;i<8;i++){
         field_146292_n.add(new UiTheme.FlatButton(2*i,x+181,y+i*20,26,18,"−",UiTheme.ACCENT_CYAN));
         field_146292_n.add(new UiTheme.FlatButton(2*i+1,x+262,y+i*20,26,18,"+",UiTheme.ACCENT_CYAN));
      }
      String[] footer={"Скинути","Скасувати","Зберегти"};
      for(int i=0;i<3;i++)field_146292_n.add(new UiTheme.FlatButton(16+i,x+97*i,y+165,94,18,footer[i],UiTheme.ACCENT_CYAN));
   }
   protected void func_146284_a(GuiButton b){
      int id=b.field_146127_k;
      int[] v=DarkPurpleStyle.levels;
      if(id<16)v[id/2]=Math.min(140,Math.max(50,v[id/2]+(id%2==0?-5:5)));
      if(id==16)java.util.Arrays.fill(v,100);
      if(id==17)System.arraycopy(initial,0,v,0,8);
      DarkPurpleStyle.refresh();
      if(id==18)DarkPurpleStyle.save();
      if(id>=17)field_146297_k.func_147108_a(parent);
   }
   protected void func_73869_a(char c,int key){if(key==1)func_146284_a(new GuiButton(17,0,0,""));}
   public void func_73863_a(int mx,int my,float pt){
      int x=field_146294_l/2-144,y=field_146295_m/2-86;
      func_73734_a(0,0,field_146294_l,field_146295_m,UiTheme.BG_BACKDROP);
      UiTheme.drawPanel(x-6,y-20,300,210,UiTheme.BG_PANEL,UiTheme.BORDER_SUBTLE);
      func_73732_a(field_146289_q,"Яскравість інтерфейсу",x+144,y-15,UiTheme.TEXT_PRIMARY);
      int[] swatches={UiTheme.BG_PANEL,UiTheme.BG_CARD,UiTheme.BORDER_PIP,UiTheme.ACCENT_CYAN,UiTheme.BG_BACKDROP,UiTheme.BG_HEADER,UiTheme.BG_INPUT,UiTheme.TEXT_PRIMARY};
      for(int i=0;i<8;i++){
         int row=y+i*20;
         func_73734_a(x,row,x+20,row+17,swatches[i]);
         field_146289_q.func_78276_b(labels[i],x+26,row+5,UiTheme.TEXT_PRIMARY);
         func_73732_a(field_146289_q,DarkPurpleStyle.levels[i]+"%",x+234,row+5,UiTheme.TEXT_PRIMARY);
      }
      super.func_73863_a(mx,my,pt);
   }
}
