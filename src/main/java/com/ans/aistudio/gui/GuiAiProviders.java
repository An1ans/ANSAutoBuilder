package com.ans.aistudio.gui;

import com.ans.aistudio.StudioConfig;
import com.ans.aistudio.ai.AiProvider;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;

public final class GuiAiProviders extends GuiScreen {
   private final GuiScreen parent;
   private AiProvider chosen = StudioConfig.aiProvider;
   private final AiProvider[] order = new AiProvider[]{
      AiProvider.HYBRID_AUTO,
      AiProvider.OFFLINE_ONLY,
      AiProvider.OLLAMA,
      AiProvider.LM,
      AiProvider.CPP,
      AiProvider.OR_FREE,
      AiProvider.GEMINI,
      AiProvider.GROQ,
      AiProvider.CLOUDFLARE,
      AiProvider.SAMBA,
      AiProvider.CEREBRAS,
      AiProvider.OPENROUTER,
      AiProvider.OPENAI,
      AiProvider.CLAUDE,
      AiProvider.DEEPSEEK,
      AiProvider.MISTRAL,
      AiProvider.CUSTOM
   };
   private int left;
   private int top;
   private int panelW;
   private int panelH;
   private int page;
   private int perPage;
   private GuiTextField model;
   private GuiTextField key;
   private GuiTextField extra;
   private boolean revealed = false;

   public GuiAiProviders(GuiScreen var1) {
      this.parent = var1;
   }

   public void initGui() {
      Keyboard.enableRepeatEvents(true);
      this.left = Math.max(4, (this.width - 520) / 2);
      this.top = Math.max(3, (this.height - 280) / 2);
      this.panelW = this.width - 2 * this.left;
      this.panelH = this.height - 2 * this.top;
      this.perPage = Math.max(1, Math.min(15, (this.panelH - 68) / 20));
      this.page = Math.min(this.page, (this.order.length - 1) / this.perPage);
      this.rebuild();
   }

   private void button(int var1, int var2, int var3, int var4, int var5, String var6, boolean var7) {
      UiTheme.FlatButton var8 = new UiTheme.FlatButton(var1, var2, var3, var4, var5, var6, UiTheme.ACCENT_CYAN);
      var8.active = var7;
      this.buttonList.add(var8);
   }

   private GuiTextField field(int var1, int var2, int var3, String var4) {
      GuiTextField var5 = new GuiTextField(this.fontRendererObj, var1, var2, var3, 16);
      var5.setMaxStringLength(4096);
      var5.setText(var4);
      return var5;
   }

   private boolean hasModel() {
      return this.chosen != AiProvider.HYBRID_AUTO && this.chosen != AiProvider.OFFLINE_ONLY;
   }

   private boolean hasKey() {
      return this.chosen.mayBill() || this.chosen == AiProvider.OR_FREE || this.chosen == AiProvider.CUSTOM;
   }

   private boolean hasExtra() {
      return this.chosen == AiProvider.CUSTOM || this.chosen == AiProvider.OLLAMA || this.chosen == AiProvider.CLOUDFLARE;
   }

   private String modelValue() {
      switch (this.chosen) {
         case OLLAMA:
            return StudioConfig.ollamaModel;
         case LM:
            return StudioConfig.lmModel;
         case CPP:
            return StudioConfig.cppModel;
         case GEMINI:
            return StudioConfig.geminiModel;
         case GROQ:
            return StudioConfig.groqModel;
         case OPENROUTER:
            return StudioConfig.openRouterModel;
         case OR_FREE:
            return StudioConfig.freeRouterModel;
         case CLOUDFLARE:
            return StudioConfig.cloudModel;
         case CUSTOM:
            return StudioConfig.customModel;
         case OPENAI:
            return StudioConfig.openAiModel;
         case SAMBA:
            return StudioConfig.sambaModel;
         case CEREBRAS:
            return StudioConfig.cerebrasModel;
         case CLAUDE:
            return StudioConfig.claudeModel;
         case DEEPSEEK:
            return StudioConfig.deepSeekModel;
         case MISTRAL:
            return StudioConfig.mistralModel;
         default:
            return "";
      }
   }

   private String keyValue() {
      switch (this.chosen) {
         case GEMINI:
            return StudioConfig.geminiApiKey;
         case GROQ:
            return StudioConfig.groqApiKey;
         case OPENROUTER:
         case OR_FREE:
            return StudioConfig.openRouterApiKey;
         case CLOUDFLARE:
            return StudioConfig.cloudKey;
         case CUSTOM:
            return StudioConfig.customKey;
         case OPENAI:
            return StudioConfig.openAiKey;
         case SAMBA:
            return StudioConfig.sambaKey;
         case CEREBRAS:
            return StudioConfig.cerebrasKey;
         case CLAUDE:
            return StudioConfig.claudeKey;
         case DEEPSEEK:
            return StudioConfig.deepSeekKey;
         case MISTRAL:
            return StudioConfig.mistralKey;
         default:
            return "";
      }
   }

