package Model.BEAN;

import java.io.Serializable;
import java.sql.Date;





public class TransactionBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String idUser;
    private Date createdAt;
    private String address;
    private int totalAmount;

    public TransactionBean() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getIdUser() { return idUser; }
    public void setIdUser(String idUser) { this.idUser = idUser; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public int getTotalAmount() { return totalAmount; }
    public void setTotalAmount(int totalAmount) { this.totalAmount = totalAmount; }
}
