package com.ans.aistudio.gui;

import com.ans.aistudio.StudioConfig;
import com.ans.aistudio.ai.AiProvider;
import com.ans.aistudio.ai.AiQuota;
import com.ans.aistudio.ai.AiService;
import com.ans.aistudio.ai.ModelStatus;
import com.ans.autobuilder.client.gui.DarkPurpleStyle;
import java.awt.Desktop;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.FontRenderer;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/** Where the player picks who builds: the hybrid, one service with one model, or a program on this computer. */
public final class GuiAiProviders extends GuiScreen {
   private static final int ROW = 14;
   private final GuiScreen parent;
   private final List<Object> rows = new ArrayList<>();
   private AiProvider chosen = StudioConfig.aiProvider;
   private GuiTextField key, url, requests, tokens;
   private int side, x, w, bottom, scroll;
   private boolean checking;
   private String status = "";

   public GuiAiProviders(GuiScreen parent) {
      this.parent = parent;
      AiProvider.Kind kind = null;
      for (AiProvider provider : AiProvider.values()) {
         if (provider.kind != kind && provider.kind != AiProvider.Kind.AUTO) rows.add(provider.kind);
         kind = provider.kind;
         rows.add(provider);
      }
   }

   static int color(int badge) {
      return badge == ModelStatus.OK ? UiTheme.ACCENT_GREEN : badge == ModelStatus.LIMIT ? UiTheme.ACCENT_AMBER : badge == ModelStatus.DOWN || badge == ModelStatus.BAD_KEY ? UiTheme.ACCENT_RED : UiTheme.TEXT_DIM;
   }

   private GuiTextField field(int fx, int fy, int fw, int limit, String text) {
      GuiTextField field = new GuiTextField(fontRendererObj, fx + 1, fy, fw - 2, 16);
      field.setMaxStringLength(limit);
      field.setText(text);
      return field;
   }

   private UiTheme.FlatButton button(int id, int bx, int by, int bw, String text, String hint, int kind) {
      UiTheme.FlatButton button = new UiTheme.FlatButton(id, bx, by, bw, 17, text, UiTheme.ACCENT_CYAN);
      button.hint = hint;
      button.kind = kind;
      buttonList.add(button);
      return button;
   }

