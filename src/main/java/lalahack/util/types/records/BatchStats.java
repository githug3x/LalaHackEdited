package lalahack.util.types.records;

public final class BatchStats {
   private int countValue;
   private int imageCount;
   private int quadCount;
   private int vertexCount;
   private int indexCount;
   private int textureCount;
   private int drawCallCount;

   public void reset() {
      this.countValue = 0;
      this.imageCount = 0;
      this.quadCount = 0;
      this.vertexCount = 0;
      this.indexCount = 0;
      this.textureCount = 0;
      this.drawCallCount = 0;
   }

   public void addGlyph() {
      this.countValue++;
   }

   public void addImage() {
      this.imageCount++;
   }

   public void addQuad() {
      this.quadCount++;
      this.vertexCount += 4;
      this.indexCount += 6;
   }

   public void addTextureAndDrawCall() {
      this.textureCount++;
      this.drawCallCount++;
   }

   public void copyFrom(BatchStats batchStats) {
      this.countValue = batchStats.countValue;
      this.imageCount = batchStats.imageCount;
      this.quadCount = batchStats.quadCount;
      this.vertexCount = batchStats.vertexCount;
      this.indexCount = batchStats.indexCount;
      this.textureCount = batchStats.textureCount;
      this.drawCallCount = batchStats.drawCallCount;
   }

   public int getCountValue() {
      return this.countValue;
   }

   public int getCountValue2() {
      return this.imageCount;
   }

   public int getCountValue3() {
      return this.quadCount;
   }

   public int getCountValue4() {
      return this.vertexCount;
   }

   public int getCountValue5() {
      return this.indexCount;
   }

   public int getCountValue6() {
      return this.textureCount;
   }

   public int getCountValue7() {
      return this.drawCallCount;
   }

   @Override
   public String toString() {
      return "BatchStats{glyphs="
         + this.countValue
         + ", images="
         + this.imageCount
         + ", quads="
         + this.quadCount
         + ", vertices="
         + this.vertexCount
         + ", indices="
         + this.indexCount
         + ", textures="
         + this.textureCount
         + ", drawCalls="
         + this.drawCallCount
         + "}";
   }
}
