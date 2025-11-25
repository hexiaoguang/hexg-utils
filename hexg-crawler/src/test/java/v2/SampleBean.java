package v2;

import hexg.utils.db.mapper.ColumnMapper;
import hexg.utils.db.mapper.TableMapper;
import hexg.utils.db.mapper.file.FileAttr;
import hexg.utils.db.mapper.file.FileData;
import hexg.utils.servlet.mapper.BeanServlet;
import hexg.utils.servlet.mapper.BeanServletAction;
import hexg.utils.servlet.mapper.ServletParamMapper;
import anno.Pair;
import anno.Request;
import anno.Response;
import anno.SiteMapper;
import request.RequestMethod;


@TableMapper(table = "testtable")
@BeanServlet(path = "sample", accept = {BeanServletAction.Add, BeanServletAction.Del, BeanServletAction.Get, BeanServletAction.List, BeanServletAction.Upfile, BeanServletAction.Downfile})
@SiteMapper(
        pair = @Pair(
                request = @Request
                        (url="",headers={},method = RequestMethod.Get,body=""
                ),response = {
                        @Response(
        )
        })
)
public class SampleBean {
    @ColumnMapper(key = "ID", isId = true, column = "ID")
    @ServletParamMapper(param = "id")
    long id;
    @ColumnMapper(key = "code", chsname = "编码", column = "code")
    @ServletParamMapper(param = "code")
    String mark;
    @ColumnMapper(key = "site", chsname = "网站", column = "site")
    @ServletParamMapper(param = "site")
    String site;
    //鉴于对Blob的处理目前还不明确和完善，暂时不考虑
    @ColumnMapper(key = "附件", column = "file", isLazy = true, updateAble = true)
    @FileData(attr = FileAttr.Content)
    byte[] file;
    @ColumnMapper(key = "附件名", column = "file_name", updateAble = true)
    @FileData(attr = FileAttr.Name)
    @ServletParamMapper(param = "filename")
    String fileName;
    @ColumnMapper(key = "附件类型", column = "file_type", updateAble = true)
    @FileData(attr = FileAttr.Type)
    String filetype;

    public SampleBean() {
    }

    public SampleBean(String mark, String site) {
        id = System.nanoTime();
        this.mark = mark;
        this.site = site;
        //this.remark = remark;
    }

    public long getId() {
        return id;
    }

    public String getMark() {
        return mark == null ? "" : mark;
    }

    public String getSite() {
        return site == null ? "" : site;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setMark(String mark) {
        this.mark = mark;
    }

    public void setSite(String site) {
        this.site = site;
    }


    @Override
    public String toString() {
        return "SampleBean{" +
                "id=" + id +
                ", mark='" + mark + '\'' +
                ", site='" + site + '\'' +
                '}';
    }
}
