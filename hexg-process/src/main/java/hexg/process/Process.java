/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hexg.process;

import hexg.procedure.Procedure;

import java.util.Collections;
import java.util.List;

/**
 * @author hxg
 */
public class Process {

    final Procedure procedure;

    public Process(Procedure procedure) {
        this.procedure = procedure;
    }

    public List<ProcessNode> getNodes(NodeStatus status) {
        return Collections.EMPTY_LIST;
    }

}
