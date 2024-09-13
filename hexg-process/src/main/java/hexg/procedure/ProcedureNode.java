/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package hexg.procedure;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;
//import java.util.UUID;

/**
 * @author hxg 工作程序节点，工作程序（固定化的流程）的节点，并非执行流程（Process）的节点
 * 仅仅用于描叙工作程序，不进行执行，可执行的流程是实例化的程序
 */
public class ProcedureNode implements Comparable<ProcedureNode> {

    final String id;
    final String branch_id;
    int seq; //seq 序号，用于进行在分支上排序
    String name;
    //final InPort from;
    int idxOfBranch;
    final List<ProcedureNode> to = new ArrayList<>();
    ProcedureNode back = null;
    //指定映射的子流程，具体流程在实例化时再处理流
    Procedure mapper;

    protected ProcedureNode(String branchId, String id, String name) {
        this.branch_id = branchId;
        this.id = id;
        this.name = name;
    }

    //    protected ProcedureNode(String name) {
//        this.id = UUID.randomUUID().toString();
//        this.name = name;
//    }
    public int getIdxOfBranch() {
        return idxOfBranch;
    }

    public void setIdxOfBranch(int idxOfBranch) {
        this.idxOfBranch = idxOfBranch;
    }

    public int getSeq() {
        return seq;
    }

    public void setSeq(int seq) {
        this.seq = seq;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Procedure getMapper() {
        return mapper;
    }

    public void setMapper(Procedure mapper) {
        this.mapper = mapper;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<ProcedureNode> getTo() {
        return to;
    }

    public ProcedureNode getBack() {
        return back;
    }

    public void to(ProcedureNode node) {
        to.add(node);
    }

    public void back(ProcedureNode node) {
        back = node;
    }

    //    public String toJson() throws JsonProcessingException {
//        ObjectMapper objectMapper = new ObjectMapper();
//        String json = objectMapper.writeValueAsString(this);
//        //System.out.println(teststringstu);
//        return json;
//    }
    public JsonElement toJson() {
        JsonObject ele = new JsonObject();
        JsonObject jnode = new JsonObject();
        jnode.addProperty("id", id);
        jnode.addProperty("name", name);
        jnode.addProperty("idxOfBranch", idxOfBranch);
        //if (!to.isEmpty()) {
        JsonArray array = new JsonArray();
        jnode.add("to", array);
        for (ProcedureNode node : to) {
            JsonObject tonode = new JsonObject();
            tonode.addProperty("node", node.getId());
            array.add(tonode);
        }
        //}
        if (back != null) {
            jnode.addProperty("back", back.getId());
        } else {
            jnode.add("back", new JsonNull());
        }
        ele.add("node", jnode);
        return ele;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("id=").append(id).append(";");
        sb.append("name=").append(name).append(";");
        sb.append("to:{");
        for (ProcedureNode node : to) {
            sb.append(node.toString());
        }
        sb.append("}");
        if (back != null) {
            sb.append("back:{").append(back.toString());
            sb.append("}");
        }
        //.append(name).append(";");
        return sb.toString();
    }

    @Override
    public int compareTo(ProcedureNode o) {
        return seq - o.seq;
    }

}
