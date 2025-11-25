package test;

import hexg.utils.db.mapper.ColumnMapper;
import hexg.utils.db.mapper.TableMapper;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 * @author hxg
 */
@TableMapper(table = "testtable")
public class TestBean {

    @ColumnMapper(key = "ID", isId = true, column = "ID")
    long id;
    @ColumnMapper(key = "编码", column = "code")
    String mark;
    @ColumnMapper(key = "网站", column = "site")
    String site;
    @ColumnMapper(key = "附件", column = "remark", updateAble = false)
    byte[] remark;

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

}
