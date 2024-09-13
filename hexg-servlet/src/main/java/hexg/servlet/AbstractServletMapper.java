package hexg.servlet;

public abstract class AbstractServletMapper implements ServletMapper{
    
    AccessControl control;

    @Override
    public AccessControl getAccessControl() {
        return control;
    }

    public void setAccessControl(AccessControl control) {
        this.control=control;
    }
}
