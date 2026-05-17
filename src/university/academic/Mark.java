package university.academic;

import java.io.Serializable;

public class Mark implements Serializable {
    private static final long serialVersionUID = 1L;

    private double attestation1;
    private double attestation2;
    private double finalExam;

    public Mark(double attestation1, double attestation2, double finalExam) {
        setAttestation1(attestation1);
        setAttestation2(attestation2);
        setFinalExam(finalExam);
    }

    public double getAttestation1() { return attestation1; }
    public void setAttestation1(double attestation1) {
        validateRange("Attestation 1", attestation1, 0, 30);
        this.attestation1 = attestation1;
    }

    public double getAttestation2() { return attestation2; }
    public void setAttestation2(double attestation2) {
        validateRange("Attestation 2", attestation2, 0, 30);
        this.attestation2 = attestation2;
    }

    public double getFinalExam() { return finalExam; }
    public void setFinalExam(double finalExam) {
        validateRange("Final exam", finalExam, 0, 40);
        this.finalExam = finalExam;
    }

    public double getTotal() {
        return attestation1 + attestation2 + finalExam;
    }
    
    public boolean isPassed() {
        return getTotal() >= 50.0 && finalExam >= 20.0;
    }

    private void validateRange(String field, double value, double min, double max) {
        if (value < min || value > max) {
            throw new IllegalArgumentException(field + " must be between " + min + " and " + max + ".");
        }
    }

    @Override
    public String toString() {
        return "att1=" + attestation1 +
                ", att2=" + attestation2 +
                ", final=" + finalExam +
                ", total=" + getTotal();
    }
}
