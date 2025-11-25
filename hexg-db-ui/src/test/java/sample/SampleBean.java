/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package sample;

import hexg.project.ui.BeanUIMetaData;
import hexg.utils.db.mapper.ColumnMapper;
import hexg.utils.db.mapper.TableMapper;

/**
 * @author hxg
 */
@TableMapper(table = "test_table_4_ui")
public class SampleBean {

    @BeanUIMetaData(name = "ID", display = false, editable = false, seq = 1)
    @ColumnMapper(key = "id", column = "id", isId = true)
    long id;
    @BeanUIMetaData(name = "名称", display = true, editable = true, isWeb = false, seq = 2)
    @ColumnMapper(key = "name", column = "name")
    String name;
    @BeanUIMetaData(name = "编号", display = true, editable = false, isWeb = false, seq = 3)
    @ColumnMapper(key = "nbr", column = "nbr")
    long nbr;
    String content;
    boolean state;
    byte[] remark;
    @BeanUIMetaData(name = "父编号", display = true, editable = false, isWeb = false, seq = 4)
    @ColumnMapper(key = "pnbr", column = "pnbr")
    long pnbr;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getNbr() {
        return nbr;
    }

    public void setNbr(long nbr) {
        this.nbr = nbr;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public boolean getState() {
        return state;
    }

    public void setState(boolean state) {
        this.state = state;
    }

    public byte[] getRemark() {
        return remark;
    }

    public void setRemark(byte[] remark) {
        this.remark = remark;
    }

    public long getPnbr() {
        return pnbr;
    }

    public void setPnbr(long pnbr) {
        this.pnbr = pnbr;
    }

    @Override
    public String toString() {
        return "SampleBean{" + "name=" + name + ", nbr=" + nbr + '}';
    }

}
