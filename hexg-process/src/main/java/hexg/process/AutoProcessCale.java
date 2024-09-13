/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package hexg.process;

import java.util.List;

/**
 * @author hxg
 * 当有多个路径指向同一个Node时，依据判断条件判断是否直接下一步；
 */
public interface AutoProcessCale {

    boolean willforward(List<ProcessNode> nodes);
}