   private String extraValue() {
      switch (this.chosen) {
         case OLLAMA:
            return StudioConfig.ollamaUrl;
         case CLOUDFLARE:
            return StudioConfig.cloudAccount;
         case CUSTOM:
            return StudioConfig.customUrl;
         default:
            return "";
      }
   }

   private void save() {
      String var1 = this.model == null ? this.modelValue() : this.model.getText().trim();
      String var2 = this.key == null ? this.keyValue() : this.key.getText().trim();
      String var3 = this.extra == null ? this.extraValue() : this.extra.getText().trim();
      switch (this.chosen) {
         case OLLAMA:
            StudioConfig.ollamaModel = var1;
            StudioConfig.ollamaUrl = var3;
            break;
         case LM:
            StudioConfig.lmModel = var1;
            break;
         case CPP:
            StudioConfig.cppModel = var1;
            break;
         case GEMINI:
            StudioConfig.geminiModel = var1;
            StudioConfig.geminiApiKey = var2;
            break;
         case GROQ:
            StudioConfig.groqModel = var1;
            StudioConfig.groqApiKey = var2;
            break;
         case OPENROUTER:
            StudioConfig.openRouterModel = var1;
            StudioConfig.openRouterApiKey = var2;
            break;
         case OR_FREE:
            StudioConfig.freeRouterModel = var1;
            StudioConfig.openRouterApiKey = var2;
            break;
         case CLOUDFLARE:
            StudioConfig.cloudModel = var1;
            StudioConfig.cloudKey = var2;
            StudioConfig.cloudAccount = var3;
            break;
         case CUSTOM:
            StudioConfig.customModel = var1;
            StudioConfig.customKey = var2;
            StudioConfig.customUrl = var3;
            break;
         case OPENAI:
            StudioConfig.openAiModel = var1;
            StudioConfig.openAiKey = var2;
            break;
         case SAMBA:
            StudioConfig.sambaModel = var1;
            StudioConfig.sambaKey = var2;
            break;
         case CEREBRAS:
            StudioConfig.cerebrasModel = var1;
            StudioConfig.cerebrasKey = var2;
            break;
         case CLAUDE:
            StudioConfig.claudeModel = var1;
            StudioConfig.claudeKey = var2;
            break;
         case DEEPSEEK:
            StudioConfig.deepSeekModel = var1;
            StudioConfig.deepSeekKey = var2;
            break;
         case MISTRAL:
            StudioConfig.mistralModel = var1;
            StudioConfig.mistralKey = var2;
      }

      StudioConfig.aiProvider = this.chosen;
      StudioConfig.sync(true);
   }

   private int sx() {
      return this.left + this.panelW / 3 + 12;
   }

   private int sw() {
      return Math.max(10, this.left + this.panelW - this.sx() - 9);
   }

   private String prefix(AiProvider var1) {
      switch (var1) {
         case GEMINI:
         case GROQ:
         case CLOUDFLARE:
         case SAMBA:
         case CEREBRAS:
            return "~ ";
         case OPENROUTER:
         case OPENAI:
         default:
            return var1.mayBill() ? "$ " : "";
         case OR_FREE:
            return "FREE ";
         case CUSTOM:
            return "* ";
      }
   }

   private void rebuild() {
      this.buttonList.clear();
      int var1 = this.panelW / 3 - 12;

      for (int var2 = this.page * this.perPage; var2 < Math.min(this.order.length, (this.page + 1) * this.perPage); var2++) {
         this.button(
            100 + var2,
            this.left + 7,
            this.top + 29 + (var2 - this.page * this.perPage) * 20,
            var1,
            18,
            this.prefix(this.order[var2]) + this.order[var2].label,
            this.chosen == this.order[var2]
         );
      }

      this.button(2, this.left + 7, this.top + this.panelH - 34, var1 / 2 - 1, 16, "<", false);
      this.button(3, this.left + 7 + var1 / 2, this.top + this.panelH - 34, var1 / 2, 16, ">", false);
      this.button(1, this.left + this.panelW - 80, this.top + this.panelH - 19, 74, 16, "Готово", true);
      this.button(6, this.sx(), this.top + this.panelH - 19, Math.max(10, this.sw() - 79), 16, "Економія AI", false);
      this.model = this.hasModel() ? this.field(this.sx(), this.top + 65, this.sw(), this.modelValue()) : null;
      this.key = this.hasKey() ? this.field(this.sx(), this.top + 97, this.sw(), this.keyValue()) : null;
      this.extra = this.hasExtra() ? this.field(this.sx(), this.top + 129, this.sw(), this.extraValue()) : null;
      if (this.hasKey()) {
         this.button(
            4,
            this.sx(),
            this.top + 97,
            this.sw(),
            16,
            this.revealed ? "Приховати ключ" : (this.keyValue().isEmpty() ? "Ввести API-ключ" : "Змінити / показати ключ"),
            false
         );
      }

      if (this.revealed && this.hasKey()) {
         this.buttonList.remove(this.buttonList.size() - 1);
         this.button(4, this.left + this.panelW - 58, this.top + 81, 49, 15, "Сховати", false);
      }

      if (this.chosen.mayBill() || this.chosen == AiProvider.CUSTOM) {
         this.button(
            5,
            this.sx(),
            this.top + this.panelH - 38,
            this.sw(),
            17,
            StudioConfig.allowBillable ? "Оплата / квота: дозволено" : "Оплата / квота: вимкнено",
            StudioConfig.allowBillable
         );
      }
   }

