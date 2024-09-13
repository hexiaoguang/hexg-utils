package MarkSample;

import hexg.utils.db.ext.Marked;
import hexg.utils.db.mapper.ColumnMapper;
import hexg.utils.db.mapper.TableMapper;
import hexg.utils.servlet.mapper.BeanServlet;
import hexg.utils.servlet.mapper.BeanServletAction;
import hexg.utils.servlet.mapper.ServletParamMapper;

import java.util.Arrays;

@TableMapper(table = "testtable_marked")
@BeanServlet(path = "/sample", accept = {BeanServletAction.Add, BeanServletAction.Del, BeanServletAction.Get, BeanServletAction.List})
public class SampleBeanMark extends Marked {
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
    @ColumnMapper(key = "附件", column = "remark", updateAble = false)
    @ServletParamMapper(param = "remark")
    byte[] remark;

    public SampleBeanMark() {
    }

    public SampleBeanMark(String mark, String site) {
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

    public byte[] getRemark() {
        return remark;
    }

    public void setRemark(byte[] remark) {
        this.remark = remark;
    }

    @Override
    public String toString() {
        return "SampleBeanMark{" +
                "id=" + id +
                ", mark='" + mark + '\'' +
                ", site='" + site + '\'' +
                ", remark=" + Arrays.toString(remark) +
                ", status=" + status +
                ", seq=" + seq +
                ", time=" + super.time +
                '}';
    }
}
