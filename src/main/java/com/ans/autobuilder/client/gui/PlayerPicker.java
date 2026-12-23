package com.ans.autobuilder.client.gui;
import net.minecraft.client.gui.*;
import java.util.*;

final class PlayerPicker extends GuiScreen {
   private final GuiScreen parent;
   private final GuiTextField target;
   private final Set<String> selected = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
   private final List<String> online = new ArrayList<>();
   private int start;
   private int rows;
   private String title = "Учасники онлайн";
   PlayerPicker(GuiScreen parent, GuiTextField target) {
      this.parent=parent; this.target=target;
      for (String token : target.func_146179_b().split("[,;\\s]+")) if (!token.isEmpty()) selected.add(token);
   }
   public void func_73866_w_() {
      field_146292_n.clear();
      online.clear();
      for (Object row : field_146297_k.func_147114_u().field_147303_b) {
         String name=((GuiPlayerInfo)row).field_78831_a;
         if(name.matches("[A-Za-z0-9_]{1,16}") && !online.contains(name)) online.add(name);
      }
      Collections.sort(online,String.CASE_INSENSITIVE_ORDER);
      rows=Math.max(1,Math.min(10,(field_146295_m-75)/21));
      start=Math.max(0,Math.min(start,Math.max(0,online.size()-1)));
      int x=field_146294_l/2-112, y=field_146295_m/2-rows*21/2;
      for(int i=0;i<rows && start+i<online.size();i++) {
         String name=online.get(start+i);
         boolean chosen=selected.contains(name);
         field_146292_n.add(new DarkPurpleStyle.StyledButton(100+i,x,y+i*21,224,19,(chosen?"§a+ ":"  ")+name,chosen));
      }
      y+=rows*21+4;
      field_146292_n.add(new DarkPurpleStyle.StyledButton(1,x,y,30,18,"<",false));
      field_146292_n.add(new DarkPurpleStyle.StyledButton(2,x+194,y,30,18,">",false));
      field_146292_n.add(new DarkPurpleStyle.StyledButton(3,x+34,y,156,18,"Готово",true));
   }
   protected void func_146284_a(GuiButton button) {
      int id=button.field_146127_k;
      if(id==3) {
         String result=String.join(",",selected);
         if(result.length()>700) {title="Забагато учасників";return;}
         target.func_146180_a(result);
         field_146297_k.func_147108_a(parent);
         return;
      }
      if(id==1)start=Math.max(0,start-rows);
      if(id==2 && start+rows<online.size())start+=rows;
      if(id>=100) {
         String name=online.get(start+id-100);
         if(!selected.remove(name))selected.add(name);
      }
      func_73866_w_();
   }
   protected void func_73869_a(char c,int key) {
      if(key==1)field_146297_k.func_147108_a(parent);
   }
   public void func_73863_a(int x,int y,float pt) {
      int top=field_146295_m/2-rows*21/2;
      DarkPurpleStyle.drawOrnatePanel(field_146294_l/2-120,top-24,240,rows*21+54);
      func_73732_a(field_146289_q,title+"  "+(start/rows+1)+"/"+Math.max(1,(online.size()+rows-1)/rows),field_146294_l/2,top-16,-1);
      super.func_73863_a(x,y,pt);
   }
   public boolean func_73868_f(){return false;}
}
