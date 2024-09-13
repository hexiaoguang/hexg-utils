/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hexg.procedure;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 一条流程支线，这个是明确的起止节点，单向单路的串行流程线。 在这个模式下，
 *
 * @author hxg
 */
public class ProcedureBranch {

    private static final Logger logger = Logger.getLogger(ProcedureBranch.class.getName());

    String id;
    //Procedure proc;
    ProcedureNode beginNode;
    ProcedureNode endNode;
    Procedure proc;
    //仅保存本流程线内的Node，不包括起始和终止Node
    //NodeMap必须
    Map<String, ProcedureNode> nodemp = new LinkedHashMap<>();
    //List<ProcedureNode> nodes = new ArrayList<>();

    //子支线列表
    Map<ProcedureNode, Map<String, ProcedureBranch>> branchs = new LinkedHashMap<>();

    /**
     * 创建初始化流程枝，
     *
     * @param proc
     * @param begin
     * @param end
     * @param names
     */
    protected ProcedureBranch(Procedure proc, ProcedureNode begin, ProcedureNode end, String... names) {
        this.proc = proc;
        this.id = proc.getBranchSeq();
        //this.proc = proc;
        //createTrunk(names);
        beginNode = begin;
        endNode = end;
        ProcedureNode prev = begin;
        for (int i = 0; i < names.length; i++) {
            var node = new ProcedureNode(this.id, proc.getNodeSeq(), names[i]);
            node.setSeq((i + 1) * 100);
            nodemp.put(names[i], node);
            //nodes.add(node);
            //if (i == 0) {
            //beginNode.to(node);
            //} else {
            prev.to(node);
            prev = node;
            //nodes.get(i - 1).to(node);
            if (i == names.length - 1) {
                node.to(endNode);
            }
        }
    }

//    protected ProcedureBranch(ProcedureNode begin, ProcedureNode end, String... names) {
//        this(UUID.randomUUID().toString(), begin, end, names);
//    }

    protected void addSubBranch(ProcedureNode begin, ProcedureNode end, String... names) {
        if (!nodemp.containsValue(begin)) {
            logger.log(Level.WARNING, "您选择的起始节点不在本流程中", new Object[]{null});
            return;
        }
        if (!nodemp.containsValue(end)) {
            logger.log(Level.WARNING, "您选择的终止节点不在本流程中", new Object[]{null});
            return;
        }
        ProcedureBranch branch = new ProcedureBranch(proc, begin, end, names);
        Map<String, ProcedureBranch> branchMap = branchs.getOrDefault(begin, new LinkedHashMap<>());
        branchMap.put(branch.id, branch);
        branchs.put(begin, branchMap);
    }

    public void addSubBranch(String begin, String end, String... names) {
        if (!nodemp.containsKey(begin)) {
            logger.log(Level.WARNING, "您选择的起始节点不在本流程中", new Object[]{null});
            return;
        }
        if (!nodemp.containsKey(end)) {
            logger.log(Level.WARNING, "您选择的终止节点不在本流程中", new Object[]{null});
            return;
        }
        addSubBranch(nodemp.get(begin), nodemp.get(end), names);
//        ProcedureBranch branch = new ProcedureBranch(this.proc, nodemp.get(begin), nodemp.get(end), names);
//        Map<String, ProcedureBranch> branchMap = branchs.getOrDefault(begin, new LinkedHashMap<>());
//        branchMap.put(branch.id, branch);
//        branchs.put(nodemp.get(begin), branchMap);
    }

    public ProcedureNode getNode(String name) {
        return nodemp.get(name);
    }

    public ProcedureNode getBeginNode() {
        return beginNode;
    }

    public ProcedureNode getEndNode() {
        return endNode;
    }

    public ProcedureNode getToNodeInBranch(String node) {
        ProcedureNode sNode = nodemp.get(node);
        if (sNode == null) {
            logger.log(Level.INFO, "找不到指定名称的节点，无法继续", new Object[]{null});
            return null;
        }
        return sNode.to.stream().filter(n -> nodemp.containsValue(sNode)).min((s, t) -> s.compareTo(t)).get();
    }

