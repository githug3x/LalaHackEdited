package lalahack.util.types.collections;

public class IntList {
   public int[] intArray = new int[16];
   public int countValue;

   public IntList() {
   }

   public void add(int index) {
      if (this.countValue == this.intArray.length) {
         int[] values = new int[this.intArray.length * 2];
         System.arraycopy(this.intArray, 0, values, 0, this.intArray.length);
         this.intArray = values;
      }

      this.intArray[this.countValue++] = index;
   }
}
