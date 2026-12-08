package com.vvitu.resumebuilder;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.print.PrinterJob;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class ResumeBuilderApp extends Application {
    private final TextField[] fields = {new TextField(), new TextField(), new TextField(), new TextField()};
    private final TextArea[] areas = new TextArea[6];
    private final TextArea preview = new TextArea();
    private final ResumeFileHandler storage = new ResumeFileHandler();
    private Label status = new Label("Ready");

    @Override public void start(Stage stage) {
        stage.setTitle("Resume Builder | JavaFX");
        String[] labels = {"Full name", "Email address", "Phone number", "Address"};
        VBox form = new VBox(11);
        form.setPadding(new Insets(20));
        form.getChildren().add(section("PERSONAL INFORMATION"));
        for (int i=0;i<fields.length;i++) {
            fields[i].setPromptText(labels[i]);
            form.getChildren().add(field(labels[i], fields[i]));
        }
        String[] areaLabels = {"Professional summary", "Education", "Technical skills", "Projects", "Experience", "Certifications / achievements"};
        String[] prompts = {"Write a concise career summary...", "Degree, college, graduation year and CGPA...",
                "Java, JavaFX, SQL, HTML, communication...", "Project title, technologies and description...",
                "Role, organization, duration and achievements...", "Certification name and issuing organization..."};
        form.getChildren().add(section("ACADEMIC & PROFESSIONAL DETAILS"));
        for (int i=0;i<areas.length;i++) {
            areas[i] = new TextArea();
            areas[i].setPromptText(prompts[i]); areas[i].setWrapText(true); areas[i].setPrefRowCount(3);
            form.getChildren().add(fieldArea(areaLabels[i], areas[i]));
        }

        preview.setEditable(false); preview.setWrapText(true); preview.setFont(Font.font("Arial", 13));
        preview.setStyle("-fx-control-inner-background: white; -fx-text-fill: #202938;");
        VBox previewPane = new VBox(12, section("RESUME PREVIEW"), preview);
        previewPane.setPadding(new Insets(20)); VBox.setVgrow(preview, Priority.ALWAYS);

        Button previewBtn = button("Preview", "#2563eb", e -> updatePreview());
        Button saveBtn = button("Save", "#15803d", e -> save());
        Button loadBtn = button("Load", "#475569", e -> load());
        Button exportBtn = button("Export TXT", "#7c3aed", e -> export(stage));
        Button printBtn = button("Print", "#0f766e", e -> print());
        Button clearBtn = button("Clear", "#b45309", e -> clear());
        HBox actions = new HBox(8, previewBtn, saveBtn, loadBtn, exportBtn, printBtn, clearBtn);
        actions.setPadding(new Insets(12)); actions.setAlignment(Pos.CENTER_LEFT);
        ScrollPane scroll = new ScrollPane(form); scroll.setFitToWidth(true);
        VBox left = new VBox(scroll, actions); VBox.setVgrow(scroll, Priority.ALWAYS);
        SplitPane split = new SplitPane(left, previewPane); split.setDividerPositions(.52);
        Label title = new Label("RESUME BUILDER");
        title.setStyle("-fx-font-size: 23px; -fx-font-weight: bold; -fx-text-fill: white;");
        Label subtitle = new Label("Create  •  Preview  •  Save  •  Print");
        subtitle.setStyle("-fx-text-fill: #dbeafe;");
        VBox header = new VBox(4, title, subtitle);
        header.setPadding(new Insets(16,22,16,22)); header.setStyle("-fx-background-color: #17365d;");
        status.setPadding(new Insets(7,18,7,18)); status.setStyle("-fx-background-color: #e2e8f0;");
        BorderPane root = new BorderPane(split, header, null, status, null);
        stage.setScene(new Scene(root, 1200, 820)); stage.setMinWidth(950); stage.setMinHeight(650);
        stage.show(); updatePreview();
    }

    private Label section(String s) {
        Label l = new Label(s); l.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1d4e89;"); return l;
    }
    private VBox field(String label, TextField input) { return new VBox(5, new Label(label), input); }
    private VBox fieldArea(String label, TextArea input) { input.setPrefHeight(75); return new VBox(5, new Label(label), input); }
    private Button button(String text, String color, javafx.event.EventHandler<javafx.event.ActionEvent> handler) {
        Button b = new Button(text); b.setStyle("-fx-background-color:"+color+"; -fx-text-fill:white; -fx-font-weight:bold;");
        b.setOnAction(handler); return b;
    }
    private Resume collect() {
        String[] values = new String[10];
        for(int i=0;i<4;i++) values[i]=fields[i].getText();
        for(int i=0;i<6;i++) values[i+4]=areas[i].getText();
        return new Resume(values);
    }
    private void updatePreview() { preview.setText(collect().toFormattedText()); status.setText("Preview updated"); }
    private void save() {
        if(fields[0].getText().isBlank()) { alert(Alert.AlertType.WARNING,"Name required","Enter your full name before saving."); return; }
        try { storage.save(collect()); updatePreview(); status.setText("Saved to data/resumes.csv");
            alert(Alert.AlertType.INFORMATION,"Saved","Resume saved successfully."); }
        catch(IOException ex) { alert(Alert.AlertType.ERROR,"Save failed",ex.getMessage()); }
    }
    private void load() {
        try {
            Resume r=storage.load();
            if(r==null) { alert(Alert.AlertType.INFORMATION,"No saved data","Save a resume first."); return; }
            for(int i=0;i<4;i++) fields[i].setText(r.get(i));
            for(int i=0;i<6;i++) areas[i].setText(r.get(i+4));
            updatePreview(); status.setText("Saved resume loaded");
        } catch(IOException ex) { alert(Alert.AlertType.ERROR,"Load failed",ex.getMessage()); }
    }
    private void export(Stage stage) {
        updatePreview(); FileChooser fc=new FileChooser(); fc.setTitle("Export resume");
        fc.setInitialFileName("MyResume.txt"); fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text file","*.txt"));
        var file=fc.showSaveDialog(stage); if(file==null)return;
        try { Files.writeString(file.toPath(),preview.getText(),StandardCharsets.UTF_8);
            alert(Alert.AlertType.INFORMATION,"Exported","Resume exported successfully."); }
        catch(IOException ex) { alert(Alert.AlertType.ERROR,"Export failed",ex.getMessage()); }
    }
    private void print() {
        updatePreview(); PrinterJob job=PrinterJob.createPrinterJob();
        if(job==null) { alert(Alert.AlertType.WARNING,"Printer unavailable","No printer is available."); return; }
        if(job.showPrintDialog(preview.getScene().getWindow())) {
            if(job.printPage(preview)) job.endJob();
            else alert(Alert.AlertType.ERROR,"Print failed","Could not print the resume.");
        }
    }
    private void clear() {
        for(TextField f:fields)f.clear(); for(TextArea a:areas)a.clear(); preview.clear(); status.setText("Form cleared");
    }
    private void alert(Alert.AlertType type,String title,String message) {
        Alert a=new Alert(type); a.setTitle(title); a.setHeaderText(null); a.setContentText(message); a.showAndWait();
    }
    public static void main(String[] args) { launch(args); }
}
