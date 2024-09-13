/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hexg.procedure.echart;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import hexg.procedure.Procedure;
import hexg.procedure.ProcedureBranch;
import hexg.procedure.ProcedureNode;

import java.util.*;

/**
 * @author hxg
 */
public class ProcedureChart {

    List<Data> data = new ArrayList<>();
    List<Link> links = new ArrayList<>();
    Title title;
    String name;
    int animationDurationUpdate = 1500;
    String animationEasingUpdate = "quinticInOut";
    List<Serie> series = new ArrayList<Serie>();
    LineStyle lineStyle = new LineStyle();

    public ProcedureChart(Procedure procedure) {
        this.name = procedure.getName();
        int startx = 50;
        int starty = 50;
        //ProcedureNode beginNode = procedure.getTrunk().getBeginNode();
        int i = 0;
        int pad = 50;
        drawBranch(procedure.getTrunk(), startx, starty, pad, (int) (pad * 0.5));
        this.title = new Title(name);
        Serie serie = new Serie();
        serie.data = data;
        serie.links = links;
        series.add(serie);

    }

    //绘制该支线上的节点和连线，不包括起始和终止节点
    private void drawBranch(ProcedureBranch branch, int startx, int starty, int padx, int pady) {
        int xi = 0;
        int yi = 0;
        for (ProcedureNode node : branch.getNodesInBranch()) {
            drawNode(node, startx + xi * padx, starty);
            if (branch.getBranchFromNode(node) != null) {
                Collection<ProcedureBranch> subbranchs = branch.getBranchFromNode(node).values();

                for (ProcedureBranch subbranch : subbranchs) {
                    yi++;
                    drawBranch(subbranch, (int) (startx + xi * padx + 0.5 * padx), starty + yi * pady, padx, pady);
                    ;
                }
            }
            xi++;
        }
    }

    private void drawNode(ProcedureNode node, int x, int y) {
        Data da = new Data(node.getName(), x, y);
        data.add(da);
        //int i=0;
        for (ProcedureNode to : node.getTo()) {
            Link link = new Link(node.getName(), to.getName());
            links.add(link);
            //drawNode(node, x, y);//这里的xy ????????
        }

    }

    public List<Data> getDatas() {
        return Collections.unmodifiableList(data);
    }

    public List<Link> getLinks() {
        return Collections.unmodifiableList(links);
    }

    record Title(String text) {

    }

    record Data(String name, int x, int y) {

    }

    record Link(String source, String target) {

    }

    record Label(boolean show) {

    }

    record EdgeLabel(int fontSize) {

    }

    class LineStyle {

        double opacity = 0.9;
        int width = 2;
        int curveness = 0;
    }

    class Serie {

        String type = "graph";
        String layout = "none";
        int symbolSize = 50;
        boolean roam = true;
        List<Data> data = new ArrayList<>();
        List<Link> links = new ArrayList<>();
        Label label = new Label(true);
        EdgeLabel edgeLabel = new EdgeLabel(20);
        int[] edgeSymbolSize = {4, 10};
        String[] edgeSymbol = {"circle", "arrow"};
        LineStyle lineStylt = new LineStyle();
    }

    /**
     * { <br>
     * title: { text: '流程实例：XXXXX项目' }, <br>
     * tooltip: {},  <br>
     * animationDurationUpdate: 1500,  <br>
     * animationEasingUpdate: 'quinticInOut',  <br>
     * series: [ {  <br>
     * type: 'graph', layout: 'none', symbolSize: 50, roam: true,  <br>
     * label: { show: true },  <br>
     * edgeSymbol: ['circle', 'arrow'], edgeSymbolSize: [4, 10], edgeLabel:
     * {fontSize: 20 },  <br>
     * data: [ { name: '项目预算', x: 300, y: 200 }, { name: '项目采购', x: 400, y: 200
     * }, { name: '项目实施', x: 500, y: 200 }, { name: '项目审计', x: 600, y: 200 }, {
     * name: '项目支付', x: 600, y: 200 } ],  <br>
     * links: [ { source: '项目预算', target: '项目采购', }, { source: '项目采购', target:
     * '项目实施' }, { source:'项目实施', target: '项目审计' }, { source: '项目实施', target:
     * '项目支付' } ], <br>
     * lineStyle: { opacity: 0.9, width: 2, curveness: 0 }  <br>
     * } ]  <br>
     * }; <br>
     *
     * @return
     */
    public String toEchartJson() {
        JsonObject root = new JsonObject();
        JsonObject textO = new JsonObject();
        textO.addProperty("text", name);
        root.add("title", textO);
        root.add("tooltip", new JsonObject());
        root.addProperty("animationDurationUpdate", 1500);
        root.addProperty("animationEasingUpdate", "quinticInOut");
        JsonArray array = new JsonArray();
        root.add("series", array);
        JsonObject graphO = new JsonObject();
        array.add(graphO);
        /**
         * type: 'graph', layout: 'none', symbolSize: 50, roam: true,
         */
        graphO.addProperty("type", "graph");
        graphO.addProperty("layout", "none");
        graphO.addProperty("symbolSize", 50);
        graphO.addProperty("roam", true);
        JsonObject lableO = new JsonObject();
        graphO.add("label", lableO);
        lableO.addProperty("show", true);
        /**
         * edgeSymbol: ['circle', 'arrow'], edgeSymbolSize: [4, 10], edgeLabel:
         * { fontSize: 20 },
         */
        JsonArray SymbolArray = new JsonArray();
        SymbolArray.add("circle");
        SymbolArray.add("arrow");
        graphO.add("edgeSymbol", SymbolArray);

        JsonArray SymbolSizeArray = new JsonArray();
        SymbolSizeArray.add(4);
        SymbolSizeArray.add(10);
        graphO.add("edgeSymbolSize", SymbolSizeArray);

        JsonObject fontsizeO = new JsonObject();
        fontsizeO.addProperty("edgeSymbolSize", 20);
        graphO.add("edgeLabel", fontsizeO);

        JsonArray dataArray = new JsonArray();
        JsonArray linkArray = new JsonArray();
        graphO.add("data", dataArray);
        graphO.add("links", linkArray);

        for (Data da : data) {
            JsonObject dataO = new JsonObject();
            dataO.addProperty("name", da.name());
            dataO.addProperty("x", da.x());
            dataO.addProperty("y", da.y());
            dataArray.add(dataO);
        }
        for (Link link : links) {
            JsonObject linkO = new JsonObject();
            linkO.addProperty("source", link.source());
            linkO.addProperty("target", link.target());
            linkArray.add(linkO);
        }
        /**
         *
         */
        JsonObject lineStyleO = new JsonObject();
        lineStyleO.addProperty("opacity", 0.9);
        lineStyleO.addProperty("width", 2);
        lineStyleO.addProperty("curveness", 0);
        graphO.add("edgeLabel", lineStyleO);

        return root.toString();
    }

    public static void main(String[] args) {
        Procedure proc = new Procedure(UUID.randomUUID().toString(), "主流程", "主节点1", "主节点2", "主节点3", "主节点4", "主节点5");
//        System.out.println(proc.toString());
        ProcedureBranch trunk = proc.getTrunk();

        trunk.addSubBranch("主节点1", "主节点3", "子节点1", "子节点2");
        trunk.addSubBranch("主节点1", "主节点4", "子节点21", "子节点22");
        trunk.insertAfterNode("主节点2", "新主节点（插入）");
        ProcedureChart chart = new ProcedureChart(proc);
        System.out.println("--------");
        Gson gson = new Gson();
        System.out.println(gson.toJson(chart));
        System.out.println("------");

    }

}
