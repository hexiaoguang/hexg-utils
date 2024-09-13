/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hexg.procedure;

import com.google.gson.JsonObject;
import hexg.procedure.echart.ProcedureChart;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;

/**
 * @author hxg 流程程序，一个
 */
public class Procedure {

    private static final Logger logger = Logger.getLogger(Procedure.class.getName());

    String id;
    String name;
    final ProcedureBranch trunk;  //trunk主干，主干不放入分支Map进行管理；
    ProcedureNode beginNode;  //主干的BeginNode
    ProcedureNode endNode;
    private AtomicInteger branchSeq = new AtomicInteger();
    private AtomicInteger NodeSeq = new AtomicInteger();

    /**
     * 创建初始化流程
     *
     * @param id
     * @param procname
     * @param names
     */
    public Procedure(String id, String procname, String... names) {
        this.id = id;
        this.name = procname;
        String trunk_id = String.format("%05d", branchSeq.getAndIncrement());
        beginNode = new ProcedureNode(trunk_id, String.format("%06d", NodeSeq.getAndIncrement()), procname + "-trunk-begin");
        endNode = new ProcedureNode(trunk_id, String.format("%06d", NodeSeq.getAndIncrement()), procname + "-trunk-end");
        trunk = new ProcedureBranch(this, beginNode, endNode, names);
        //createTrunk(names);
    }

    String getBranchSeq() {
        return String.format("%05d", branchSeq.getAndIncrement());
        //return branchSeq;
    }

    String getNodeSeq() {
        return String.format("%06d", NodeSeq.getAndIncrement());
        //return NodeSeq;
    }


    public ProcedureBranch getTrunk() {
        return trunk;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String toJson() {
        //JsonObject ele = new JsonObject();
        JsonObject jnode = new JsonObject();
        jnode.addProperty("id", id);
        jnode.addProperty("name", name);
        jnode.add("trunk", trunk.toJson());
        //ele.add("trunk", trunk.toJson());
        return jnode.toString();
    }

    @Override
    public String toString() {
//        //首先描叙主干
//        StringBuilder sb=new StringBuilder();
//        sb.append("trunk:{").append(trunk.toString()).append("}");
//        
//        //然后描叙分支
//        return sb.toString();
        return toJson();
    }

    public List<ProcedureBranch> getAllBranchs() {
        List<ProcedureBranch> list = new ArrayList<>();
        list.add(trunk);
        list.addAll(trunk.getAllSubBranch());
        return list;
    }

    /**
     * 在一个流程中，不同的Node的名字不能一样。
     *
     * @param name
     * @return
     */
    public ProcedureNode getNode(String name) {
        return null;
    }

    public static void main(String[] args) {
        Procedure proc = new Procedure(UUID.randomUUID().toString(), "主流程", "主节点1", "主节点2", "主节点3", "主节点4", "主节点5");
//        System.out.println(proc.toString());
        ProcedureBranch trunk = proc.getTrunk();

        trunk.addSubBranch(trunk.nodemp.get("主节点1"), trunk.nodemp.get("主节点3"), "子节点1", "子节点2");
        trunk.addSubBranch(trunk.nodemp.get("主节点1"), trunk.nodemp.get("主节点4"), "子节点21", "子节点22");
        trunk.insertAfterNode("主节点2", "新主节点（插入）");
        //System.out.println(trunk.branchs);
        System.out.println(proc.toString());
        System.out.println("----------------");
        ProcedureChart chart = new ProcedureChart(proc);
        System.out.println(chart.toEchartJson());
    }

}
