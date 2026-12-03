package lalahack.mod.modules.misc;

import bichi.event.system.Subscribe;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import lalahack.api.events.lifecycle.ClientTickPostEvent;
import lalahack.api.events.lifecycle.PlayerDeathEvent;
import lalahack.api.events.lifecycle.TotemPopEvent;
import lalahack.mod.modules.support.Module;
import lalahack.mod.settings.enums.render.ChatScope;
import lalahack.mod.settings.enums.ui.Category;
import lalahack.util.types.options.AutoEZStyle;
import lalahack.util.types.settings.Setting;

public final class AutoEZModule extends Module {
   private static final List<String> listValue = List.of(
      "\u4e00\u7834\uff01\u5367\u9f99\u51fa\u5c71",
      "\u4e8c\u8fde\uff01\u4e3e\u4e16\u65e0\u53cc",
      "\u4e09\u6740\uff01\u4e09\u9633\u5f00\u6cf0",
      "\u56db\u6740\uff01\u56db\u65b9\u65e0\u654c",
      "\u4e94\u6740\uff01\u4e94\u65b9\u4ff1\u706d",
      "\u516d\u6740\uff01\u516d\u9053\u8f6e\u56de"
   );
   private static final List<String> catgirlMessages = List.of(
      "\u55b5\u545c\uff5e%player% \u88ab\u672c\u55b5\u62cd\u6241\u5566\uff0c%totems% \u4e2a\u56fe\u817e\u90fd\u4e0d\u591f\u57ab\u722a\u5b50\u7684\u5462\uff5e",
      "\u54fc\u54fc\uff0c%player% \u4f60\u7684\u56fe\u817e\u597d\u597d\u5403\u55b5\uff01\u4e00\u5171 %totems% \u4e2a\uff0c\u8c22\u8c22\u6b3e\u5f85\uff5e",
      "%player% \u4f60\u4e5f\u592a\u4e0d\u7981\u9017\u4e86\u5427\u55b5\uff5e\u624d %totems% \u4e2a\u56fe\u817e\u5c31\u8eba\u4e0b\u4e86\uff1f",
      "\u672c\u55b5\u7684\u722a\u5b50\u53ef\u662f\u5f88\u5229\u7684\u54e6\uff5e%player%\uff0c\u4e0b\u6b21\u8bb0\u5f97\u591a\u5e26\u51e0\u4e2a\u56fe\u817e\u55b5\uff01",
      "\u55b5\uff1f%player% \u600e\u4e48\u4e0d\u52a8\u4e86\uff1f\u4eba\u5bb6\u8fd8\u6ca1\u73a9\u591f\u5462\uff5e\uff08%totems% \u4e2a\u56fe\u817e\uff09",
      "\u5450\u5450\uff5e%player%\uff0c\u4f60\u7684 %totems% \u4e2a\u56fe\u817e\u73b0\u5728\u90fd\u662f\u672c\u55b5\u7684\u6218\u5229\u54c1\u54af\u266a",
      "\u574f\u732b\u732b\u8981\u5f00\u59cb\u54ac\u4eba\u5566\u55b5\uff01%player% \u5df2\u88ab\u54ac\u6389 %totems% \u4e2a\u56fe\u817e\uff5e",
      "%player% \u4e56\u4e56\u8eba\u597d\u55b5\uff5e\u672c\u55b5\u4eca\u5929\u5fc3\u60c5\u597d\uff0c\u5c31\u6536\u4e0b\u8fd9 %totems% \u4e2a\u56fe\u817e\u5427",
      "\u5514\u59c6\uff5e%player% \u7684\u5473\u9053\u4e00\u822c\u822c\u561b\uff0c%totems% \u4e2a\u56fe\u817e\u90fd\u56bc\u4e0d\u51fa\u5473\u9053\u55b5",
      "\u55b5\u54c8\u54c8\uff5e%player% \u53c8\u9001\u6765 %totems% \u4e2a\u56fe\u817e\uff0c\u672c\u55b5\u7684\u6536\u85cf\u53c8\u53d8\u591a\u5566\uff01",
      "%player% \u4f60\u6296\u4ec0\u4e48\u5440\uff5e\u672c\u55b5\u7684\u722a\u5b50\u8fd8\u6ca1\u4f38\u51fa\u6765\u5462\u55b5",
      "\u5495\u565c\u5495\u565c\uff5e\u5403\u9971\u4e86\u55b5\u3002%player% \u7684 %totems% \u4e2a\u56fe\u817e\u6b63\u597d\u5f53\u70b9\u5fc3",
      "\u7b28\u86cb %player%\uff0c\u56fe\u817e\u8981\u8fd9\u6837\u7528\u7684\u5566\u2014\u2014\u554a\uff0c\u4f60\u5df2\u7ecf\u6ca1\u6709\u4e86\u55b5",
      "\u672c\u55b5\u52c9\u4e3a\u5176\u96be\u5730\u6536\u4e0b %player% \u7684 %totems% \u4e2a\u56fe\u817e\uff0c\u4e0d\u8bb8\u518d\u9001\u4e86\u54e6\uff5e",
      "\u55b5\uff5e%player% \u4e0b\u6b21\u518d\u6765\u966a\u672c\u55b5\u73a9\u561b\uff0c\u8bb0\u5f97\u591a\u5e26\u70b9\u56fe\u817e\u266a"
   );
   private static final List<String> gentlemanMessages = List.of(
      "\u627f\u8ba9\u4e86\uff0c%player%\u3002",
      "%player% \u5144\u53f0\u597d\u8eab\u624b\uff0c\u53ef\u60dc\u5dee\u4e86 %totems% \u4e2a\u56fe\u817e\u7684\u8fd0\u6c14\u3002",
      "\u591a\u8c22 %player% \u7684 %totems% \u4e2a\u56fe\u817e\uff0c\u7b11\u7eb3\u4e86\u3002",
      "\u627f\u8499 %player% relent\uff0c\u5728\u4e0b\u4fa5\u5e78\u3002",
      "%player% \u8d70\u597d\uff0c\u4e0d\u9001\u3002",
      "\u6b64\u756a\u5207\u78cb\uff0c%player% \u53d7\u7d2f\u4e86\u3002",
      "\u5728\u4e0b\u5510\u7a81\uff0c%player% \u7684 %totems% \u4e2a\u56fe\u817e\u6743\u5f53\u89c1\u9762\u793c\u3002",
      "%player% \u6280\u827a\u4e0d\u4fd7\uff0c\u6765\u65e5\u518d\u4f1a\u3002",
      "\u5f97\u7f6a\u4e86\uff0c%player%\uff0c\u975e\u6218\u4e4b\u7f6a\u3002",
      "%player% \u8bf7\u8d77\uff0c\u5730\u4e0a\u51c9\u3002",
      "\u627f %player% \u76f8\u8ba9 %totems% \u4e2a\u56fe\u817e\uff0c\u6127\u4e0d\u6562\u5f53\u3002",
      "%player% \u4e0d\u5fc5\u6302\u6000\uff0c\u80dc\u8d1f\u4e43\u5175\u5bb6\u5e38\u4e8b\u3002",
      "\u5728\u4e0b\u5148\u884c\u4e00\u6b65\uff0c%player% \u6162\u6162\u6765\u3002",
      "%player% \u7684\u56fe\u817e\u6210\u8272\u4e0d\u9519\uff0c\u53ef\u60dc\u53ea\u6709 %totems% \u4e2a\u3002",
      "\u591a\u6709\u5192\u72af\uff0c%player%\uff0c\u6539\u65e5\u5fc5\u5f53\u5949\u8fd8\u3002"
   );
   private static final List<String> classicalMessages = List.of(
      "%player% \u8005\uff0c\u4eca\u5df2\u4f0f\u8bdb\u3002",
      "\u6614\u6709 %player%\uff0c\u6301\u56fe\u817e %totems% \u679a\uff0c\u7ec8\u672a\u514d\u4e8e\u96be\u3002",
      "\u4e00\u6218\u529f\u6210\uff0c%player% \u5f52\u4e8e\u5c18\u571f\u3002",
      "%player% \u867d\u52c7\uff0c\u5948\u4f55\u5929\u4e0d\u5047\u5e74\u3002",
      "\u5251\u950b\u6240\u6307\uff0c%player% \u5e94\u58f0\u800c\u5012\u3002",
      "%player% \u7a7a\u6709 %totems% \u679a\u56fe\u817e\uff0c\u672a\u80fd\u7eed\u547d\u534a\u523b\u3002",
      "\u5175\u8d25\u5982\u5c71\u5012\uff0c%player% \u662f\u4e5f\u3002",
      "%player% \u4e4b\u540d\uff0c\u81ea\u6b64\u4e0d\u590d\u89c1\u4e8e\u6b64\u5730\u3002",
      "\u80dc\u8d1f\u5df2\u5206\uff0c%player% \u65e0\u987b\u591a\u8a00\u3002",
      "%player% \u529b\u7aed\uff0c\u56fe\u817e %totems% \u679a\u5c3d\u4ed8\u4e1c\u6d41\u3002",
      "\u5929\u65f6\u5730\u5229\u7686\u4e0d\u5728 %player%\uff0c\u60dc\u54c9\u3002",
      "%player% \u6b81\uff0c\u65e0\u4eba\u6536\u5c38\u3002",
      "\u6b64\u5f79 %player% \u6298\u635f\u56fe\u817e %totems% \u679a\uff0c\u53ef\u8c13\u60e8\u70c8\u3002",
      "%player% \u5df2\u77e3\uff0c\u6765\u8005\u72b9\u53ef\u8ffd\u3002",
      "\u87b3\u81c2\u5f53\u8f66\uff0c%player% \u4e0d\u81ea\u91cf\u4e5f\u3002"
   );
   private static final List<String> reportMessages = List.of(
      "\u3010\u6218\u62a5\u3011%player% \u9635\u4ea1\uff0c\u6d88\u8017\u56fe\u817e %totems% \u679a\u3002",
      "\u76ee\u6807 %player% \u5df2\u6e05\u9664\u3002",
      "%player% \u9000\u573a\u3002\u56fe\u817e\u7edf\u8ba1\uff1a%totems%\u3002",
      "\u3010\u5b9e\u51b5\u3011%player% \u4e8e\u4ea4\u6218\u4e2d\u5931\u53bb\u6218\u6597\u80fd\u529b\u3002",
      "\u672c\u573a %player% \u7d2f\u8ba1\u6d88\u8017\u56fe\u817e %totems% \u4e2a\uff0c\u4ecd\u672a\u80fd\u626d\u8f6c\u5c40\u52bf\u3002",
      "%player% \u51fa\u5c40\uff0c\u6218\u573a\u6001\u52bf\u65e0\u53d8\u5316\u3002",
      "\u3010\u901a\u62a5\u3011%player% \u5df2\u786e\u8ba4\u9635\u4ea1\u3002",
      "%player% \u7684\u9632\u7ebf\u5ba3\u544a\u5d29\u6e83\uff0c\u56fe\u817e\u4f59\u91cf\u5f52\u96f6\u3002",
      "\u4ea4\u6218\u7ed3\u675f\u3002%player%\uff1a\u8d25\u3002",
      "%player% \u5728 %totems% \u6b21\u7eed\u547d\u540e\u505c\u6b62\u62b5\u6297\u3002",
      "\u3010\u6570\u636e\u3011%player% \u5b58\u6d3b\u65f6\u957f\u4e0d\u8db3\u4ee5\u5b8c\u6210\u7edf\u8ba1\u3002",
      "%player% \u5df2\u4ece\u6218\u573a\u79fb\u9664\u3002",
      "\u672c\u6b21\u4ea4\u6218 %player% \u672a\u53d6\u5f97\u6709\u6548\u53cd\u51fb\u3002",
      "%player% \u9635\u4ea1\uff0c\u56fe\u817e\u6d88\u8017 %totems%\uff0c\u65e0\u540e\u7eed\u3002",
      "\u6218\u573a\u6e05\u70b9\u5b8c\u6bd5\uff0c%player% \u4e0d\u5728\u5217\u3002"
   );
   private static final List<String> systemMessages = List.of(
      "[SYSTEM] Target %player% eliminated. Totems: %totems%.",
      "[INFO] %player% has been removed from the session.",
      "[WARN] %player% \u7684\u8fde\u63a5\u8d28\u91cf\u4e0d\u8db3\u4ee5\u652f\u6491\u672c\u6b21\u6218\u6597\u3002",
      "[ERROR] %player% stopped responding after %totems% totem(s).",
      "[SYSTEM] Cleanup complete. Subject: %player%.",
      "[DEBUG] %player%.health = 0; totems_consumed = %totems%;",
      "[INFO] \u5df2\u56de\u6536 %player% \u7684 %totems% \u4e2a\u56fe\u817e\u8d44\u6e90\u3002",
      "[FATAL] %player% terminated unexpectedly.",
      "[SYSTEM] \u8fdb\u7a0b %player% \u5df2\u88ab\u7ec8\u6b62\uff0c\u9000\u51fa\u7801 %totems%\u3002",
      "[TRACE] %player% -> void",
      "[WARN] %player% \u5c1d\u8bd5\u7eed\u547d %totems% \u6b21\uff0c\u5168\u90e8\u5931\u8d25\u3002",
      "[SYSTEM] Session closed for %player%.",
      "[INFO] %player% \u5df2\u79fb\u51fa\u6d3b\u52a8\u5217\u8868\u3002",
      "[ERROR] Unable to revive %player%: totem pool exhausted (%totems%).",
      "[SYSTEM] %player% offline."
   );
   private static final List<String> officeMessages = List.of(
      "%player% \u7684\u7ee9\u6548\u8003\u6838\u672a\u901a\u8fc7\uff0c\u5df2\u529e\u7406\u79bb\u804c\u624b\u7eed\uff08\u6d88\u8017\u56fe\u817e %totems% \u4e2a\uff09\u3002",
      "\u606d\u559c %player% \u559c\u63d0\u6bd5\u4e1a\uff0cHR \u5df2\u6536\u56de %totems% \u4e2a\u56fe\u817e\u3002",
      "%player% \u540c\u5b66\uff0c\u4f60\u7684\u8bd5\u7528\u671f\u5230\u6b64\u7ed3\u675f\u3002",
      "%player% \u672a\u8fbe\u6210\u672c\u5b63\u5ea6 KPI\uff0c\u5df2\u4f18\u5316\u3002",
      "\u5173\u4e8e %player% \u7684\u8c03\u5c97\u901a\u77e5\uff1a\u5373\u65e5\u8d77\u8f6c\u5165\u5730\u9762\u90e8\u95e8\u3002",
      "%player% \u8fde\u7eed %totems% \u6b21\u7533\u8bf7\u52a0\u73ed\u7eed\u547d\uff0c\u5747\u672a\u83b7\u6279\u3002",
      "\u611f\u8c22 %player% \u4e3a\u56e2\u961f\u505a\u51fa\u7684 %totems% \u4e2a\u56fe\u817e\u7684\u8d21\u732e\u3002",
      "%player% \u7684\u5de5\u4f4d\u5df2\u6e05\u7a7a\uff0c\u8bf7\u52ff\u518d\u5237\u5361\u3002",
      "\u6839\u636e\u672b\u4f4d\u6dd8\u6c70\u5236\uff0c%player% \u672c\u8f6e\u51fa\u5c40\u3002",
      "%player% \u7684\u9879\u76ee\u5ba3\u544a\u5931\u8d25\uff0c\u590d\u76d8\u4f1a\u53d6\u6d88\u3002",
      "%player%\uff0c\u4f60\u7684 %totems% \u4e2a\u56fe\u817e\u9884\u7b97\u5df2\u5168\u90e8\u8d85\u652f\u3002",
      "%player% \u5df2\u5b8c\u6210\u4ea4\u63a5\uff0c\u795d\u524d\u7a0b\u4f3c\u9526\u3002",
      "\u5185\u90e8\u901a\u77e5\uff1a%player% \u56e0\u4e0d\u53ef\u6297\u529b\u505c\u6b62\u670d\u52a1\u3002",
      "%player% \u7684\u8f6c\u6b63\u7533\u8bf7\u88ab\u9a73\u56de\uff0c\u7406\u7531\uff1a\u8840\u91cf\u4e0d\u8db3\u3002",
      "%player% \u5df2\u5217\u5165\u4e0d\u518d\u5408\u4f5c\u540d\u5355\u3002"
   );
   private static final List<String> reviewMessages = List.of(
      "\u590d\u76d8\uff1a%player% \u5728 %totems% \u4e2a\u56fe\u817e\u540e\u5931\u5b88\uff0c\u5efa\u8bae\u52a0\u5f3a\u8865\u7ed9\u8282\u594f\u3002",
      "%player% \u7684\u95ee\u9898\u5728\u4e8e\u8d77\u624b\u4f4d\u7f6e\uff0c\u548c %totems% \u4e2a\u56fe\u817e\u65e0\u5173\u3002",
      "\u5efa\u8bae %player% \u4e0b\u6b21\u6ce8\u610f\u5f00\u5c40\u7684\u7ad9\u4f4d\u9009\u62e9\u3002",
      "%player% \u672c\u5c40\u7684\u56fe\u817e\u4f7f\u7528\u6548\u7387\u504f\u4f4e\uff08%totems% \u4e2a\uff09\u3002",
      "\u4ece\u6570\u636e\u770b\uff0c%player% \u7684\u5931\u8bef\u96c6\u4e2d\u5728\u4e2d\u6bb5\u3002",
      "%player%\uff0c\u4f60\u7684\u95ee\u9898\u4e0d\u662f\u64cd\u4f5c\uff0c\u662f\u51b3\u7b56\u3002",
      "\u5c0f\u7ed3\uff1a%player% \u5728\u52a3\u52bf\u4e0b\u672a\u53ca\u65f6\u8131\u79bb\uff0c\u5bfc\u81f4 %totems% \u4e2a\u56fe\u817e\u5168\u90e8\u6d6a\u8d39\u3002",
      "%player% \u9700\u8981\u52a0\u7ec3\u7684\u662f\u64a4\u9000\u65f6\u673a\uff0c\u4e0d\u662f\u5bf9\u62fc\u3002",
      "\u5ba2\u89c2\u8bb2\uff0c%player% \u6253\u5f97\u4e0d\u7b97\u5dee\uff0c\u53ea\u662f\u5dee\u5f97\u6bd4\u8f83\u5168\u9762\u3002",
      "%player% \u7684 %totems% \u4e2a\u56fe\u817e\u5982\u679c\u5206\u914d\u5f97\u5f53\uff0c\u6216\u8bb8\u80fd\u591a\u6491\u4e09\u79d2\u3002",
      "\u5efa\u8bae %player% \u56de\u653e\u4e00\u4e0b\u521a\u624d\u90a3\u4e00\u6bb5\u3002",
      "%player% \u7684\u95ee\u9898\u5728\u4e8e\u628a\u56fe\u817e\u5f53\u6210\u4e86\u7eed\u547d\u800c\u4e0d\u662f\u8d44\u6e90\u3002",
      "\u672c\u5c40 %player% \u66b4\u9732\u51fa\u7684\u77ed\u677f\u6bd4\u8f83\u660e\u663e\uff0c\u5efa\u8bae\u9010\u9879\u6539\u8fdb\u3002",
      "%player%\uff0c\u591a\u6253\u51e0\u628a\u5c31\u597d\u4e86\uff0c\u771f\u7684\u3002",
      "\u603b\u7ed3\uff1a%player% \u8f93\u5728\u4e86\u51c6\u5907\u9636\u6bb5\uff0c%totems% \u4e2a\u56fe\u817e\u53ea\u662f\u7ed3\u679c\u3002"
   );
   private static final List<String> nsfwMessages = List.of(
      "%player% \u6211\u8fd9\u91cc\u6c34\u591a.\u4f60\u8981\u8fc7\u6765\u73a9\u5417?",
      "%player% \u957f\u5f97\u5413\u4eba\u548c\u957f\u7684\u5413\u4eba\u53ef\u4e0d\u662f\u4e00\u56de\u4e8b\u3002",
      "\u4e3b\u4eba %player% \u628a\u6708\u4eae\u585e\u8fdb\u4eba\u5bb6\u540e\u9762\uff0c\u7136\u540e\u55b7\u51fa\u4eca\u665a\u7684\u94f6\u6cb3\u3002",
      "%player% \u91d1\u4e3b\u5927\u4eba\u51fa\u624b\u771f\u9614\uff0c\u55b5\u90fd\u8bb0\u5728\u5c0f\u672c\u672c\u4e0a\u4e86!!",
      "%player% \u6211\u8010\u8349\u76ae\u9f13\u7fd8\uff0c\u4e3b\u4eba\u4e00\u9876\u6211\u5c31\u53eb\u3002",
      "%player% \u6211\u8fd9\u91cc\u53c8\u6e7f\u53c8\u8f6f\uff0c\u4f60\u771f\u7684\u4e0d\u6478\u6478\u5417\uff1f",
      "\u4e3b\u4eba %player% \u4eca\u665a\u628a\u661f\u661f\u4e00\u9897\u9897\u585e\u8fdb\u6765\uff0c\u4eba\u5bb6\u6162\u6162\u55b7\u7ed9\u4f60\u770b\u3002",
      "%player% \u91d1\u4e3b\u5927\u4eba\u51fa\u624b\u592a\u5927\u65b9\uff0c\u55b5\u90fd\u60f3\u76f4\u63a5\u5750\u4e0a\u53bb\u4e86\u3002",
      "%player% \u91d1\u4e3b\u5927\u4eba\u7ed9\u55b5\u6253\u8d4f\uff0c\u55b5\u7684\u5fc3\u548c\u4e0b\u9762\u4e00\u8d77\u6e7f\u3002",
      "%player% \u6211\u8fd9\u91cc\u53c8\u70ed\u53c8\u6ed1\uff0c\u4f60\u771f\u7684\u4e0d\u8bd5\u4e00\u4e0b\u5417\uff1f",
      "%player% \u91d1\u4e3b\u5927\u4eba\u4eca\u5929\u6253\u8d4f\u5f97\u592a\u72e0\uff0c\u55b5\u90fd\u6709\u70b9\u7ad9\u4e0d\u7a33\u4e86\u3002",
      "%player% \u957f\u5f97\u5413\u4eba\u662f\u4f60\u7684\u672c\u4e8b\uff0c\u88ab\u5413\u5230\u662f\u6211\u7684\u95ee\u9898\u3002",
      "%player% \u957f\u5f97\u5413\u4eba\u662f\u4f60\u7684\u6b66\u5668\uff0c\u88ab\u5413\u5230\u662f\u6211\u7684\u5956\u52b1\u3002",
      "%player% \u91d1\u4e3b\u51fa\u624b\u4e00\u6b21\uff0c\u55b5\u5c31\u8bb0\u4f4f\u4e00\u8f88\u5b50\u3002",
      "%player% \u59d0\u59d0\u5df2\u7ecf\u6c34\u6f2b\u91d1\u5c71\uff0c\u5f1f\u5f1f\u5374\u8fd8\u5728\u5782\u5934\u4e27\u6c14\u3002",
      "%player% \u91d1\u4e3b\u5927\u4eba\u53c8\u6253\u8d4f\u4e86\uff0c\u55b5\u4eca\u665a\u4e00\u5b9a\u628a\u4f60\u5403\u5e72\u62b9\u51c0\u3002",
      "%player% \u91d1\u4e3b\u5927\u4eba\u51fa\u624b\u771f\u9614\uff0c\u55b5\u90fd\u8bb0\u5728\u5c0f\u672c\u672c\u4e0a\u4e86!!",
      "%player% \u91d1\u4e3b\u5927\u4eba\u53c8\u7ed9\u55b5\u6253\u4e86\u94b1\uff0c\u55b5\u4eca\u665a\u4e00\u5b9a\u597d\u597d\u62a5\u7b54!!",
      "%player% \u91d1\u4e3b\u5927\u4eba\u7ed9\u54b1\u55b5\u6253\u4e8620w!!"
   );
   private static final Map<AutoEZStyle, List<String>> mapValue = Map.of(
      AutoEZStyle.CATGIRL,
      catgirlMessages,
      AutoEZStyle.GENTLEMAN,
      gentlemanMessages,
      AutoEZStyle.CLASSICAL,
      classicalMessages,
      AutoEZStyle.REPORT,
      reportMessages,
      AutoEZStyle.SYSTEM,
      systemMessages,
      AutoEZStyle.OFFICE,
      officeMessages,
      AutoEZStyle.REVIEW,
      reviewMessages,
      AutoEZStyle.NSFW,
      nsfwMessages
   );
   private static final List<String> allStyleMessages = mapValue.values().stream().flatMap(Collection::stream).toList();
   public final Setting<AutoEZStyle> modeSetting = this.addEnum("Mode", AutoEZStyle.REPORT);
   public final Setting<String> messageSetting = this.addString("Message", "Ezzzz %player% \uff01");
   public final Setting<ChatScope> sendModeSetting = this.addEnum("SendMode", ChatScope.PUBLIC);
   public final Setting<Long> sendDelaySetting = this.addNumber("SendDelay", 1200L, 1000L, 5000L, 50L);
   public final Setting<Long> targetCooldownSetting = this.addNumber("TargetCooldown", 3000L, 0L, 30000L, 100L);
   public final Setting<Boolean> ignoreFriendsSetting = this.addBoolean("IgnoreFriends", true);
   public final Setting<Double> rangeSetting = this.addNumber("Range", 20.0, 0.0, 128.0, 1.0);
   public final Setting<Long> streakTimeoutSetting = this.addNumber("StreakTimeout", 15000L, 1000L, 120000L, 500L);
   public final Setting<Boolean> antiSpamSetting = this.addBoolean("AntiSpam", false, "Appends 4 random English letters to each AutoEZ message.");
   private final Map<java.util.UUID, Integer> totemPopCounts = new ConcurrentHashMap<>();
   private final Map<java.util.UUID, Long> deathNoticeCooldowns = new ConcurrentHashMap<>();
   private final Queue<String> queue = new ArrayDeque<>();
   private long timeValue;
   private int countValue;
   private long lastDeathNoticeTime;

