package hexg.utils.db.ext;

public enum Status {

    A("Active", "有效"), D("Disuse", "无效");

    Status(String name, String chsname) {
        this.name = name;
        this.chsname = chsname;
    }

    String name;
    String chsname;
}
