/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package hexg.process;

import hexg.procedure.ProcedureNode;

import java.util.List;

/**
 * @author hxg
 * 多路选择器，可以在多个可选节点中选择一个或多个节点
 */
public interface RouteSelector {


    //void setSelectableNode(List<ProcedureNode> node);

    List<ProcedureNode> getSelectedNode(List<ProcedureNode> nodes);
}
