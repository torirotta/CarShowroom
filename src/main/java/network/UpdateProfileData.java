package network;

import java.io.Serializable;

public class UpdateProfileData implements Serializable {
    private static final long serialVersionUID = 1L;
    private int customerId;
    private int userId;
    private String newPhone;
    private String newPassword;

    public UpdateProfileData(int customerId, int userId, String newPhone, String newPassword) {
        this.customerId = customerId;
        this.userId = userId;
        this.newPhone = newPhone;
        this.newPassword = newPassword;
    }

    public int getCustomerId() { return customerId; }
    public int getUserId() { return userId; }
    public String getNewPhone() { return newPhone; }
    public String getNewPassword() { return newPassword; }
}
