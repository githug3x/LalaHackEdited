package lalahack.mod.gui.media;

import java.io.InputStream;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;
import javax.sound.sampled.DataLine.Info;
import javax.sound.sampled.FloatControl.Type;
import javazoom.jl.decoder.Bitstream;
import javazoom.jl.decoder.BitstreamException;
import javazoom.jl.decoder.Decoder;
import javazoom.jl.decoder.DecoderException;
import javazoom.jl.decoder.Header;
import javazoom.jl.decoder.SampleBuffer;

public final class Mp3StreamPlayer {
   private final Decoder mp3Decoder = new Decoder();
   private final Bitstream bitstream;
   private volatile boolean flagValue;
   private volatile float amount = 0.8F;
   private final long timeValue;
   private volatile long positionMillis;
   private SourceDataLine sourceDataLine;
   private FloatControl floatControl;

   public Mp3StreamPlayer(InputStream stream) {
      this(stream, 0L);
   }

   public Mp3StreamPlayer(InputStream stream, long time) {
      this.bitstream = new Bitstream(stream);
      this.timeValue = Math.max(0L, time);
   }

   public void setVolume(float value) {
      this.amount = Math.max(0.0F, Math.min(1.0F, value));
      this.applyVolumeToLine();
   }

   public void pause() {
      this.flagValue = false;

      try {
         if (this.sourceDataLine != null) {
            this.sourceDataLine.stop();
         }
      } catch (Throwable cause) {
      }
   }

   public long getTimeValue2() {
      return this.positionMillis;
   }

   public void playStream() throws Exception {
      this.flagValue = true;
      byte[] data = new byte[4608];
      long time = 0L;

      while (this.flagValue) {
         Header header;
         try {
            header = this.bitstream.readFrame();
         } catch (BitstreamException bitstreamException) {
            break;
         }

         if (header == null) {
            break;
         }

         SampleBuffer sampleBuffer;
         try {
            sampleBuffer = (SampleBuffer)this.mp3Decoder.decodeFrame(header, this.bitstream);
         } catch (DecoderException decoderException) {
            break;
         }

         long time2 = Math.max(1L, (long)header.ms_per_frame());
         if (time + time2 < this.timeValue) {
            time += time2;
            this.positionMillis = time;
            this.bitstream.closeFrame();
         } else {
            if (this.sourceDataLine == null) {
               this.openSourceDataLine(sampleBuffer.getSampleFrequency(), sampleBuffer.getChannelCount());
               this.applyVolumeToLine();
            }

            short[] value = sampleBuffer.getBuffer();
            int index = sampleBuffer.getBufferLength();
            int index2 = index * 2;
            if (data.length < index2) {
               data = new byte[Math.max(index2, data.length * 2)];
            }

            int count = 0;

            for (int i = 0; i < index; i++) {
               short value2 = value[i];
               data[count++] = (byte)(value2 & 255);
               data[count++] = (byte)(value2 >> 8 & 0xFF);
            }

            this.sourceDataLine.write(data, 0, index2);
            time += time2;
            this.positionMillis = time;
            this.bitstream.closeFrame();
         }
      }

      this.stopAndClose();
   }

   private void openSourceDataLine(int index, int index2) throws LineUnavailableException {
      AudioFormat audioFormat = new AudioFormat((float)index, 16, index2, true, false);
      Info info = new Info(SourceDataLine.class, audioFormat);
      this.sourceDataLine = (SourceDataLine)AudioSystem.getLine(info);
      this.sourceDataLine.open(audioFormat, index);
      this.sourceDataLine.start();
      if (this.sourceDataLine.isControlSupported(Type.MASTER_GAIN)) {
         this.floatControl = (FloatControl)this.sourceDataLine.getControl(Type.MASTER_GAIN);
      }
   }

   private void applyVolumeToLine() {
      if (this.floatControl != null) {
         float value = Math.max(1.0E-4F, this.amount);
         float value2 = (float)(20.0 * Math.log10((double)value));
         value2 = Math.max(this.floatControl.getMinimum(), Math.min(this.floatControl.getMaximum(), value2));

         try {
            this.floatControl.setValue(value2);
         } catch (Throwable cause) {
         }
      }
   }

   public void stopAndClose() {

      try {
         this.bitstream.close();
      } catch (Throwable cause) {
      }

      try {
         if (this.sourceDataLine != null) {
            this.sourceDataLine.drain();
            this.sourceDataLine.stop();
            this.sourceDataLine.close();
         }
      } catch (Throwable caught) {
      }

      this.sourceDataLine = null;
      this.floatControl = null;
      this.flagValue = false;
   }
}
