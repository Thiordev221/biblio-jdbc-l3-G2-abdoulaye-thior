package sn.isi.biblio.model.statistiques;

public class TopBorrowedBook {

    private String label;
    private int total;

    public TopBorrowedBook(String label, int total) {
        this.label = label;
        this.total = total;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    @Override
    public String toString() {
        return "TopBorrowedBook{" +
                "label='" + label + '\'' +
                ", total=" + total +
                '}';
    }
}
