package hexg.utils.db.ext;

import hexg.utils.db.mapper.ColumnMapper;

import java.util.Date;

public class Marked {

    @ColumnMapper(column = "status")
    protected String status = Status.A.name();  //只有两个值的可选，Active或者Disuse

    @ColumnMapper(column = "seq")
    protected int seq = 1;

    @ColumnMapper(column = "status_time")
    protected Date time = new Date();

}