    public ProcedureNode getToNodeInBranch(ProcedureNode node) {
        //ProcedureNode sNode = nodemp.get(node);
        if (node == null) {
            logger.log(Level.INFO, "找不到指定名称的节点，无法继续", new Object[]{null});
            return null;
        }
        return node.to.stream().filter(n -> nodemp.containsValue(node)).min((s, t) -> s.compareTo(t)).get();
    }

    /**
     * 获取本支线上的所有节点，尽力按连接顺序排列
     *
     * @return
     */
    public Collection<ProcedureNode> getNodesInBranch() {
        return new TreeSet(nodemp.values());
    }

    public void insertAfterNode(String before, String toInsert) {
        ProcedureNode beforeNode = nodemp.get(before);

        if (!nodemp.containsKey(toInsert)) {
            ProcedureNode toInsertNode = new ProcedureNode(this.id, proc.getNodeSeq(), toInsert);
            ProcedureNode AtferNode = getToNodeInBranch(before);
            int avg = (beforeNode.getSeq() + AtferNode.getSeq()) / 2;
            if (avg == beforeNode.getSeq() || avg == AtferNode.getSeq()) {
                //极端事件，当beforeNode和AtferNode容不下任何一个序列号时，开始对所有AfterNode后的Node进行序列号+100；
                increaseAfterNodeSeq(AtferNode, 100);
                avg = (beforeNode.getSeq() + AtferNode.getSeq()) / 2;
            }
            toInsertNode.setSeq(avg);
            nodemp.put(toInsertNode.getName(), toInsertNode);
            toInsertNode.to(AtferNode);
            beforeNode.to(toInsertNode);
        } else {
            logger.log(Level.INFO, "新节点名称已经被占用，请另外选择节点名字", new Object[]{null});
        }
    }

    private void increaseAfterNodeSeq(ProcedureNode node, int seqincrease) {
        node.setSeq(node.getSeq() + seqincrease);
        increaseAfterNodeSeq(getToNodeInBranch(node), seqincrease);
    }

    public Collection<ProcedureBranch> getAllSubBranch() {
        LinkedHashSet<ProcedureBranch> all = new LinkedHashSet<>();
        for (Map<String, ProcedureBranch> branchmap : branchs.values()) {
            all.addAll(branchmap.values());
        }
        return all;
    }

    public Map<String, ProcedureBranch> getBranchFromNode(ProcedureNode node) {
        return branchs.get(node);
    }

    @Override
    public String toString() {
        //首先描叙主干
        StringBuilder sb = new StringBuilder();
        sb.append("branch:{").append("id=").append(id).append(",name=,nodes:{");
        for (ProcedureNode node : nodemp.values()) {
            sb.append(node.toJson().toString());
        }
        sb.append("},branchs:{");
        for (ProcedureBranch branch : getAllSubBranch()) {
            sb.append(branch.toString());
        }
        //然后描叙分支
        return sb.toString();
    }

    public JsonElement toJson() {
        JsonObject ele = new JsonObject();
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("id", id);
        //jnode.addProperty("name", name);
        //jnode.addProperty("idxOfBranch", idxOfBranch);
        JsonArray jnodes = new JsonArray();
        for (ProcedureNode node : nodemp.values()) {

            jnodes.add(node.toJson());
        }
        jsonObject.add("node", jnodes);
        //sb.append("},branchs:{");
        JsonArray jbranchs = new JsonArray();
        for (ProcedureBranch branch : getAllSubBranch()) {
            jbranchs.add(branch.toJson());
        }
        jsonObject.add("subbranchs", jbranchs);
        ele.add("branch", jsonObject);
        return ele;
    }

    /**
     * JsonObject ele = new JsonObject();
     *
     * @return
     */
    public String toEchartJson() {
        JsonObject ele = new JsonObject();

        return ele.getAsString();
    }
}
