import anno.Request;
import anno.Response;
import anno.Selector;
import anno.SiteMapper;

@SiteMapper(

        useCookie = false,
        request = @Request(url = "http://36.133.17.9:8081/ztb/jyxx/001001/001001008/threeLevel.html",headers = {"", ""}, body = ""),
        response = @Response()
)
public class BidInfo {

    @Selector(path = "#main > ul > li > span")
    String pubtime = "";// "发布日期",
    @Selector(path = "#main > ul > li > div > a")
    String name = "";// "项目名称",
    @Selector(path = "#main > ul > li > div > a", attr = "href")
    String url = "";// "URL",
    String pubtype = "";// "公告类型",
    String buytype = "";// "采购方式",
    String puber = "";// "发布人",
    String buyer = "";// "采购人",
    String nbr = "";// "项目编号",
    String planNbr = "";// "采购计划备案号",
    String planpay = "";// "预算金额",
    // "预算金额(单位)",
    String limitpay = "";// "最高限价",
    // "最高限价(单位)",
    String committime = "";// "开标日期",
    String winner = "";// "中标方",
    String winpay = "";// "中标金额",
    // "中标金额(单位)",
    String area = "";// "区域",
    String info = "";// "简介"
    String page = "";

    public String getPubtime() {
        return pubtime;
    }

    public void setPubtime(String pubtime) {
        this.pubtime = pubtime;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getPubtype() {
        return pubtype;
    }

    public void setPubtype(String pubtype) {
        this.pubtype = pubtype;
    }

    public String getBuytype() {
        return buytype;
    }

    public void setBuytype(String buytype) {
        this.buytype = buytype;
    }

    public String getPuber() {
        return puber;
    }

    public void setPuber(String puber) {
        this.puber = puber;
    }

    public String getBuyer() {
        return buyer;
    }

    public void setBuyer(String buyer) {
        this.buyer = buyer;
    }

    public String getNbr() {
        return nbr;
    }

    public void setNbr(String nbr) {
        this.nbr = nbr;
    }

    public String getPlanNbr() {
        return planNbr;
    }

    public void setPlanNbr(String planNbr) {
        this.planNbr = planNbr;
    }

    public String getPlanpay() {
        return planpay;
    }

    public void setPlanpay(String planpay) {
        this.planpay = planpay;
    }

    public String getLimitpay() {
        return limitpay;
    }

    public void setLimitpay(String limitpay) {
        this.limitpay = limitpay;
    }

    public String getCommittime() {
        return committime;
    }

    public void setCommittime(String committime) {
        this.committime = committime;
    }

    public String getWinner() {
        return winner;
    }

    public void setWinner(String winner) {
        this.winner = winner;
    }

    public String getWinpay() {
        return winpay;
    }

    public void setWinpay(String pay) {
        this.winpay = pay;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getInfo() {
        return info;
    }

    public void setInfo(String info) {
        this.info = info;
    }

    public String getPage() {
        return page;
    }

    public void setPage(String page) {
        this.page = page;
    }

    @Override
    public String toString() {
        return "BidInfo{" +
                "pubtime='" + pubtime + '\'' +
                ", name='" + name + '\'' +
                ", url='" + url + '\'' +
                ", pubtype='" + pubtype + '\'' +
                ", buytype='" + buytype + '\'' +
                ", puber='" + puber + '\'' +
                ", buyer='" + buyer + '\'' +
                ", nbr='" + nbr + '\'' +
                ", planNbr='" + planNbr + '\'' +
                ", planpay='" + planpay + '\'' +
                ", limitpay='" + limitpay + '\'' +
                ", committime='" + committime + '\'' +
                ", winner='" + winner + '\'' +
                ", winpay='" + winpay + '\'' +
                ", area='" + area + '\'' +
                //", info='" + info + '\'' +
                //", page='" + page + '\'' +
                '}';
    }

}
