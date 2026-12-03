package lalahack.mod.gui.render;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.block.Block;
import lalahack.mod.modules.client.MapDrawerModule;
import lalahack.mod.settings.enums.render.WhiteOrangeKind2;
import lalahack.util.domain.common.visual_state.LhDyeColor;
public class MapArtImage {
   private final int countValue;
   private final int height;
   private final List<MapPixel> listValue;
   private final List<MapPixel> visiblePixels;

   private MapArtImage(
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIl,
      int IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1I,
      List<MapPixel> IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1l,
      List<MapPixel> IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllll
   ) {
      this.countValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIl;
      this.height = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1I;
      this.listValue = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIll1l;
      this.visiblePixels = IIlIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllIlIIlIlIlIIllll;
   }

   public static MapArtImage loadFromPath(Path path, boolean flag) throws IOException {
      List<String> list = Files.readAllLines(path);
      if (list.size() >= 2 && "MAPDRAWER 1".equals(((String)list.get(0)).trim())) {
         String[] names = ((String)list.get(1)).trim().split("\\s+");
         if (names.length != 2) {
            throw new IOException("invalid dimensions");
         } else {
            int index = Integer.parseInt(names[0]);
            int index2 = Integer.parseInt(names[1]);
            if (index >= 1 && index2 >= 1 && index <= 2048 && index2 <= 2048 && (long)index * (long)index2 <= 4194304L && list.size() == index2 + 2) {
               double[][] value = new double[index2][index];
               double[][] value2 = new double[index2][index];
               double[][] value3 = new double[index2][index];
               boolean[][] value4 = new boolean[index2][index];

               for (int i = 0; i < index2; i++) {
                  String[] names2 = ((String)list.get(i + 2)).trim().split("\\s+");
                  if (names2.length != index) {
                     throw new IOException("invalid row");
                  }

                  for (int j = 0; j < index; j++) {
                     long time = Long.parseLong(names2[j], 16);
                     int index3 = (int)(time >>> 24 & 255L);
                     value[i][j] = (double)(time >>> 16 & 255L);
                     value2[i][j] = (double)(time >>> 8 & 255L);
                     value3[i][j] = (double)(time & 255L);
                     value4[i][j] = index3 >= 16;
                  }
               }

               Block[][] value5 = new Block[index2][index];
               double[][] value6 = MapDrawerModule.deepCopy(value);
               double[][] value7 = MapDrawerModule.deepCopy(value2);
               double[][] value8 = MapDrawerModule.deepCopy(value3);

               for (int k = 0; k < index2; k++) {
                  for (int l = 0; l < index; l++) {
                     if (value4[k][l]) {
                        double value9 = Math.max(0.0, Math.min(255.0, value6[k][l]));
                        double value10 = Math.max(0.0, Math.min(255.0, value7[k][l]));
                        double value11 = Math.max(0.0, Math.min(255.0, value8[k][l]));
                        int[] values = flag ? MapDrawerModule.rgbToHsv((int)value9, (int)value10, (int)value11) : new int[]{(int)value9, (int)value10, (int)value11};
                        WhiteOrangeKind2 whiteOrangeKind2 = MapDrawerModule.matchWhiteOrange((double)values[0], (double)values[1], (double)values[2]);
                        value5[k][l] = whiteOrangeKind2.woolBlock;
                        double value12 = value9 - (double)whiteOrangeKind2.countValue;
                        double value13 = value10 - (double)whiteOrangeKind2.green;
                        double value14 = value11 - (double)whiteOrangeKind2.blue;
                        MapDrawerModule.drawCircle(value6, value7, value8, l, k, index, index2, value12, value13, value14);
                     }
                  }
               }

               Block[][] value15 = new Block[index2][index];
               double[][] value16 = MapDrawerModule.deepCopy(value);
               double[][] value17 = MapDrawerModule.deepCopy(value2);
               double[][] value18 = MapDrawerModule.deepCopy(value3);

               for (int m = 0; m < index2; m++) {
                  for (int n = 0; n < index; n++) {
                     if (value4[m][n]) {
                        double value19 = Math.max(0.0, Math.min(255.0, value16[m][n]));
                        double value20 = Math.max(0.0, Math.min(255.0, value17[m][n]));
                        double value21 = Math.max(0.0, Math.min(255.0, value18[m][n]));
                        int[] values2 = flag ? MapDrawerModule.rgbToHsv((int)value19, (int)value20, (int)value21) : new int[]{(int)value19, (int)value20, (int)value21};
                        LhDyeColor lhDyeColor = MapDrawerModule.matchDyeColor((double)values2[0], (double)values2[1], (double)values2[2]);
                        value15[m][n] = lhDyeColor.terracottaBlock;
                        double value22 = value19 - (double)lhDyeColor.countValue;
                        double value23 = value20 - (double)lhDyeColor.greenChannel;
                        double value24 = value21 - (double)lhDyeColor.blueChannel;
                        MapDrawerModule.drawCircle(value16, value17, value18, n, m, index, index2, value22, value23, value24);
                     }
                  }
               }

               ArrayList<MapPixel> list2 = new ArrayList<>(index * index2);

               for (int loop = 0; loop < index2; loop++) {
                  for (int loop2 = 0; loop2 < index; loop2++) {
                     list2.add(
                        new MapPixel(
                           loop2,
                           loop,
                           (int)value[loop][loop2],
                           (int)value2[loop][loop2],
                           (int)value3[loop][loop2],
                           value4[loop][loop2],
                           value5[loop][loop2],
                           value15[loop][loop2]
                        )
                     );
                  }
               }

               List<MapPixel> list3 = list2.stream()
                  .filter(MapPixel::isFlagValue)
                  .sorted(Comparator.comparingInt(MapPixel::getCountValue2).thenComparingInt(MapPixel::getCountValue))
                  .toList();
               return new MapArtImage(index, index2, list2, list3);
            } else {
               throw new IOException("invalid dimensions");
            }
         }
      } else {
         throw new IOException("invalid header");
      }
   }

   public int getCountValue() {
      return this.countValue;
   }

   public int getCountValue2() {
      return this.height;
   }

   public List<MapPixel> getListValue() {
      return this.listValue;
   }

   public List<MapPixel> getListValue2() {
      return this.visiblePixels;
   }
}
