package Model.BEAN;

import java.io.Serializable;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;






public class AdminFlashMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String type;
    private final String message;
    private final String undoPath;
    private final String undoLabel;
    private final Map<String, String> undoParams;

    public AdminFlashMessage(String type, String message) {
        this(type, message, null, null, null);
    }

    public AdminFlashMessage(String type, String message, String undoPath, String undoLabel,
                             Map<String, String> undoParams) {
        this.type = normalizeType(type);
        this.message = message;
        this.undoPath = sanitizeUndoPath(undoPath);
        this.undoLabel = (undoLabel == null || undoLabel.trim().isEmpty()) ? "Hoàn tác" : undoLabel.trim();
        if (undoParams == null || undoParams.isEmpty()) {
            this.undoParams = Collections.emptyMap();
        } else {
            this.undoParams = Collections.unmodifiableMap(new LinkedHashMap<>(undoParams));
        }
    }

    
    private static String normalizeType(String raw) {
        if ("success".equals(raw) || "error".equals(raw) || "warning".equals(raw) || "info".equals(raw)) {
            return raw;
        }
        return "info";
    }

    
    private static String sanitizeUndoPath(String path) {
        if (path == null || !path.startsWith("/admin")) {
            return null;
        }
        return path;
    }

    public String getType() { return type; }
    public String getMessage() { return message; }
    public String getUndoPath() { return undoPath; }
    public String getUndoLabel() { return undoLabel; }
    public Map<String, String> getUndoParams() { return undoParams; }
    public boolean isHasUndo() { return undoPath != null && !undoParams.isEmpty(); }
}
