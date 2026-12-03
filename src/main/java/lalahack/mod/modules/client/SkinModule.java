package lalahack.mod.modules.client;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.util.AssetInfo.TextureAssetInfo;
import net.minecraft.util.AssetInfo.TextureAsset;
import net.minecraft.util.Identifier;
import net.minecraft.entity.player.PlayerSkinType;
import lalahack.mod.gui.render.MojangSkinLoader;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.render.SkinModel;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.domain.ui.SkinTextureEntry;
import lalahack.util.types.enums.CapeType;
import lalahack.util.types.records.LoadState;
import lalahack.util.types.settings.Setting;
public class SkinModule extends Module {
   private static SkinModule skinModule;
   public final Setting<String> nameSetting = this.addString("Name", "Notch");
   public final Setting<SkinModel> modelSetting = this.addEnum("Model", SkinModel.SLIM);
   public final Setting<Boolean> capeSetting = this.addBoolean("Cape", true);
   public final Setting<CapeType> capeTypeSetting = this.addEnum("CapeType", CapeType.CIALLO);
   private final ExecutorService executorService = Executors.newSingleThreadExecutor(SkinModule::threadFactory);
   private final AtomicLong atomicLong = new AtomicLong();
   private volatile Future future;
   private volatile SkinTextureEntry skinTextureEntry;
   private volatile LoadState loadState = LoadState.IDLE;
   private volatile String label = "";

   public SkinModule() {
      super("Skin", "Changes your local skin and cape.", Category.CLIENT);
      this.capeTypeSetting.setParent(this.capeSetting);
      skinModule = this;
   }

   @Override
   public void onEnable() {
      this.loadSkin((String)this.nameSetting.getValue());
   }

   @Override
   public void onDisable() {
      this.atomicLong.incrementAndGet();
      this.cancelPendingLoad();
      this.skinTextureEntry = null;
      this.loadState = LoadState.IDLE;
      this.label = "";
   }

   @Override
   public void onTick() {
      String text = ((String)this.nameSetting.getValue()).trim();
      if (!text.equals(this.label)) {
         this.loadSkin(text);
      }
   }

   @Override
   public String getDisplayInfo() {
      return switch (this.loadState) {
         case IDLE -> null;
         case LOADING -> "...";
         case SUCCESS -> this.skinTextureEntry == null ? null : this.skinTextureEntry.getLabel();
         case FAILED -> "Failed";
      };
   }
   public boolean isSkinActive() {
      return this.isEnabled() && this.skinTextureEntry != null;
   }

   public boolean isTextureReady() {
      SkinTextureEntry skinTextureEntry2 = this.skinTextureEntry;
      return skinTextureEntry2 != null && skinTextureEntry2.isFlagValue2();
   }

   public net.minecraft.util.AssetInfo.TextureAsset getSkinTextureAsset() {
      SkinTextureEntry skinTextureEntry2 = this.skinTextureEntry;
      if (skinTextureEntry2 == null) {
         return null;
      } else {
         Identifier id = skinTextureEntry2.getIdentifier();
         return new net.minecraft.util.AssetInfo.TextureAssetInfo(id, id);
      }
   }

   public PlayerSkinType getPlayerSkinType() {
      if (this.modelSetting.getValue() == SkinModel.SLIM) {
         return PlayerSkinType.SLIM;
      } else if (this.modelSetting.getValue() == SkinModel.DEFAULT) {
         return PlayerSkinType.WIDE;
      } else {
         SkinTextureEntry skinTextureEntry2 = this.skinTextureEntry;
         return skinTextureEntry2 != null && skinTextureEntry2.isFlagValue() ? PlayerSkinType.SLIM : PlayerSkinType.WIDE;
      }
   }

   public boolean isCapeEnabled() {
      return this.isEnabled() && (Boolean)this.capeSetting.getValue();
   }

   public net.minecraft.util.AssetInfo.TextureAsset getCapeTextureAsset() {
      Identifier id = Identifier.of("lalahack", "cape/" + ((CapeType)this.capeTypeSetting.getValue()).getLabel());
      return new net.minecraft.util.AssetInfo.TextureAssetInfo(id, id);
   }

   public static SkinModule getSkinModule() {
      return skinModule;
   }

   private void loadSkin(String text) {
      String text2 = text.trim();
      this.label = text2;
      long time = this.atomicLong.incrementAndGet();
      this.cancelPendingLoad();
      this.skinTextureEntry = null;
      if (text2.isEmpty()) {
         this.loadState = LoadState.FAILED;
      } else {
         SkinTextureEntry skinTextureEntry2 = MojangSkinLoader.getCachedSkin(text2);
         if (skinTextureEntry2 != null) {
            this.skinTextureEntry = skinTextureEntry2;
            this.loadState = LoadState.SUCCESS;
         } else {
            this.loadState = LoadState.LOADING;
            this.future = this.executorService.submit(() -> this.applyFetchedSkin(text2, time));
         }
      }
   }

   private void cancelPendingLoad() {
      Future future2 = this.future;
      if (future2 != null) {
         future2.cancel(true);
      }

      this.future = null;
   }

   private void applyFetchedSkin(String text, long time) {
      SkinTextureEntry skinTextureEntry2 = MojangSkinLoader.loadSkin(text);
      if (time == this.atomicLong.get() && this.isEnabled()) {
         this.skinTextureEntry = skinTextureEntry2;
         this.loadState = skinTextureEntry2 == null ? LoadState.FAILED : LoadState.SUCCESS;
      }
   }

   private static Thread threadFactory(Runnable action) {
      Thread thread = new Thread(action, "OyVey-SkinFetcher");
      thread.setDaemon(true);
      return thread;
   }
}