   public AutoEZModule() {
      super("AutoEZ", "Announces kills in chat.", Category.MISC);
      this.messageSetting.setVisibility(this::isCustomMode);
   }

   @Override
   public void onEnable() {
      this.totemPopCounts.clear();
      this.deathNoticeCooldowns.clear();
      synchronized (this.queue) {
         this.queue.clear();
      }

      this.countValue = 0;
      this.lastDeathNoticeTime = 0L;
   }

   @Override
   public void onDisable() {
      this.onEnable();
   }

   @Subscribe
   public void onTotemPopEvent(TotemPopEvent totemPopEvent) {
      PlayerEntity player = totemPopEvent.getPlayer2();
      if (player != null && this.shouldTrackPlayer(player)) {
         this.totemPopCounts.merge(player.getUuid(), 1, Integer::sum);
      }
   }

   @Subscribe
   public void onPlayerDeathEvent(PlayerDeathEvent playerDeathEvent) {
      if (playerDeathEvent.getLivingEntity() instanceof PlayerEntity player && this.shouldTrackPlayer(player)) {
         UUID uuid = player.getUuid();
         long now = System.nanoTime() / 1000000L;
         Long value = (Long)this.deathNoticeCooldowns.get(uuid);
         if (value != null && now - value < (Long)this.targetCooldownSetting.getValue()) {
            return;
         }

         this.deathNoticeCooldowns.put(uuid, now);
         if (now - this.lastDeathNoticeTime > (Long)this.streakTimeoutSetting.getValue()) {
            this.countValue = 0;
         }

         this.countValue++;
         this.lastDeathNoticeTime = now;
         String text = this.formatEzMessage(player.getGameProfile().name(), this.totemPopCounts.getOrDefault(uuid, 0), this.countValue);
         this.totemPopCounts.remove(uuid);
         if (text != null && !text.isBlank()) {
            if (lalahack.LaLaHack.yegouListManager != null && lalahack.LaLaHack.yegouListManager.isYegou(player.getGameProfile().name())) {
               text = text + " \u51fb\u6740\u91ce\u72d7!!!!";
            }

            synchronized (this.queue) {
               this.queue.add(text);
               return;
            }
         }

         return;
      }
   }

