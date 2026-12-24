package com.ans.aistudio.gui;

import com.ans.aistudio.ai.OfflinePresetLibrary;
import com.ans.aistudio.core.StudioDocument;
import com.ans.aistudio.editor.Viewport3DRenderer;
import java.io.IOException;
import org.apache.logging.log4j.LogManager;

final class CatalogPreview {
   private final Viewport3DRenderer view;
   private StudioDocument doc;
   private int lastW = -1;
   private int lastH = -1;
   private boolean unreadable;

   CatalogPreview() {
      this(new Viewport3DRenderer());
   }

   CatalogPreview(Viewport3DRenderer viewport3DRenderer) {
      this.view = viewport3DRenderer;
      this.view.yaw = 38.0F;
      this.view.pitch = 26.0F;
      this.view.showAxes = false;
      this.view.showHandles = false;
      this.view.grid = false;
      this.view.cinematic = true;
      this.view.useRealTextures = true;
   }

   StudioDocument document() {
      return this.doc;
   }

   boolean failed() {
      return this.unreadable;
   }

   void clear() {
      this.doc = null;
      this.unreadable = false;
      this.lastW = -1;
      this.lastH = -1;
   }

   void show(StudioDocument studioDocument) {
      this.clear();
      this.doc = studioDocument;
      this.unreadable = studioDocument == null;
   }

   void load(OfflinePresetLibrary.PresetInfo presetInfo) {
      if (presetInfo == null) {
         this.clear();
      } else {
         try {
            this.show(AuthorPresets.has(presetInfo) ? AuthorPresets.load(presetInfo) : LocalPresets.build(presetInfo));
         } catch (RuntimeException | IOException ioException) {
            this.show(null);
            LogManager.getLogger("ANS").warn("Cannot preview catalog preset " + presetInfo.id, ioException);
         }
      }
   }

   private void fit(int index, int index2) {
      if (this.lastW != index || this.lastH != index2) {
         this.view.zoom = 1.0F;
         this.view.panX = 0.0F;
         this.view.panY = 0.0F;
         float scale = Float.MAX_VALUE;
         float scale2 = Float.MAX_VALUE;
         float scale3 = -Float.MAX_VALUE;
         float scale4 = -Float.MAX_VALUE;

         for (int index3 = 0; index3 < 8; index3++) {
            float[] project2 = this.view
               .project(
                  this.doc,
                  (index3 & 1) == 0 ? 0.0F : this.doc.getWidth(),
                  (index3 & 2) == 0 ? 0.0F : this.doc.getHeight(),
                  (index3 & 4) == 0 ? 0.0F : this.doc.getLength(),
                  0,
                  0,
                  index,
                  index2
               );
            scale = Math.min(scale, project2[0]);
            scale2 = Math.min(scale2, project2[1]);
            scale3 = Math.max(scale3, project2[0]);
            scale4 = Math.max(scale4, project2[1]);
         }

         this.view.zoom = Math.min(5.0F, Math.min((index - 14.0F) / Math.max(1.0F, scale3 - scale), (index2 - 14.0F) / Math.max(1.0F, scale4 - scale2)));
         this.view.panY = -0.02F * index2;
         this.lastW = index;
         this.lastH = index2;
      }
   }

   void draw(int index, int index2, int index3, int index4) {
      if (this.doc != null && index3 >= 24 && index4 >= 24) {
         this.fit(index3, index4);
         this.view.render(this.doc, index, index2, index3, index4);
      }
   }
}
