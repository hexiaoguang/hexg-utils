/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package hexg.project.ui.intf;

import java.net.http.HttpClient;
import java.sql.Connection;
import java.util.List;

/**
 * @author hxg
 */
public interface BeanManager<T> {

    public List<T> fetchFrom(HttpClient httpclient);

    public List<T> fetchFrom(HttpClient httpclient, int count);

    public List<T> fetchFrom(Connection cn, int begin, int end);

    public void pullTo(Connection cn, List<T> list);

    public void updateBeanTo(Connection cn, List<T> list);

    public void updateBeanTo(Connection cn, T bean);
}
