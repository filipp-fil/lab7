package common.model;

import java.io.Serializable;

public enum SecretQuestion implements Serializable {
    MOTHER_MAIDEN_NAME("Mother's maiden name"),
    FIRST_SCHOOL("First school number"),
    FAVORITE_ANIMAL("Favorite animal");

    private final String displayName;

    SecretQuestion(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static SecretQuestion fromString(String value) {
        for (SecretQuestion q : values()) {
            if (q.name().equalsIgnoreCase(value)) {
                return q;
            }
        }
        return MOTHER_MAIDEN_NAME;
    }
}