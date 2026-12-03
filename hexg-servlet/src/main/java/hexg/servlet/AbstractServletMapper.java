package hexg.servlet;

public abstract class AbstractServletMapper implements ServletMapper {

    AccessControl control;

    @Override
    public AccessControl getAccessControl() {
        return control != null ? control : AccessControl.EmptyAccessControl;
    }

    public void setAccessControl(AccessControl control) {
        this.control = control;
    }
}