   @Subscribe
   public void onTickEvent(ClientTickPostEvent now) {
      if (!isNotInGame() && mc.getNetworkHandler() != null) {
         long now2 = System.nanoTime() / 1000000L;
         if (now2 - this.timeValue >= (Long)this.sendDelaySetting.getValue()) {
            String text;
            synchronized (this.queue) {
               text = (String)this.queue.poll();
            }

            if (text != null) {
               this.timeValue = now2;
               String text2 = text.length() > 256 ? text.substring(0, 256) : text;
               if ((Boolean)this.antiSpamSetting.getValue()) {
                  text2 = text2 + " " + randomSuffix();
               }

               if (this.sendModeSetting.getValue() == ChatScope.PRIVATE) {
                  mc.getNetworkHandler().sendChatCommand("msg " + text2);
               } else {
                  mc.getNetworkHandler().sendChatMessage(text2);
               }
            }
         }
      }
   }

   private String formatEzMessage(String text, int index, int index2) {
      AutoEZStyle autoEZStyle = (AutoEZStyle)this.modeSetting.getValue();
      if (autoEZStyle == AutoEZStyle.CUSTOM) {
         return applyPlaceholders((String)this.messageSetting.getValue(), text, index);
      } else if (autoEZStyle == AutoEZStyle.COUNT) {
         return index2 <= listValue.size()
            ? String.format("@%s\uff0c%s!!\u4f60\u5df2\u88abLaLa\u5ba2\u6237\u7aef\u51fb\u6bd9\u3002", text, listValue.get(index2 - 1))
            : String.format("@%s\uff0c%d\u8fde\u6740!!\u4f60\u5df2\u88abLaLa\u5ba2\u6237\u7aef\u51fb\u6bd9\u3002", text, index2);
      } else {
         List list = autoEZStyle == AutoEZStyle.RANDOM ? allStyleMessages : (List)mapValue.get(autoEZStyle);
         return list != null && !list.isEmpty() ? applyPlaceholders((String)list.get(ThreadLocalRandom.current().nextInt(list.size())), text, index) : null;
      }
   }

   private static String applyPlaceholders(String text, String text2, int index) {
      return text == null ? null : text.replace("%player%", text2).replace("%totems%", Integer.toString(index));
   }

   private static String randomSuffix() {
      StringBuilder stringBuilder = new StringBuilder(4);

      for (int i = 0; i < 4; i++) {
         stringBuilder.append((char)(97 + ThreadLocalRandom.current().nextInt(26)));
      }

      return stringBuilder.toString();
   }

   private boolean shouldTrackPlayer(PlayerEntity player) {
      if (mc.player == null || player == mc.player) {
         return false;
      } else if ((Boolean)this.ignoreFriendsSetting.getValue() && lalahack.LaLaHack.friendManager != null && lalahack.LaLaHack.friendManager.isFriend(player)) {
         return false;
      } else {
         double value = (Double)this.rangeSetting.getValue();
         return value <= 0.0 || mc.player.squaredDistanceTo(player) <= MathHelper.square(value);
      }
   }

   private boolean isCustomMode(String text) {
      return this.modeSetting.getValue() == AutoEZStyle.CUSTOM;
   }
}
