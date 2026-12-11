package Model.BEAN;

import java.io.Serializable;





public class AdminQuickSearchItem implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String group;
    private final String title;
    private final String sub;
    private final String relativePath;
    private final String icon;

    public AdminQuickSearchItem(String group, String title, String sub, String relativePath, String icon) {
        this.group = group;
        this.title = title;
        this.sub = sub;
        this.relativePath = relativePath;
        this.icon = icon;
    }

    public String getGroup() {
        return group;
    }

    public String getTitle() {
        return title;
    }

    public String getSub() {
        return sub;
    }

    public String getRelativePath() {
        return relativePath;
    }

    public String getIcon() {
        return icon;
    }
}
