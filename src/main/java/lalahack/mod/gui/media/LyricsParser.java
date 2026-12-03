package lalahack.mod.gui.media;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lalahack.mod.gui.support.LyricLine;

public final class LyricsParser {
   private static final Pattern constantValue = Pattern.compile("\\[(\\d{1,2}):(\\d{2})(?:\\.(\\d{1,3}))?]");

   private LyricsParser() {
   }

   public static List<LyricLine> parseLyrics(String text) {
      if (text != null && !text.isBlank()) {
         ArrayList<LyricLine> list = new ArrayList<>();
         String[] names = text.split("\\r?\\n");

         for (String text5 : names) {
            if (text5 != null) {
               String text2 = text5.trim();
               if (!text2.isEmpty()) {
                  Matcher matcher = constantValue.matcher(text2);
                  int count = 0;
                  ArrayList<Long> list2 = new ArrayList<>();

                  while (matcher.find()) {
                     count = matcher.end();
                     int index = Integer.parseInt(matcher.group(1));
                     int index2 = Integer.parseInt(matcher.group(2));
                     String text3 = matcher.group(3);
                     int count2 = 0;
                     if (text3 != null && !text3.isEmpty()) {
                        if (text3.length() == 1) {
                           count2 = Integer.parseInt(text3) * 100;
                        } else if (text3.length() == 2) {
                           count2 = Integer.parseInt(text3) * 10;
                        } else {
                           count2 = Integer.parseInt(text3.substring(0, 3));
                        }
                     }

                     list2.add((long)index * 60000L + (long)index2 * 1000L + (long)count2);
                  }

                  if (!list2.isEmpty()) {
                     String text4 = count < text2.length() ? text2.substring(count).trim() : "";
                     if (text4.isEmpty()) {
                        text4 = " ";
                     }

                     for (Long value : list2) {
                        list.add(new LyricLine(value, text4));
                     }
                  }
               }
            }
         }

         list.sort(Comparator.comparingLong(LyricLine::getTimeValue));
         return list;
      } else {
         return List.of();
      }
   }

   public static int findLineIndex(List list, long time) {
      if (list != null && !list.isEmpty()) {
         int count = 0;
         int size = list.size() - 1;
         int count2 = -1;

         while (count <= size) {
            int index = count + size >>> 1;
            long time2 = ((LyricLine)list.get(index)).getTimeValue();
            if (time2 <= time) {
               count2 = index;
               count = index + 1;
            } else {
               size = index - 1;
            }
         }

         return count2;
      } else {
         return -1;
      }
   }
}
