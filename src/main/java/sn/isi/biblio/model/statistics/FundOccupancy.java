package sn.isi.biblio.model.statistics;

public class FundOccupancy {

    private double rate;

    public FundOccupancy(double rate) {
        this.rate = rate;
    }

    public double getRate() {
        return rate;
    }

    public void setRate(double rate) {
        this.rate = rate;
    }

    @Override
    public String toString() {
        return "FundOccupancy{" +
                "rate=" + rate +
                '}';
    }
}
