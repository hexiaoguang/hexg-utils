package hexg.utils.db.mapper;

import java.util.List;

public interface IdFactory {

    public String getId();

    public List<String> getIds(int count) throws IdOverflowException;

}
