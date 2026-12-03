package lalahack.mod.gui.media;

import java.io.InputStream;
import java.nio.Buffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import javazoom.jl.decoder.Bitstream;
import javazoom.jl.decoder.BitstreamException;
import javazoom.jl.decoder.Decoder;
import javazoom.jl.decoder.DecoderException;
import javazoom.jl.decoder.Header;
import javazoom.jl.decoder.JavaLayerException;
import javazoom.jl.decoder.SampleBuffer;
import org.lwjgl.BufferUtils;
import org.lwjgl.openal.AL10;

public final class OpenAlMp3Player {
   private final Decoder mp3Decoder = new Decoder();
   private final Bitstream bitstream;
   private IntBuffer intBuffer;
   private IntBuffer bufferName;
   private float amount = 1.0F;
   private volatile boolean flagValue;

   public OpenAlMp3Player(InputStream stream) {
      this.bitstream = new Bitstream(stream);
   }

   public void initSource(boolean flag) throws JavaLayerException {
      this.intBuffer = BufferUtils.createIntBuffer(1);
      AL10.alGenSources(this.intBuffer);
      this.alGetError();
      AL10.alSourcei(this.intBuffer.get(0), 4103, 0);
      AL10.alSourcef(this.intBuffer.get(0), 4099, 1.0F);
      this.applyGain(flag ? 0.0F : 1.0F);
      this.alGetError();
      this.flagValue = true;
      long now = System.currentTimeMillis();

      while (this.flagValue) {
         if (flag) {
            float now2 = Math.min(1.0F, (float)(System.currentTimeMillis() - now) / 1200.0F);
            this.applyGain(now2);
            if (now2 >= 1.0F) {
            }
         }

         try {
            if (!this.decodeNextFrame()) {
               break;
            }
         } catch (JavaLayerException javaLayerException) {
            this.release();
            throw javaLayerException;
         }
      }

      this.release();
   }

   public void stop() {
      this.flagValue = false;
      if (this.intBuffer != null) {
         try {
            AL10.alSourceStop(this.intBuffer.get(0));
            this.alGetError();
         } catch (Throwable cause) {
         }
      }
   }

   public boolean isFlagValue() {
      return this.flagValue;
   }

   public void setVolume(float value) {
      this.amount = Math.max(0.0F, Math.min(1.0F, value));
      if (this.intBuffer != null) {
         this.applyGain(1.0F);
      }
   }

   private boolean decodeNextFrame() throws BitstreamException, DecoderException {

      Header header;
      try {
         header = this.bitstream.readFrame();
      } catch (BitstreamException bitstreamException) {
         if (bitstreamException.getErrorCode() != 258 && bitstreamException.getErrorCode() != 259 && bitstreamException.getErrorCode() != 260) {
            throw bitstreamException;
         }

         return false;
      }

      if (header == null) {
         return false;
      } else {
         SampleBuffer sampleBuffer = (SampleBuffer)this.mp3Decoder.decodeFrame(header, this.bitstream);
         short[] value = sampleBuffer.getBuffer();
         if (this.bufferName == null) {
            this.bufferName = BufferUtils.createIntBuffer(1);
         } else {
            int index = AL10.alGetSourcei(this.intBuffer.get(0), 4118);
            this.alGetError();

            while (index-- > 0) {
               AL10.alSourceUnqueueBuffers(this.intBuffer.get(0), this.bufferName);
            }
         }

         AL10.alGenBuffers(this.bufferName);
         ShortBuffer shortBuffer = BufferUtils.createShortBuffer(sampleBuffer.getBufferLength()).put(value, 0, sampleBuffer.getBufferLength());
         ShortBuffer shortBuffer2 = (ShortBuffer)((Buffer)shortBuffer).flip();
         int index2 = sampleBuffer.getChannelCount() > 1 ? 4355 : 4353;
         AL10.alBufferData(this.bufferName.get(0), index2, shortBuffer2, sampleBuffer.getSampleFrequency());
         AL10.alSourceQueueBuffers(this.intBuffer.get(0), this.bufferName);
         this.alGetError();
         int index3 = AL10.alGetSourcei(this.intBuffer.get(0), 4112);
         if (this.flagValue && index3 != 4114) {
            AL10.alSourcePlay(this.intBuffer.get(0));
         }

         this.alGetError();
         this.bitstream.closeFrame();
         return true;
      }
   }

   private void applyGain(float value) {
      if (this.intBuffer != null) {
         float value2 = Math.max(0.0F, Math.min(1.0F, value));
         float value3 = (float)((Math.exp((double)(value2 * this.amount)) - 1.0) / 1.718281828459045);
         AL10.alSourcef(this.intBuffer.get(0), 4106, value3);
      }
   }

   private void alGetError() {
      AL10.alGetError();
   }

   public void release() {

      try {
         if (this.intBuffer != null) {
            AL10.alSourceStop(this.intBuffer.get(0));
            AL10.alDeleteSources(this.intBuffer);
            this.intBuffer = null;
         }

         if (this.bufferName != null) {
            AL10.alDeleteBuffers(this.bufferName);
            this.bufferName = null;
         }
      } catch (Throwable cause) {
      }

      try {
         this.bitstream.close();
      } catch (Throwable caught) {
      }
   }
}
