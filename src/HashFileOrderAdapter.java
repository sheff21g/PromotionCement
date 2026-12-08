import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class HashFileOrderAdapter implements OrderSource {
    private final Path filePath;
    private final DelimitedFileReader reader;

    public HashFileOrderAdapter(Path filePath) {
        this.filePath = filePath;
        this.reader = new DelimitedFileReader();
    }

    @Override
    public List<Order> getOrders() throws IOException {
        return reader.parse(filePath, "#");
    }
}
