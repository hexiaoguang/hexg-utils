/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package hexg.servlet;

import jakarta.servlet.http.HttpServletRequest;

/**
 * @author hxg
 */
public interface AccessControl {

    static AccessControl EmptyAccessControl = (HttpServletRequest request) -> true;

    boolean check(HttpServletRequest request);

    public static AccessControl getEmptyAccessControl() {
        return EmptyAccessControl;
    }
}
