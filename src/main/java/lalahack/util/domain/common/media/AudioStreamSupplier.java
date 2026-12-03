package lalahack.util.domain.common.media;

import java.io.InputStream;

@FunctionalInterface
public interface AudioStreamSupplier {
   InputStream openStream() throws Exception;
}
