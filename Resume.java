package com.vvitu.resumebuilder;

/** Holds the resume details entered by the user. */
public class Resume {
    private final String[] values;
    public Resume(String... values) {
        this.values = new String[10];
        for (int i = 0; i < 10; i++)
            this.values[i] = values[i] == null ? "" : values[i].trim();
    }
    public String get(int index) { return values[index]; }
    public String toFormattedText() {
        String[] headings = {"PROFESSIONAL SUMMARY", "EDUCATION", "TECHNICAL SKILLS",
                "PROJECTS", "EXPERIENCE", "CERTIFICATIONS & ACHIEVEMENTS"};
        StringBuilder b = new StringBuilder();
        b.append(values[0].isBlank() ? "YOUR NAME" : values[0].toUpperCase()).append("\\n");
        String[] labels = {"Email: ", "Phone: ", "Address: "};
        for (int i = 1; i <= 3; i++) if (!values[i].isBlank()) b.append(labels[i-1]).append(values[i]).append("\\n");
        for (int i = 4; i < 10; i++) if (!values[i].isBlank())
            b.append("\\n").append(headings[i-4]).append("\\n")
             .append("--------------------------------------------------\\n").append(values[i]).append("\\n");
        return b.toString().trim();
    }
}