   @Override
   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      side = Math.max(132, Math.min(200, width * 34 / 100));
      x = side + 12;
      w = Math.min(420, width - x - 8);
      bottom = height - 20;
      scroll(0);
      build();
   }

   private int modelY() {
      return 32 + 13 + 10 * about().size() + 5;
   }

   private List<String> about() {
      @SuppressWarnings("unchecked")
      List<String> lines = fontRendererObj.listFormattedStringToWidth(chosen.about, w);
      return lines;
   }

   private void build() {
      buttonList.clear();
      key = url = requests = tokens = null;
      int half = (w - 4) / 2;
      button(1, x, bottom - 17, half, "Вибрати", "Генерувати через «" + chosen.label + "»", 3);
      button(0, x + half + 4, bottom - 17, w - half - 4, "Назад", "Зберегти налаштування й повернутись", 0);
      int y = modelY();
      if (chosen.remote()) {
         String model = chosen.model.isEmpty() ? "Авто" : chosen.model;
         button(2, x, y + 10, half, "Модель: " + model, "«Авто» бере найкращу з доступних. Натисни, щоб вибрати зі списку", 0);
         UiTheme.FlatButton check = button(3, x + half + 4, y + 10, w - half - 4, ModelStatus.checking() ? "Перевіряю…" : "Перевірити моделі", "Коротким запитом перевіряє, хто зараз відповідає", 0);
         check.enabled = !ModelStatus.checking() && chosen.ready();
         y += 32;
         if (!chosen.keyName.isEmpty()) {
            boolean set = !chosen.key.isEmpty();
            int bw = Math.min(66, w / 4);
            key = field(x, y + 10, w - bw - 4, 300, "");
            button(4, x + w - bw, y + 10, bw, set ? "Видалити" : "Зберегти", set ? "Прибрати ключ із цього комп’ютера" : "Зберегти ключ лише на цьому комп’ютері", 0);
            y += 30;
         }
         if (chosen.hasUrl()) {
            url = field(x, y + 10, w, 200, chosen.url);
            y += 30;
         }
         if (!chosen.site.isEmpty() && y + 17 < bottom - 60) button(5, x, y, w, (chosen.kind == AiProvider.Kind.LOCAL ? "Завантажити: " : "Отримати ключ: ") + chosen.site, "Відкрити сайт у браузері", 0);
      } else if (chosen == AiProvider.HYBRID_AUTO) {
         button(6, x, y, w, "Платні ключі в гібриді: " + (StudioConfig.hybridPaid ? "так" : "ні"), "Якщо «ні», гібрид ніколи не витрачає твої гроші", 0).active = StudioConfig.hybridPaid;
         button(3, x, y + 20, w, ModelStatus.checking() ? "Перевіряю…" : "Перевірити моделі", "Перевірити всі сервіси, які беруть участь у гібриді", 0).enabled = !ModelStatus.checking();
      }
      if (chosen.needsKey()) {
         requests = field(x, bottom - 37, half, 7, StudioConfig.aiDailyRequests == 0 ? "" : "" + StudioConfig.aiDailyRequests);
         tokens = field(x + half + 4, bottom - 37, w - half - 4, 9, StudioConfig.aiDailyTokens == 0 ? "" : "" + StudioConfig.aiDailyTokens);
      }
      checking = ModelStatus.checking();
   }

   private static int number(GuiTextField field) {
      String digits = field.getText().replaceAll("\\D", "");
      return digits.isEmpty() ? 0 : (int)Math.min(999999999L, Long.parseLong(digits));
   }

   /** Fields are applied when leaving a provider, so nothing typed is lost. */
   private void keep() {
      if (key != null && !key.getText().trim().isEmpty()) saveKey();
      if (url != null && !url.getText().trim().equals(chosen.url)) {
         chosen.url = url.getText().trim();
         ModelStatus.forget(chosen);
      }
      if (requests != null) {
         StudioConfig.aiDailyRequests = number(requests);
         StudioConfig.aiDailyTokens = number(tokens);
      }
      StudioConfig.sync(true);
   }

   private void saveKey() {
      // Copied keys often carry quotes, spaces or a "Bearer" in front.
      chosen.key = key.getText().trim().replaceFirst("(?i)^bearer\\s+", "").replaceAll("[\\s\"']", "");
      key.setText("");
      ModelStatus.forget(chosen);
      StudioConfig.sync(true);
      ModelStatus.check(chosen);
      status = "Ключ збережено, перевіряю його";
   }

   @Override
   protected void actionPerformed(GuiButton button) {
      if (!button.enabled) return;
      if (button.id == 0) {
         close();
         return;
      }
      if (button.id == 1) {
         keep();
         if (chosen.remote() && !chosen.ready()) {
            status = chosen.needsKey() && chosen.key.isEmpty() ? "Спочатку встав ключ" : "Перевір адресу або Account ID";
            build();
            return;
         }
         StudioConfig.aiProvider = chosen;
         close();
         return;
      }
      if (button.id == 2) {
         keep();
         models();
         return;
      }
      if (button.id == 3) {
         keep();
         if (chosen == AiProvider.HYBRID_AUTO) {
            for (AiProvider provider : AiProvider.values()) if (provider.remote() && provider.ready() && (provider.kind != AiProvider.Kind.PAID || StudioConfig.hybridPaid)) ModelStatus.check(provider);
         } else {
            ModelStatus.check(chosen);
         }
         status = "";
      } else if (button.id == 4) {
         if (chosen.key.isEmpty()) {
            if (!key.getText().trim().isEmpty()) saveKey();
         } else {
            chosen.key = "";
            ModelStatus.forget(chosen);
            StudioConfig.sync(true);
            status = "Ключ видалено";
         }
      } else if (button.id == 5) {
         String site = "https://" + chosen.site;
         Thread thread = new Thread(() -> {
            try {
               Desktop.getDesktop().browse(URI.create(site));
            } catch (Exception | LinkageError exception) {
               mc.func_152344_a(() -> status = "Відкрий у браузері: " + site);
            }
         }, "ANS open site");
         thread.setDaemon(true);
         thread.start();
      } else if (button.id == 6) {
         StudioConfig.hybridPaid = !StudioConfig.hybridPaid;
         StudioConfig.sync(true);
      }
      build();
   }

   private void models() {
      List<GuiPickList.Row> list = new ArrayList<>();
      list.add(new GuiPickList.Row("Авто", "Найкраща з тих, що зараз відповідають", () -> model(""), null));
      List<String> known = ModelStatus.known(chosen);
      if (known.isEmpty()) list.add(new GuiPickList.Row("Список порожній: натисни «Перевірити моделі»", "", null, null));
      for (String id : known) {
         int badge = ModelStatus.badge(chosen, id);
         GuiPickList.Row row = new GuiPickList.Row(id, ModelStatus.text(badge) + (ModelStatus.sees(chosen, id) ? ", бачить фото" : "") + (ModelStatus.free(chosen, id) ? ", безкоштовна" : ""), () -> model(id), null);
         row.color = color(badge);
         list.add(row);
      }
      mc.displayGuiScreen(new GuiPickList(this, chosen.label + ": модель", list));
   }

   private void model(String id) {
      chosen.model = id;
      StudioConfig.sync(true);
      build();
   }

   private void close() {
      keep();
      mc.displayGuiScreen(parent);
   }

   private int visible() {
      return (bottom - 32) / ROW;
   }

   private void scroll(int by) {
      scroll = Math.max(0, Math.min(Math.max(0, rows.size() - visible()), scroll + by));
   }

   @Override
   public void handleMouseInput() {
      super.handleMouseInput();
      int wheel = Mouse.getEventDWheel();
      if (wheel != 0) scroll(wheel > 0 ? -2 : 2);
   }

   private GuiTextField[] fields() {
      return new GuiTextField[]{key, url, requests, tokens};
   }

   @Override
   protected void mouseClicked(int mx, int my, int button) {
      int row = my < 32 || mx < 6 || mx >= side ? -1 : (my - 32) / ROW;
      if (row >= 0 && row < visible() && scroll + row < rows.size() && rows.get(scroll + row) instanceof AiProvider) {
         keep();
         chosen = (AiProvider)rows.get(scroll + row);
         status = "";
         build();
         return;
      }
      super.mouseClicked(mx, my, button);
      for (GuiTextField field : fields()) if (field != null) field.mouseClicked(mx, my, button);
   }

   @Override
   protected void keyTyped(char c, int code) {
      if (code == 1) {
         close();
         return;
      }
      if (code == 28 && key != null && key.isFocused() && !key.getText().trim().isEmpty()) {
         saveKey();
         build();
         return;
      }
      for (GuiTextField field : fields()) if (field != null && field.isFocused()) field.textboxKeyTyped(c, code);
   }

   @Override
   public void updateScreen() {
      for (GuiTextField field : fields()) if (field != null) field.updateCursorCounter();
      if (checking != ModelStatus.checking()) {
         String typed = key == null ? "" : key.getText();
         keep(typed);
      }
   }

   /** Rebuilds after a check without dropping a key that is being typed. */
   private void keep(String typed) {
      String address = url == null ? null : url.getText();
      build();
      if (key != null) key.setText(typed);
      if (url != null && address != null) url.setText(address);
   }

   @Override
   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }

   private void secret() {
      String text = key.getText();
      if (text.isEmpty()) {
         DarkPurpleStyle.field(key);
         if (!key.isFocused()) fontRendererObj.drawString(chosen.key.isEmpty() ? "Встав ключ сюди, Ctrl+V" : "•••••••••••••••• збережено", key.xPosition + 4, key.yPosition + 4, UiTheme.TEXT_DIM);
         return;
      }
      // The field itself never gets to draw what it holds.
      DarkPurpleStyle.well(key.xPosition, key.yPosition, key.width, key.height, key.isFocused());
      fontRendererObj.drawString(fontRendererObj.trimStringToWidth(text.replaceAll(".", "*"), key.width - 8), key.xPosition + 4, key.yPosition + 5, UiTheme.TEXT_PRIMARY);
   }

   @Override
   public void drawScreen(int mx, int my, float partial) {
      DarkPurpleStyle.backdrop(width, height);
      drawRect(0, 0, width, 27, UiTheme.BG_HEADER);
      FontRenderer font = fontRendererObj;
      font.drawString("AI-провайдери", 10, 10, UiTheme.TEXT_PRIMARY);
      String usage = font.trimStringToWidth(AiQuota.session(), width - 110);
      font.drawString(usage, width - 8 - font.getStringWidth(usage), 10, UiTheme.TEXT_DIM);
      drawRect(6, 30, side, bottom + 2, UiTheme.BG_PANEL);
      for (int i = 0; i < visible() && scroll + i < rows.size(); i++) {
         Object row = rows.get(scroll + i);
         int top = 32 + i * ROW;
         if (row instanceof AiProvider.Kind) {
            font.drawString(font.trimStringToWidth(((AiProvider.Kind)row).label, side - 16), 10, top + 4, UiTheme.TEXT_DIM);
            continue;
         }
         AiProvider provider = (AiProvider)row;
         boolean hover = mx >= 6 && mx < side && my >= top && my < top + ROW;
         if (provider == chosen || hover) drawRect(7, top, side - 1, top + ROW, provider == chosen ? DarkPurpleStyle.SELECTED : DarkPurpleStyle.ROW);
         int badge = ModelStatus.badge(provider);
         Gui.drawRect(12, top + 5, 16, top + 9, color(badge));
         String text = provider == StudioConfig.aiProvider ? "вибрано" : badge == ModelStatus.UNKNOWN || badge == ModelStatus.OK && !provider.remote() ? "" : ModelStatus.text(badge);
         int space = font.getStringWidth(text);
         font.drawString(font.trimStringToWidth(provider.label, side - 30 - space), 21, top + 3, UiTheme.TEXT_PRIMARY);
         font.drawString(text, side - 5 - space, top + 3, provider == StudioConfig.aiProvider ? UiTheme.ACCENT_CYAN : color(badge));
      }

      font.drawString(chosen.label, x, 32, UiTheme.TEXT_PRIMARY);
      List<String> about = about();
      for (int i = 0; i < about.size(); i++) font.drawString(about.get(i), x, 45 + i * 10, UiTheme.TEXT_MUTED);
      int y = modelY();
      if (chosen.remote()) {
         font.drawString(font.trimStringToWidth(ModelStatus.explain(chosen, chosen.model), w), x, y, color(ModelStatus.badge(chosen)));
         y += 32;
         if (key != null) {
            font.drawString(font.trimStringToWidth("Ключ, лежить лише в конфігу на цьому ПК", w), x, y, UiTheme.TEXT_DIM);
            secret();
            y += 30;
         }
         if (url != null) {
            font.drawString(chosen == AiProvider.CLOUDFLARE ? "Account ID" : "Base URL", x, y, UiTheme.TEXT_DIM);
            DarkPurpleStyle.field(url);
         }
      }
      if (chosen == AiProvider.HYBRID_AUTO) {
         y += 48;
         font.drawString("Черга зараз, зверху вниз", x, y, UiTheme.TEXT_DIM);
         for (AiProvider provider : AiService.hybrid()) {
            y += 12;
            if (y > bottom - 34) break;
            int badge = ModelStatus.badge(provider);
            Gui.drawRect(x, y + 2, x + 4, y + 6, color(badge));
            font.drawString(font.trimStringToWidth(provider.label + ": " + ModelStatus.explain(provider, provider.model).toLowerCase(java.util.Locale.ROOT), w - 10), x + 9, y, UiTheme.TEXT_MUTED);
         }
      }
      if (requests != null) {
         int half = (w - 4) / 2;
         font.drawString(font.trimStringToWidth("Запитів на день", half), x, bottom - 47, UiTheme.TEXT_DIM);
         font.drawString(font.trimStringToWidth("Токенів на день", w - half - 4), x + half + 4, bottom - 47, UiTheme.TEXT_DIM);
         DarkPurpleStyle.field(requests);
         DarkPurpleStyle.field(tokens);
         for (GuiTextField field : new GuiTextField[]{requests, tokens}) if (field.getText().isEmpty() && !field.isFocused()) font.drawString("без ліміту", field.xPosition + 4, field.yPosition + 4, UiTheme.TEXT_DIM);
         List<String> used = font.listFormattedStringToWidth(AiQuota.keys(), w);
         if (height > 300) for (int i = 0; i < used.size(); i++) font.drawString(used.get(i), x, bottom - 60 - (used.size() - 1 - i) * 10, UiTheme.TEXT_DIM);
      }
      super.drawScreen(mx, my, partial);
      String line = status;
      for (Object each : buttonList) if (((UiTheme.FlatButton)each).over()) line = ((UiTheme.FlatButton)each).hint;
      drawRect(0, height - 15, width, height, UiTheme.BG_HEADER);
      font.drawString(font.trimStringToWidth(line, width - 16), 8, height - 11, UiTheme.TEXT_MUTED);
   }

   @Override
   public boolean doesGuiPauseGame() {
      return false;
   }
}