   protected void actionPerformed(GuiButton var1) {
      this.save();
      if (var1.id == 1) {
         this.mc.displayGuiScreen(this.parent);
      } else if (var1.id == 6) {
         this.mc.displayGuiScreen(new GuiAiQuota(this));
      } else {
         if (var1.id == 2) {
            this.page = Math.max(0, this.page - 1);
         } else if (var1.id == 3) {
            this.page = Math.min((this.order.length - 1) / this.perPage, this.page + 1);
         } else if (var1.id == 4) {
            this.revealed = !this.revealed;
         } else if (var1.id == 5) {
            StudioConfig.allowBillable = !StudioConfig.allowBillable;
            StudioConfig.sync(true);
         } else if (var1.id >= 100 && var1.id < 100 + this.order.length) {
            this.chosen = this.order[var1.id - 100];
            this.revealed = false;
            StudioConfig.aiProvider = this.chosen;
            StudioConfig.sync(true);
         }

         this.rebuild();
      }
   }

   public void drawScreen(int var1, int var2, float var3) {
      UiTheme.drawPanel(this.left, this.top, this.panelW, this.panelH, UiTheme.BG_PANEL, UiTheme.BORDER_SUBTLE);
      this.drawString(this.fontRendererObj, "ANS AI Studio · AI-провайдери", this.left + 8, this.top + 9, UiTheme.TEXT_PRIMARY);
      this.drawString(this.fontRendererObj, this.chosen.label, this.sx(), this.top + 30, UiTheme.ACCENT_CYAN);
      this.drawString(this.fontRendererObj, this.fontRendererObj.trimStringToWidth(this.chosen.category, this.sw()), this.sx(), this.top + 42, UiTheme.TEXT_MUTED);
      if (this.model != null) {
         this.drawString(this.fontRendererObj, "Модель (API ID)", this.sx(), this.top + 54, UiTheme.TEXT_DIM);
         this.model.drawTextBox();
      }

      if (this.key != null) {
         this.drawString(this.fontRendererObj, "API-ключ (тільки клієнт)", this.sx(), this.top + 86, UiTheme.TEXT_DIM);
         if (this.revealed) {
            this.key.drawTextBox();
         }
      }

      if (this.extra != null) {
         this.drawString(this.fontRendererObj, this.chosen == AiProvider.CLOUDFLARE ? "Account ID" : "URL", this.sx(), this.top + 118, UiTheme.TEXT_DIM);
         this.extra.drawTextBox();
      }

      if (this.chosen == AiProvider.HYBRID_AUTO) {
         this.fontRendererObj
            .drawSplitString(
               "Ollama → OpenRouter Free (з ключем) → офлайн пресети. Без автоматичної оплати.", this.sx(), this.top + 58, this.sw(), UiTheme.TEXT_MUTED
            );
      }

      if (this.chosen == AiProvider.OR_FREE) {
         this.fontRendererObj.drawSplitString("Лише openrouter/free або ID :free; можливі квоти.", this.sx(), this.top + 119, this.sw(), UiTheme.TEXT_MUTED);
      }

      if (this.chosen == AiProvider.OFFLINE_ONLY) {
         this.fontRendererObj.drawSplitString("Готові процедурні моделі без запитів до AI.", this.sx(), this.top + 59, this.sw(), UiTheme.TEXT_MUTED);
      }

      super.drawScreen(var1, var2, var3);
   }

   protected void keyTyped(char var1, int var2) {
      if (var2 == 1) {
         this.save();
         this.mc.displayGuiScreen(this.parent);
      } else {
         if (this.model != null) {
            this.model.textboxKeyTyped(var1, var2);
         }

         if (this.key != null && this.revealed) {
            this.key.textboxKeyTyped(var1, var2);
         }

         if (this.extra != null) {
            this.extra.textboxKeyTyped(var1, var2);
         }
      }
   }

   protected void mouseClicked(int var1, int var2, int var3) {
      super.mouseClicked(var1, var2, var3);
      if (this.model != null) {
         this.model.mouseClicked(var1, var2, var3);
      }

      if (this.key != null && this.revealed) {
         this.key.mouseClicked(var1, var2, var3);
      }

      if (this.extra != null) {
         this.extra.mouseClicked(var1, var2, var3);
      }
   }

   public void updateScreen() {
      if (this.model != null) {
         this.model.updateCursorCounter();
      }

      if (this.key != null) {
         this.key.updateCursorCounter();
      }

      if (this.extra != null) {
         this.extra.updateCursorCounter();
      }
   }

   public void onGuiClosed() {
      this.save();
      Keyboard.enableRepeatEvents(false);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }
}
