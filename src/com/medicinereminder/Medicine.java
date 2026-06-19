package com.medicinereminder;


public class Medicine {

    private final String name;
    private final String dosage;
    private final String instructions;

    public Medicine(String name, String dosage, String instructions) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Medicine name cannot be empty.");
        }
        this.name = name.trim();
        this.dosage = dosage != null ? dosage.trim() : "";
        this.instructions = instructions != null ? instructions.trim() : "";
    }

    public Medicine(String name, String dosage) {
        this(name, dosage, "");
    }

    public String getName() {
        return name;
    }

    public String getDosage() {
        return dosage;
    }

    public String getInstructions() {
        return instructions;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(name);
        if (!dosage.isEmpty()) {
            sb.append(" (").append(dosage).append(")");
        }
        if (!instructions.isEmpty()) {
            sb.append(" - ").append(instructions);
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Medicine other = (Medicine) obj;
        return name.equalsIgnoreCase(other.name);
    }

    @Override
    public int hashCode() {
        return name.toLowerCase().hashCode();
    }
}
