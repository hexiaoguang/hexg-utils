/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hexg.process;

import hexg.procedure.ProcedureNode;

import java.util.List;

/**
 * @author hxg
 */
public class ProcessNode {

    final Process process;
    final ProcedureNode dnode;

    public ProcessNode(Process process, ProcedureNode dnode) {
        this.dnode = dnode;
        this.process = process;
    }

    public List<ProcessNode> forword() {
        List<ProcedureNode> tos = dnode.getTo();
        return tos.stream().map(to -> new ProcessNode(process, to)).toList();
    }

    public void back() {

    }
}
