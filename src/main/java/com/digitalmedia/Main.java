
package com.digitalmedia;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.stage.FileChooser;
import javafx.scene.layout.Region;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import javafx.scene.control.ProgressBar;

public class Main extends Application {

    private BorderPane root;
    private VBox sidebar;
    private VBox content;

    private final String BG = "#10121A";
    private final String PANEL = "#191C28";
    private final String ACCENT = "#8B75E8";
    private final String TEXT = "#F1F0F7";
    private final String MUTED = "#9295A6";
    private Label pendingCount;
    private Label approvedCount;
    private Label changesCount;
    private final List<VBox> reviewsListCards = new ArrayList<>();
    private final List<UserItem> userList = new ArrayList<>();
    private final List<ExportJobItem> exportJobs = new ArrayList<>();

    @Override
    public void start(Stage stage) {

        root = new BorderPane();
        root.setStyle("-fx-background-color: " + BG + ";");

        sidebar = createSidebar();
        root.setLeft(sidebar);

        VBox mainArea = new VBox();
        mainArea.getChildren().add(createTopBar());

        content = new VBox(24);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: " + BG + ";");

        ScrollPane mainScroll = new ScrollPane(content);
        mainScroll.setFitToWidth(true);
        mainScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        mainScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        mainScroll.setStyle(
                "-fx-background: " + BG + ";" +
                        "-fx-background-color: " + BG + ";"
        );

        mainArea.getChildren().add(mainScroll);
        VBox.setVgrow(mainScroll, Priority.ALWAYS);

        root.setCenter(mainArea);

        showDashboard();

        Scene scene = new Scene(root, 1280, 800);

        var css = getClass().getResource("/css/studio-theme.css");

        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        } else {
            System.out.println("Studio theme CSS not found!");
        }

        stage.setTitle("Digital Media Studio");

        stage.setMinWidth(1000);
        stage.setMinHeight(650);
        stage.setScene(scene);
        stage.show();
    }

    private final List<ProjectItem> projectList = new ArrayList<>();
    private final List<AssetItem> assetList = new ArrayList<>();

    private static class AssetItem {
        String name;
        String type;
        String size;
        String path;

        AssetItem(String name, String type, String size, String path) {
            this.name = name;
            this.type = type;
            this.size = size;
            this.path = path;
        }
    }

    private static class UserItem {
        String name;
        String email;
        String role;

        UserItem(String name, String email, String role) {
            this.name = name;
            this.email = email;
            this.role = role;
        }
    }

    private static class ProjectItem {
        String name;
        String description;
        String type;
        String status;
        String owner;
        String color;
        List<String> collaborators = new ArrayList<>();
        Map<String, String> collaboratorRoles = new HashMap<>();
        List<AssetItem> assets = new ArrayList<>();

        ProjectItem(String name, String description, String type,
                    String status, String owner, String color) {
            this.name = name;
            this.description = description;
            this.type = type;
            this.status = status;
            this.owner = owner;
            this.color = color;
        }
    }

    private static class ExportJobItem {
        String projectName;
        String preset;
        String status;
        int progress;
        String outputSummary;
        String errorMessage;

        ExportJobItem(String projectName, String preset) {
            this.projectName = projectName;
            this.preset = preset;
            this.status = "Queued";
            this.progress = 0;
            this.outputSummary = "";
            this.errorMessage = "";
        }
    }

    private VBox createSidebar() {

        VBox side = new VBox(25);
        side.setPadding(new Insets(28, 18, 24, 18));
        side.setPrefWidth(235);
        side.setStyle(
                "-fx-background-color: " + PANEL + ";" +
                        "-fx-border-color: transparent #292D3A transparent transparent;"
        );

        Label logo = new Label("✦  MEDIA STUDIO");
        logo.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;"
        );

        Label workspace = new Label("WORKSPACE");
        workspace.setStyle(sectionStyle());

        VBox navigation = new VBox(9);

        addNavButton(navigation, "⌂   Dashboard", this::showDashboard);
        addNavButton(navigation, "▦   Projects",
                this::showProjects);
        addNavButton(navigation, "▤   Media Library",
                this::showMediaLibrary);
        addNavButton(navigation, "✂   Editor",
                this::showEditor);

        Label manage = new Label("MANAGEMENT");
        manage.setStyle(sectionStyle());

        VBox management = new VBox(9);

        addNavButton(management, "◎   Reviews",
                this::showReviews);
        addNavButton(management, "⇧   Exports",
                this::showExports);

        addNavButton(management, "♙   Accounts",
                this::showUserAccounts);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label version = new Label("DIGITAL MEDIA STUDIO\nVersion 1.0");
        version.setStyle(
                "-fx-text-fill: " + MUTED + ";" +
                        "-fx-font-size: 10px;"
        );

        side.getChildren().addAll(
                logo, workspace, navigation,
                manage, management, spacer, version
        );

        return side;
    }

    private void addNavButton(
            VBox container, String name, Runnable action) {

        Button button = navButton(name);
        button.setOnAction(e -> action.run());
        container.getChildren().add(button);
    }

    private Button navButton(String name) {

        Button button = new Button(name);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(12));

        button.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #B8BAC9;" +
                        "-fx-font-size: 13px;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;"
        );

        button.setOnMouseEntered(e ->
                button.setStyle(
                        "-fx-background-color: #29243F;" +
                                "-fx-text-fill: white;" +
                                "-fx-font-size: 13px;" +
                                "-fx-background-radius: 8;" +
                                "-fx-cursor: hand;"
                )
        );

        button.setOnMouseExited(e ->
                button.setStyle(
                        "-fx-background-color: transparent;" +
                                "-fx-text-fill: #B8BAC9;" +
                                "-fx-font-size: 13px;" +
                                "-fx-background-radius: 8;" +
                                "-fx-cursor: hand;"
                )
        );

        return button;
    }

    private String sectionStyle() {
        return "-fx-text-fill: #777B90;" +
                "-fx-font-size: 10px;" +
                "-fx-font-weight: bold;";
    }

    private HBox createTopBar() {

        HBox bar = new HBox();
        bar.setAlignment(Pos.CENTER_RIGHT);
        bar.setSpacing(18);
        bar.setPadding(new Insets(18, 30, 18, 30));
        bar.setStyle(
                "-fx-background-color: " + PANEL + ";" +
                        "-fx-border-color: transparent transparent #292D3A transparent;"
        );

        Label notification = new Label("♧");
        notification.setStyle(
                "-fx-text-fill: #B8BAC9; -fx-font-size: 20px;"
        );

        Label profile = new Label("  C  Creator");
        profile.setPadding(new Insets(9, 15, 9, 15));
        profile.setStyle(
                "-fx-background-color: #302A48;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 20;" +
                        "-fx-font-size: 12px;"
        );

        bar.getChildren().addAll(notification, profile);

        return bar;
    }

    private void showDashboard() {

        content.getChildren().clear();

        Label heading = new Label("Welcome back, Creator.");
        heading.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 27px;" +
                        "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(
                "Manage your creative projects from one workspace."
        );
        subtitle.setStyle(
                "-fx-text-fill: " + MUTED + ";" +
                        "-fx-font-size: 13px;"
        );

        VBox headingBox = new VBox(8, heading, subtitle);

        HBox stats = new HBox(16);
        stats.getChildren().addAll(
                createStat("TOTAL PROJECTS", "08", "All your projects"),
                createStat("IN PROGRESS", "03", "Currently active"),
                createStat("PENDING REVIEW", "02", "Awaiting approval"),
                createStat("COMPLETED", "03", "Successfully finished")
        );

        Label recentTitle = new Label("Recent Projects");
        recentTitle.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 19px;" +
                        "-fx-font-weight: bold;"
        );

        HBox projects = new HBox(16);
        projects.getChildren().addAll(
                createProjectCard("Travel Memories", "VIDEO PROJECT",
                        "Edited 2 hours ago", ACCENT),
                createProjectCard("Brand Identity", "IMAGE PROJECT",
                        "Edited yesterday", "#397D85"),
                createProjectCard("Podcast Episode", "AUDIO PROJECT",
                        "Edited 2 days ago", "#B57C54")
        );

        Label actionsTitle = new Label("Quick Actions");
        actionsTitle.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 19px;" +
                        "-fx-font-weight: bold;"
        );

        HBox actions = new HBox(12);

        Button newProject = actionButton("+  New Project");
        Button importMedia = actionButton("↑  Import Media");

        newProject.setOnAction(e ->
                showPlaceholder("Create New Project"));

        importMedia.setOnAction(e ->
                showPlaceholder("Import Media"));

        actions.getChildren().addAll(newProject, importMedia);

        content.getChildren().addAll(
                headingBox, stats, recentTitle, projects,
                actionsTitle, actions
        );
    }

    private VBox createStat(
            String title, String value, String description) {

        VBox card = new VBox(12);
        card.setPadding(new Insets(20));
        card.setPrefWidth(220);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(cardStyle());

        Label titleLabel = new Label(title);
        titleLabel.setStyle(sectionStyle());

        Label number = new Label(value);
        number.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;"
        );

        Label detail = new Label(description);
        detail.setStyle(
                "-fx-text-fill: " + MUTED + ";" +
                        "-fx-font-size: 11px;"
        );

        card.getChildren().addAll(titleLabel, number, detail);
        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    private VBox createProjectCard(
            String name, String type, String date, String color) {

        VBox card = new VBox(12);
        card.setPadding(new Insets(18));
        card.setPrefWidth(250);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(cardStyle());

        StackPane preview = new StackPane();
        preview.setPrefHeight(105);
        preview.setStyle(
                "-fx-background-color: " + color + ";" +
                        "-fx-background-radius: 9;"
        );

        Label icon = new Label("✦");
        icon.setStyle(
                "-fx-text-fill: white;" +
                        "-fx-font-size: 35px;"
        );

        preview.getChildren().add(icon);

        Label typeLabel = new Label(type);
        typeLabel.setStyle(sectionStyle());

        Label projectName = new Label(name);
        projectName.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 15px;" +
                        "-fx-font-weight: bold;"
        );

        Label edited = new Label(date);
        edited.setStyle(
                "-fx-text-fill: " + MUTED + ";" +
                        "-fx-font-size: 11px;"
        );

        card.getChildren().addAll(
                preview, typeLabel, projectName, edited
        );

        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    private String cardStyle() {
        return "-fx-background-color: " + PANEL + ";" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #292D3A;" +
                "-fx-border-radius: 12;";
    }

    private Button actionButton(String text) {

        Button button = new Button(text);
        button.setPadding(new Insets(13, 20, 13, 20));
        button.setStyle(
                "-fx-background-color: " + ACCENT + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;"
        );

        return button;
    }

    private void initializeSampleProjects() {

        if (projectList.isEmpty()) {

            projectList.add(new ProjectItem(
                    "Travel Memories",
                    "A cinematic collection of travel moments.",
                    "VIDEO",
                    "In Progress",
                    "Creator",
                    ACCENT
            ));

            projectList.add(new ProjectItem(
                    "Brand Identity",
                    "Visual identity and branding assets.",
                    "IMAGE",
                    "Completed",
                    "Creator",
                    "#397D85"
            ));

            projectList.add(new ProjectItem(
                    "Podcast Episode",
                    "Audio editing and podcast production.",
                    "AUDIO",
                    "In Review",
                    "Creator",
                    "#B57C54"
            ));

            projectList.add(new ProjectItem(
                    "Product Campaign",
                    "Promotional content for a new product.",
                    "VIDEO",
                    "In Progress",
                    "Creator",
                    "#6476B8"
            ));

            projectList.add(new ProjectItem(
                    "Social Media Kit",
                    "A collection of social media designs.",
                    "IMAGE",
                    "Completed",
                    "Creator",
                    "#A66C9B"
            ));
        }
    }


    private void showProjects() {

        content.getChildren().clear();

        // Scrollable page container
        VBox pageContent = new VBox(25);
        pageContent.setPadding(new Insets(30));

        initializeSampleProjects();

        // Page heading
        Label title = new Label("My Projects");
        title.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 27px;" +
                        "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(
                "Create, organize and manage your creative work."
        );
        subtitle.setStyle(
                "-fx-text-fill: " + MUTED + ";" +
                        "-fx-font-size: 13px;"
        );

        VBox heading = new VBox(8, title, subtitle);

        // New project button
        Button newProject = actionButton("+  New Project");
        newProject.setOnAction(e -> showNewProjectDialog());

        HBox headingRow = new HBox(20, heading, new Region(), newProject);
        headingRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(headingRow.getChildren().get(1), Priority.ALWAYS);

        // Search field
        TextField searchField = new TextField();
        searchField.setPromptText("Search projects...");
        searchField.setPrefWidth(300);
        searchField.setStyle(
                "-fx-background-color: " + PANEL + ";" +
                        "-fx-text-fill: " + TEXT + ";" +
                        "-fx-prompt-text-fill: " + MUTED + ";" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: #292D3A;" +
                        "-fx-border-radius: 8;" +
                        "-fx-padding: 11;"
        );

        // Status filter
        ComboBox<String> statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll(
                "All Statuses",
                "In Progress",
                "In Review",
                "Completed"
        );
        statusFilter.setValue("All Statuses");
        statusFilter.setPrefWidth(170);

        HBox filters = new HBox(12, searchField, statusFilter);
        filters.setAlignment(Pos.CENTER_LEFT);

        // Project grid
        GridPane projectGrid = new GridPane();
        projectGrid.setHgap(18);
        projectGrid.setVgap(18);

        Label countLabel = new Label();
        countLabel.setStyle(
                "-fx-text-fill: " + MUTED + ";" +
                        "-fx-font-size: 12px;"
        );

        // Refresh the grid whenever a filter changes
        Runnable refreshProjects = () -> {

            projectGrid.getChildren().clear();

            String search = searchField.getText() == null
                    ? "" : searchField.getText().toLowerCase();

            String selectedStatus = statusFilter.getValue();

            int column = 0;
            int row = 0;
            int visibleCount = 0;

            for (ProjectItem project : projectList) {

                boolean matchesSearch =
                        project.name.toLowerCase().contains(search) ||
                                project.description.toLowerCase().contains(search);

                boolean matchesStatus =
                        selectedStatus.equals("All Statuses") ||
                                project.status.equals(selectedStatus);

                if (matchesSearch && matchesStatus) {

                    VBox card = createProjectPageCard(project);

                    projectGrid.add(card, column, row);

                    column++;

                    if (column == 3) {
                        column = 0;
                        row++;
                    }

                    visibleCount++;
                }
            }

            countLabel.setText(
                    visibleCount + " projects found"
            );

            if (visibleCount == 0) {
                Label empty = new Label("No projects match your search.");
                empty.setStyle(
                        "-fx-text-fill: " + MUTED + ";" +
                                "-fx-font-size: 14px;"
                );
                projectGrid.add(empty, 0, 0);
            }
        };

        // Search listener
        searchField.textProperty().addListener(
                (observable, oldValue, newValue) -> refreshProjects.run()
        );

        // Status filter listener
        statusFilter.setOnAction(e -> refreshProjects.run());

        // Initial grid
        refreshProjects.run();

        // Add all page elements to the scrollable container
        pageContent.getChildren().addAll(
                headingRow,
                filters,
                countLabel,
                projectGrid
        );

        // Create scroll pane
        ScrollPane scrollPane = new ScrollPane(pageContent);

        var css = getClass().getResource("/css/studio-theme.css");

        if (css != null) {
            scrollPane.getStylesheets().add(css.toExternalForm());
        } else {
            System.out.println("CSS file not found!");
        }

        pageContent.setStyle(
                "-fx-background-color: #10121A;"
        );

        scrollPane.setStyle(
                "-fx-background: #10121A;" +
                        "-fx-background-color: #10121A;"
        );

        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        // Add scroll pane to the main content
        content.getChildren().add(scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
    }



    private void showReviews() {

        content.getChildren().clear();

        // Page heading
        Label title = new Label("Reviews");
        title.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 27px;" +
                        "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(
                "Review feedback and track the approval status of your projects."
        );
        subtitle.setStyle(
                "-fx-text-fill: " + MUTED + ";" +
                        "-fx-font-size: 13px;"
        );

        VBox heading = new VBox(8, title, subtitle);

        // Review summary cards
        HBox stats = new HBox(16);

        VBox pendingStat = createStat(
                "PENDING REVIEWS", "00", "Awaiting feedback"
        );

        VBox approvedStat = createStat(
                "APPROVED", "00", "Successfully approved"
        );

        VBox changesStat = createStat(
                "NEEDS CHANGES", "00", "Requires attention"
        );

        // Connect counters to their labels
        pendingCount = (Label) pendingStat.getChildren().get(1);
        approvedCount = (Label) approvedStat.getChildren().get(1);
        changesCount = (Label) changesStat.getChildren().get(1);

        stats.getChildren().add(pendingStat);
        stats.getChildren().add(approvedStat);
        stats.getChildren().add(changesStat);

        // Section heading
        Label sectionTitle = new Label("Recent Reviews");
        sectionTitle.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 19px;" +
                        "-fx-font-weight: bold;"
        );

        // Sample review cards
        VBox reviewsList = new VBox(15);

        // Clear previous cards before rebuilding the list
        reviewsListCards.clear();

        VBox review1 = createReviewCard(
                "Travel Memories",
                "Video Project",
                "Pending Review",
                "Waiting for reviewer feedback."
        );

        VBox review2 = createReviewCard(
                "Brand Identity",
                "Image Project",
                "Approved",
                "The design looks polished and consistent."
        );

        VBox review3 = createReviewCard(
                "Podcast Episode",
                "Audio Project",
                "Needs Changes",
                "Please adjust the audio levels."
        );

        // Store cards for updating the summary counters
        reviewsListCards.add(review1);
        reviewsListCards.add(review2);
        reviewsListCards.add(review3);

        reviewsList.getChildren().addAll(
                review1,
                review2,
                review3
        );

        // Set initial counter values
        updateReviewStats();

        content.getChildren().addAll(
                heading,
                stats,
                sectionTitle,
                reviewsList
        );
    }


    private void updateReviewStats() {

        int pending = 0;
        int approved = 0;
        int changes = 0;

        for (VBox card : reviewsListCards) {

            Label status = (Label) card.getChildren().get(2);

            switch (status.getText()) {
                case "Pending Review":
                    pending++;
                    break;

                case "Approved":
                    approved++;
                    break;

                case "Needs Changes":
                    changes++;
                    break;
            }
        }

        pendingCount.setText(String.format("%02d", pending));
        approvedCount.setText(String.format("%02d", approved));
        changesCount.setText(String.format("%02d", changes));
    }


    private VBox createReviewCard(
            String projectName,
            String projectType,
            String status,
            String feedback) {

        VBox card = new VBox(12);
        card.setPadding(new Insets(20));
        card.setStyle(cardStyle());

        Label name = new Label(projectName);
        name.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;"
        );

        Label type = new Label(projectType.toUpperCase());
        type.setStyle(sectionStyle());

        Label statusLabel = new Label(status);
        statusLabel.setPadding(new Insets(6, 10, 6, 10));

        statusLabel.setStyle(getReviewStatusStyle(status));

        Label feedbackLabel = new Label(feedback);
        feedbackLabel.setStyle(
                "-fx-text-fill: " + MUTED + ";" +
                        "-fx-font-size: 12px;"
        );

        // View Details button
        Button detailsButton = createEditorToolButton("View Details");

        // Review action buttons
        Button approveButton = actionButton("Approve");
        Button changesButton = createEditorToolButton("Request Changes");

        HBox reviewActions = new HBox(10);
        reviewActions.getChildren().addAll(
                approveButton,
                changesButton
        );

        // Approve action
        approveButton.setOnAction(e -> {

            statusLabel.setText("Approved");

            statusLabel.setStyle(getReviewStatusStyle("Approved"));

            feedbackLabel.setText("Approved successfully.");

            updateReviewStats();
        });

        // Request Changes action
        changesButton.setOnAction(e -> {

            TextInputDialog dialog = new TextInputDialog();

            dialog.setTitle("Request Changes");
            dialog.setHeaderText("Request changes for " + projectName);
            dialog.setContentText("Enter your feedback:");

            dialog.showAndWait().ifPresent(comment -> {

                if (!comment.trim().isEmpty()) {

                    statusLabel.setText("Needs Changes");

                    statusLabel.setStyle(getReviewStatusStyle("Needs Changes"));

                    feedbackLabel.setText(comment);

                    updateReviewStats();
                }
            });
        });

        // View Details action
        detailsButton.setOnAction(e -> {

            Alert alert = new Alert(Alert.AlertType.INFORMATION);

            alert.setTitle("Review Details");
            alert.setHeaderText(projectName);

            Label details = new Label(
                    "Project Type: " + projectType + "\n\n" +
                            "Review Status: " + statusLabel.getText() + "\n\n" +
                            "Reviewer Feedback:\n" + feedbackLabel.getText()
            );

            details.setStyle(
                    "-fx-text-fill: " + TEXT + ";" +
                            "-fx-font-size: 13px;"
            );

            details.setWrapText(true);
            details.setMinWidth(300);

            alert.getDialogPane().setContent(details);
            alert.getDialogPane().setStyle(
                    "-fx-background-color: " + PANEL + ";"
            );

            alert.showAndWait();
        });

        card.getChildren().addAll(
                name,
                type,
                statusLabel,
                feedbackLabel,
                detailsButton,
                reviewActions
        );

        return card;
    }

    private String getReviewStatusStyle(String status) {

        String backgroundColor;

        switch (status) {

            case "Pending Review":
                backgroundColor = "#66501F";
                break;

            case "Approved":
                backgroundColor = "#285C4B";
                break;

            case "Needs Changes":
                backgroundColor = "#8B3038";
                break;

            default:
                backgroundColor = "#444455";
        }

        return
                "-fx-background-color: " + backgroundColor + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 12;" +
                        "-fx-font-size: 10px;" +
                        "-fx-font-weight: bold;";
    }


    private VBox createProjectPageCard(ProjectItem project) {

        VBox card = new VBox(12);
        card.setPadding(new Insets(17));
        card.setPrefWidth(275);
        card.setMinWidth(220);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(cardStyle());

        // Preview area
        StackPane preview = new StackPane();
        preview.setPrefHeight(115);
        preview.setStyle(
                "-fx-background-color: " + project.color + ";" +
                        "-fx-background-radius: 9;"
        );

        Label previewIcon = new Label("✦");
        previewIcon.setStyle(
                "-fx-text-fill: white;" +
                        "-fx-font-size: 36px;"
        );

        preview.getChildren().add(previewIcon);

        Label type = new Label(project.type + " PROJECT");
        type.setStyle(sectionStyle());

        Label name = new Label(project.name);
        name.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;"
        );

        Label description = new Label(project.description);
        description.setWrapText(true);
        description.setMinHeight(35);
        description.setStyle(
                "-fx-text-fill: " + MUTED + ";" +
                        "-fx-font-size: 11px;"
        );

        Label status = new Label(project.status);
        status.setPadding(new Insets(6, 10, 6, 10));
        status.setStyle(
                "-fx-background-color: #29243F;" +
                        "-fx-text-fill: #C8BDFB;" +
                        "-fx-background-radius: 12;" +
                        "-fx-font-size: 10px;"
        );

        Label owner = new Label("Owner: " + project.owner);
        owner.setStyle(
                "-fx-text-fill: " + MUTED + ";" +
                        "-fx-font-size: 11px;"
        );

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        card.getChildren().addAll(
                preview,
                type,
                name,
                description,
                status,
                spacer,
                owner
        );

        card.setOnMouseClicked(e -> showProjectWorkspace(project));

        card.setStyle(
                cardStyle() +
                        "-fx-cursor: hand;"
        );

        return card;
    }


    private void showProjectWorkspace(ProjectItem project) {

        content.getChildren().clear();

        // Back button
        Button backButton = createEditorToolButton("← Back to Projects");
        backButton.setOnAction(e -> showProjects());

        // Project heading
        Label title = new Label(project.name);
        title.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 27px;" +
                        "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(project.description);
        subtitle.setStyle(
                "-fx-text-fill: " + MUTED + ";" +
                        "-fx-font-size: 13px;"
        );

        VBox heading = new VBox(8, title, subtitle);

        // Project information
        VBox information = new VBox(15);
        information.setPadding(new Insets(22));
        information.setStyle(cardStyle());

        Label infoTitle = new Label("Project Information");
        infoTitle.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 17px;" +
                        "-fx-font-weight: bold;"
        );

        Label type = new Label("Project Type: " + project.type);
        Label status = new Label("Status: " + project.status);
        Label owner = new Label("Project Owner: " + project.owner);

        for (Label label : List.of(type, status, owner)) {
            label.setStyle(
                    "-fx-text-fill: " + MUTED + ";" +
                            "-fx-font-size: 13px;"
            );
        }

        information.getChildren().addAll(
                infoTitle,
                type,
                status,
                owner
        );

        // Workspace sections
        // Collaborators section
        Label collaboratorsTitle = new Label("Collaborators");
        collaboratorsTitle.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;"
        );

        Label collaboratorsHint = new Label(
                "Manage project members and their permissions."
        );
        collaboratorsHint.setStyle("-fx-text-fill: " + MUTED + ";");

        TextField collaboratorInput = new TextField();

        ComboBox<String> roleSelector = new ComboBox<>();
        roleSelector.getItems().addAll(
                "Creator",
                "Reviewer",
                "Publisher"
        );
        roleSelector.setValue("Creator");
        roleSelector.setStyle(
                "-fx-background-color: #242837;" +
                        "-fx-text-fill: " + TEXT + ";"
        );

        collaboratorInput.setPromptText("Enter collaborator name...");
        collaboratorInput.setStyle(
                "-fx-background-color: #242837;" +
                        "-fx-text-fill: " + TEXT + ";" +
                        "-fx-prompt-text-fill: " + MUTED + ";"
        );

        VBox collaboratorList = new VBox(8);

        Button addCollaboratorButton = new Button("Add Collaborator");
        addCollaboratorButton.setStyle(
                "-fx-background-color: " + ACCENT + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;"
        );

        addCollaboratorButton.setOnAction(e -> {
            String name = collaboratorInput.getText().trim();

            if (name.isEmpty()) {
                return;
            }

            if (project.collaborators.contains(name)) {
                return;
            }

            project.collaborators.add(name);
            project.collaboratorRoles.put(name, roleSelector.getValue());
            collaboratorInput.clear();
            refreshCollaboratorList(project, collaboratorList);

        });

        HBox collaboratorInputRow = new HBox(
                10, collaboratorInput, roleSelector, addCollaboratorButton
        );
        collaboratorInputRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(collaboratorInput, Priority.ALWAYS);

        VBox collaboratorsSection = new VBox(
                15,
                collaboratorsTitle,
                collaboratorsHint,
                collaboratorInputRow,
                collaboratorList
        );

        collaboratorsSection.setPadding(new Insets(22));
        collaboratorsSection.setStyle(cardStyle());
        refreshCollaboratorList(project, collaboratorList);


        // Project Assets section
        Label assetsTitle = new Label("Project Assets");
        assetsTitle.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;"
        );

        Label assetsHint = new Label(
                "View and organize the media files used in this project."
        );
        assetsHint.setStyle("-fx-text-fill: " + MUTED + ";");

        ComboBox<AssetItem> assetSelector = new ComboBox<>();
        assetSelector.getItems().addAll(assetList);
        assetSelector.setPromptText("Select an asset...");
        assetSelector.setMaxWidth(Double.MAX_VALUE);

        assetSelector.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(AssetItem asset, boolean empty) {
                super.updateItem(asset, empty);

                if (empty || asset == null) {
                    setText(null);
                } else {
                    setText(asset.name + " (" + asset.type + ")");
                }
            }
        });

        assetSelector.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(AssetItem asset, boolean empty) {
                super.updateItem(asset, empty);

                if (empty || asset == null) {
                    setText("Select an asset...");
                } else {
                    setText(asset.name + " (" + asset.type + ")");
                }
            }
        });

        VBox projectAssetList = new VBox(8);

        Button addAssetButton = actionButton("+ Add Asset");

        addAssetButton.setOnAction(e -> {

            AssetItem selectedAsset = assetSelector.getValue();

            if (selectedAsset == null) {
                return;
            }

            if (project.assets.contains(selectedAsset)) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Asset Already Added");
                alert.setHeaderText(null);
                alert.setContentText(
                        "This asset is already assigned to the project."
                );
                alert.showAndWait();
                return;
            }

            project.assets.add(selectedAsset);

            refreshProjectAssetList(project, projectAssetList);

            assetSelector.setValue(null);
        });

        HBox assetInputRow = new HBox(10, assetSelector, addAssetButton);
        assetInputRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(assetSelector, Priority.ALWAYS);

        VBox assetsSection = new VBox(
                15,
                assetsTitle,
                assetsHint,
                assetInputRow,
                projectAssetList
        );

        assetsSection.setPadding(new Insets(22));
        assetsSection.setStyle(cardStyle());

        refreshProjectAssetList(project, projectAssetList);

        content.getChildren().addAll(
                backButton,
                heading,
                information,
                collaboratorsSection,
                assetsSection
        );
    }

    private void refreshProjectAssetList(
            ProjectItem project, VBox projectAssetList) {

        projectAssetList.getChildren().clear();

        if (project.assets.isEmpty()) {
            Label emptyLabel = new Label(
                    "No assets assigned to this project yet."
            );

            emptyLabel.setStyle(
                    "-fx-text-fill: " + MUTED + ";" +
                            "-fx-font-size: 12px;"
            );

            projectAssetList.getChildren().add(emptyLabel);
            return;
        }

        for (AssetItem asset : project.assets) {

            Label nameLabel = new Label(asset.name);
            nameLabel.setStyle(
                    "-fx-text-fill: " + TEXT + ";" +
                            "-fx-font-size: 13px;" +
                            "-fx-font-weight: bold;"
            );

            Label infoLabel = new Label(
                    asset.type + "  •  " + asset.size
            );
            infoLabel.setStyle(
                    "-fx-text-fill: " + MUTED + ";" +
                            "-fx-font-size: 11px;"
            );

            VBox assetInfo = new VBox(5, nameLabel, infoLabel);

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Button removeButton = new Button("Remove");
            removeButton.setStyle(
                    "-fx-background-color: #3A2630;" +
                            "-fx-text-fill: #E58A9A;" +
                            "-fx-background-radius: 6;" +
                            "-fx-cursor: hand;"
            );

            removeButton.setOnAction(e -> {
                project.assets.remove(asset);
                refreshProjectAssetList(project, projectAssetList);
            });

            HBox assetRow = new HBox(
                    10, assetInfo, spacer, removeButton
            );

            assetRow.setAlignment(Pos.CENTER_LEFT);
            assetRow.setPadding(new Insets(12));
            assetRow.setStyle(
                    "-fx-background-color: #242837;" +
                            "-fx-background-radius: 8;"
            );

            projectAssetList.getChildren().add(assetRow);
        }
    }

    private void refreshCollaboratorList(
            ProjectItem project, VBox collaboratorList) {

        collaboratorList.getChildren().clear();

        if (project.collaborators.isEmpty()) {
            Label emptyLabel = new Label("No collaborators added yet.");
            emptyLabel.setStyle("-fx-text-fill: " + MUTED + ";");

            collaboratorList.getChildren().add(emptyLabel);
            return;
        }

        for (String collaborator : project.collaborators) {

            Label nameLabel = new Label(collaborator);
            nameLabel.setStyle(
                    "-fx-text-fill: " + TEXT + ";" +
                            "-fx-font-size: 13px;"
            );

            ComboBox<String> roleSelector = new ComboBox<>();
            roleSelector.getItems().addAll(
                    "Creator",
                    "Reviewer",
                    "Publisher"
            );

            roleSelector.setValue(
                    project.collaboratorRoles.getOrDefault(
                            collaborator, "Creator"
                    )
            );

            roleSelector.setStyle(
                    "-fx-background-color: #242837;" +
                            "-fx-text-fill: " + TEXT + ";"
            );

            roleSelector.setOnAction(e -> {
                project.collaboratorRoles.put(
                        collaborator,
                        roleSelector.getValue()
                );
            });

            Button removeButton = new Button("Remove");
            removeButton.setStyle(
                    "-fx-background-color: #3A2630;" +
                            "-fx-text-fill: #E58A9A;" +
                            "-fx-background-radius: 6;" +
                            "-fx-cursor: hand;"
            );

            removeButton.setOnAction(e -> {
                project.collaborators.remove(collaborator);
                project.collaboratorRoles.remove(collaborator);

                refreshCollaboratorList(project, collaboratorList);
            });

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            HBox collaboratorRow = new HBox(
                    10, nameLabel, spacer, roleSelector, removeButton
            );

            collaboratorRow.setAlignment(Pos.CENTER_LEFT);
            collaboratorRow.setPadding(new Insets(10));
            collaboratorRow.setStyle(
                    "-fx-background-color: #242837;" +
                            "-fx-background-radius: 8;"
            );

            collaboratorList.getChildren().add(collaboratorRow);
        }
    }


    private void showNewProjectDialog() {

        Dialog<String> dialog = new Dialog<>();

        dialog.setTitle("Create New Project");
        dialog.setHeaderText("Start a new creative project");

        ButtonType createButton = new ButtonType(
                "Create Project",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                createButton,
                ButtonType.CANCEL
        );

        TextField nameField = new TextField();
        nameField.setPromptText("Enter project name");

        TextArea descriptionField = new TextArea();
        descriptionField.setPromptText("Describe your project...");
        descriptionField.setPrefRowCount(3);
        descriptionField.setWrapText(true);

        Label nameLabel = new Label("Project Name");
        nameLabel.setStyle("-fx-text-fill: " + TEXT + ";");

        Label descriptionLabel = new Label("Description");
        descriptionLabel.setStyle("-fx-text-fill: " + TEXT + ";");

        VBox form = new VBox(
                10,
                nameLabel,
                nameField,
                descriptionLabel,
                descriptionField
        );

        form.setPadding(new Insets(15));
        form.setStyle("-fx-background-color: " + BG + ";");

        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().setStyle(
                "-fx-background-color: " + PANEL + ";"
        );

        dialog.setResultConverter(button -> {
            if (button == createButton) {

                String name = nameField.getText().trim();

                if (name.isEmpty()) {
                    return null;
                }

                return name + "\n" + descriptionField.getText().trim();
            }

            return null;
        });

        dialog.showAndWait().ifPresent(result -> {

            String[] details = result.split("\n", 2);

            String name = details[0];
            String description = details.length > 1
                    ? details[1] : "";

            projectList.add(new ProjectItem(
                    name,
                    description.isEmpty()
                            ? "No description provided." : description,
                    "VIDEO",
                    "In Progress",
                    "Creator",
                    ACCENT
            ));

            showProjects();
        });
    }

    private void showUserAccounts() {

        content.getChildren().clear();

        Label heading = new Label("User Accounts");
        heading.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 26px;" +
                        "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(
                "Manage users and their roles across the studio."
        );
        subtitle.setStyle("-fx-text-fill: " + MUTED + ";");

        Button addUserButton = actionButton("+ Add User");
        addUserButton.setOnAction(e -> showAddUserDialog());

        VBox usersList = new VBox(10);

        // Add sample users only if the list is empty
        if (userList.isEmpty()) {
            userList.add(new UserItem(
                    "Sara", "sara@example.com", "Creator"
            ));
            userList.add(new UserItem(
                    "Alex Morgan", "alex@example.com", "Reviewer"
            ));
            userList.add(new UserItem(
                    "Jordan Lee", "jordan@example.com", "Publisher"
            ));
        }

        // Display users
        for (UserItem user : userList) {

            Label nameLabel = new Label(user.name);
            nameLabel.setStyle(
                    "-fx-text-fill: " + TEXT + ";" +
                            "-fx-font-size: 14px;" +
                            "-fx-font-weight: bold;"
            );

            Label emailLabel = new Label(user.email);
            emailLabel.setStyle("-fx-text-fill: " + MUTED + ";");

            ComboBox<String> roleSelector = new ComboBox<>();
            roleSelector.getItems().addAll(
                    "Creator",
                    "Reviewer",
                    "Publisher"
            );

            roleSelector.setValue(user.role);

            roleSelector.setOnAction(e -> {
                user.role = roleSelector.getValue();
            });

            VBox userInfo = new VBox(5, nameLabel, emailLabel);

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            HBox userRow = new HBox(
                    15, userInfo, spacer, roleSelector
            );

            userRow.setAlignment(Pos.CENTER_LEFT);
            userRow.setPadding(new Insets(15));
            userRow.setStyle(
                    "-fx-background-color: #242837;" +
                            "-fx-background-radius: 8;"
            );

            usersList.getChildren().add(userRow);
        }

        VBox accountsCard = new VBox(15, usersList);
        accountsCard.setPadding(new Insets(22));
        accountsCard.setStyle(cardStyle());

        content.getChildren().addAll(
                heading,
                subtitle,
                addUserButton,
                accountsCard
        );
    }

    private void showAddUserDialog() {

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Add User");
        dialog.setHeaderText("Create a new studio account");

        dialog.getDialogPane().getButtonTypes().addAll(
                ButtonType.OK,
                ButtonType.CANCEL
        );

        TextField nameField = new TextField();
        nameField.setPromptText("Enter full name");

        TextField emailField = new TextField();
        emailField.setPromptText("Enter email address");

        ComboBox<String> roleSelector = new ComboBox<>();
        roleSelector.getItems().addAll(
                "Creator",
                "Reviewer",
                "Publisher"
        );
        roleSelector.setValue("Creator");

        VBox form = new VBox(
                12,
                new Label("Full Name"),
                nameField,
                new Label("Email Address"),
                emailField,
                new Label("Role"),
                roleSelector
        );

        form.setPadding(new Insets(15));

        dialog.getDialogPane().setContent(form);

        dialog.showAndWait().ifPresent(response -> {

            if (response == ButtonType.OK) {

                String name = nameField.getText().trim();
                String email = emailField.getText().trim();
                String role = roleSelector.getValue();

                if (name.isEmpty() || email.isEmpty()) {
                    showAlert("Missing Information",
                            "Please enter both a name and an email.");
                    return;
                }

                if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
                    showAlert("Invalid Email",
                            "Please enter a valid email address.");
                    return;
                }

                for (UserItem user : userList) {
                    if (user.email.equalsIgnoreCase(email)) {
                        showAlert("Duplicate Email",
                                "An account with this email already exists.");
                        return;
                    }
                }

                userList.add(new UserItem(name, email, role));

                showUserAccounts();
            }
        });
    }

    private void showAlert(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.WARNING);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    private void showExports() {

        content.getChildren().clear();

        initializeSampleProjects();

        Label heading = new Label("Exports");
        heading.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 27px;" +
                        "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(
                "Render and manage your finished media projects."
        );
        subtitle.setStyle(
                "-fx-text-fill: " + MUTED + ";" +
                        "-fx-font-size: 13px;"
        );

        VBox headingBox = new VBox(8, heading, subtitle);

        // Export configuration card
        VBox configCard = new VBox(18);
        configCard.setPadding(new Insets(24));
        configCard.setStyle(cardStyle());

        Label configTitle = new Label("Export Configuration");
        configTitle.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;"
        );

        // Project selector
        Label projectLabel = new Label("Select Project");
        projectLabel.setStyle("-fx-text-fill: " + MUTED + ";");

        ComboBox<String> projectSelector = new ComboBox<>();

        for (ProjectItem project : projectList) {
            projectSelector.getItems().add(project.name);
        }

        projectSelector.setPromptText("Choose a project...");
        projectSelector.setMaxWidth(Double.MAX_VALUE);

        // Preset selector
        Label presetLabel = new Label("Export Preset");
        presetLabel.setStyle("-fx-text-fill: " + MUTED + ";");

        ComboBox<String> presetSelector = new ComboBox<>();

        presetSelector.getItems().addAll(
                "Social",
                "Web",
                "Archive"
        );

        presetSelector.setPromptText("Choose an export preset...");
        presetSelector.setMaxWidth(Double.MAX_VALUE);

        // Preset description
        Label presetDescription = new Label(
                "Select a preset to see its export settings."
        );

        presetDescription.setWrapText(true);
        presetDescription.setStyle(
                "-fx-text-fill: " + MUTED + ";" +
                        "-fx-font-size: 12px;"
        );

        presetSelector.setOnAction(e -> {

            String selectedPreset = presetSelector.getValue();

            switch (selectedPreset) {

                case "Social":
                    presetDescription.setText(
                            "Format: MP4 | Resolution: 1080p | Compression: Enabled"
                    );
                    break;

                case "Web":
                    presetDescription.setText(
                            "Format: MP4 | Optimized file size for web publishing."
                    );
                    break;

                case "Archive":
                    presetDescription.setText(
                            "High-quality output with minimal compression."
                    );
                    break;
            }
        });

        VBox jobsList = new VBox(12);

        VBox jobsCard = new VBox(18);
        jobsCard.setPadding(new Insets(24));
        jobsCard.setStyle(cardStyle());

        Label jobsTitle = new Label("Export Jobs");
        jobsTitle.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;"
        );

        jobsCard.getChildren().addAll(jobsTitle, jobsList);

        refreshExportJobs(jobsList);

        Button queueButton = actionButton("Queue Export");

        queueButton.setOnAction(e -> {

            String selectedProject = projectSelector.getValue();
            String selectedPreset = presetSelector.getValue();

            if (selectedProject == null || selectedPreset == null) {
                showAlert(
                        "Missing Information",
                        "Please select a project and an export preset."
                );
                return;
            }

            ExportJobItem job = new ExportJobItem(
                    selectedProject,
                    selectedPreset
            );

            exportJobs.add(job);

            refreshExportJobs(jobsList);

            showAlert(
                    "Export Queued",
                    selectedProject + " has been added to the export queue."
            );
        });

        configCard.getChildren().addAll(
                configTitle,
                projectLabel,
                projectSelector,
                presetLabel,
                presetSelector,
                presetDescription,
                queueButton
        );

        content.getChildren().addAll(
                headingBox,
                configCard,
                jobsCard
        );
    }

    private void refreshExportJobs(VBox jobsList) {

        jobsList.getChildren().clear();

        if (exportJobs.isEmpty()) {

            Label emptyLabel = new Label("No export jobs yet.");
            emptyLabel.setStyle("-fx-text-fill: " + MUTED + ";");

            jobsList.getChildren().add(emptyLabel);
            return;
        }

        for (ExportJobItem job : exportJobs) {

            VBox jobCard = new VBox(10);
            jobCard.setPadding(new Insets(15));
            jobCard.setStyle(
                    "-fx-background-color: #242438;" +
                            "-fx-background-radius: 10;"
            );

            Label projectLabel = new Label(job.projectName);
            projectLabel.setStyle(
                    "-fx-text-fill: " + TEXT + ";" +
                            "-fx-font-size: 14px;" +
                            "-fx-font-weight: bold;"
            );

            Label detailsLabel = new Label(
                    "Preset: " + job.preset +
                            "     |     Status: " + job.status +
                            "     |     Progress: " + job.progress + "%"
            );

            detailsLabel.setStyle(
                    "-fx-text-fill: " + MUTED + ";" +
                            "-fx-font-size: 12px;"
            );

            ProgressBar progressBar = new ProgressBar(
                    job.progress / 100.0
            );
            progressBar.setMaxWidth(Double.MAX_VALUE);

            Button startButton = actionButton("Start Export");

            startButton.setDisable(!job.status.equals("Queued"));

            startButton.setOnAction(e -> {

                job.status = "Running";
                refreshExportJobs(jobsList);

                Timeline exportTimeline = new Timeline(
                        new KeyFrame(Duration.millis(300), event -> {

                            job.progress += 10;

                            if (job.progress >= 100) {
                                job.progress = 100;
                                job.status = "Completed";

                                switch (job.preset) {

                                    case "Social":
                                        job.outputSummary =
                                                "Output: MP4 | Resolution: 1080p | Compressed";
                                        break;

                                    case "Web":
                                        job.outputSummary =
                                                "Output: MP4 | Optimized for web publishing";
                                        break;

                                    case "Archive":
                                        job.outputSummary =
                                                "Output: High quality | Minimal compression";
                                        break;
                                }
                            }

                            refreshExportJobs(jobsList);
                        })
                );

                exportTimeline.setCycleCount(10);
                exportTimeline.play();
            });

            Button errorButton = actionButton("Simulate Error");

            errorButton.setDisable(!job.status.equals("Queued"));

            errorButton.setOnAction(e -> {

                job.status = "Failed";

                job.errorMessage =
                        "Export failed: Simulated rendering error. Please try again.";

                refreshExportJobs(jobsList);
            });

            HBox actionButtons = new HBox(8, startButton, errorButton);

            jobCard.getChildren().addAll(
                    projectLabel,
                    detailsLabel,
                    progressBar,
                    actionButtons
            );

            if (job.status.equals("Completed")) {

                Label summaryLabel = new Label(job.outputSummary);

                summaryLabel.setWrapText(true);
                summaryLabel.setStyle(
                        "-fx-text-fill: #75C99B;" +
                                "-fx-font-size: 12px;"
                );

                jobCard.getChildren().add(summaryLabel);
            }

            if (job.status.equals("Failed")) {

                Label errorLabel = new Label(job.errorMessage);

                errorLabel.setWrapText(true);
                errorLabel.setStyle(
                        "-fx-text-fill: #E87979;" +
                                "-fx-font-size: 12px;"
                );

                jobCard.getChildren().add(errorLabel);
            }

            jobsList.getChildren().add(jobCard);
        }
    }

    private void showPlaceholder(String page) {

        content.getChildren().clear();

        Label title = new Label(page);
        title.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 27px;" +
                        "-fx-font-weight: bold;"
        );

        Label description = new Label(
                "This workspace will be implemented in the next step."
        );
        description.setStyle(
                "-fx-text-fill: " + MUTED + ";" +
                        "-fx-font-size: 13px;"
        );

        content.getChildren().addAll(title, description);
    }



    private void showMediaLibrary() {

        content.getChildren().clear();

        // Page heading
        Label title = new Label("Media Library");
        title.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(
                "Manage and organize your images, videos, audio and text assets."
        );
        subtitle.setStyle(
                "-fx-text-fill: " + MUTED + ";" +
                        "-fx-font-size: 13px;"
        );

        // Import button
        Button importButton = actionButton("+ Import Media");

        HBox heading = new HBox(15);
        heading.setAlignment(Pos.CENTER_LEFT);

        VBox headingText = new VBox(7, title, subtitle);

        Region headingSpacer = new Region();
        HBox.setHgrow(headingSpacer, Priority.ALWAYS);

        heading.getChildren().addAll(
                headingText, headingSpacer, importButton
        );

        // Search field
        TextField searchField = new TextField();
        searchField.setPromptText("Search media...");
        searchField.setPrefWidth(280);
        searchField.setStyle(
                "-fx-background-color: " + PANEL + ";" +
                        "-fx-text-fill: " + TEXT + ";" +
                        "-fx-prompt-text-fill: " + MUTED + ";" +
                        "-fx-background-radius: 8px;" +
                        "-fx-border-color: #393448;" +
                        "-fx-border-radius: 8px;" +
                        "-fx-padding: 10px;"
        );

        // Type filter
        ComboBox<String> typeFilter = new ComboBox<>();
        typeFilter.getItems().addAll(
                "All Types", "IMAGE", "VIDEO", "AUDIO", "TEXT"
        );
        typeFilter.setValue("All Types");
        typeFilter.setPrefWidth(170);

        HBox filters = new HBox(12, searchField, typeFilter);
        filters.setAlignment(Pos.CENTER_LEFT);

        // Media grid
        GridPane mediaGrid = new GridPane();
        mediaGrid.setHgap(20);
        mediaGrid.setVgap(20);

        // Sample assets (added only once)
        if (assetList.isEmpty()) {

            assetList.add(new AssetItem(
                    "Summer Beach.jpg", "IMAGE", "2.4 MB", ""
            ));

            assetList.add(new AssetItem(
                    "Travel Vlog.mp4", "VIDEO", "145 MB", ""
            ));

            assetList.add(new AssetItem(
                    "Background Music.mp3", "AUDIO", "8.6 MB", ""
            ));

            assetList.add(new AssetItem(
                    "Video Script.txt", "TEXT", "12 KB", ""
            ));
        }

        // Create cards from the shared asset list
        List<VBox> assetCards = new ArrayList<>();

        for (AssetItem asset : assetList) {

            String icon = switch (asset.type) {
                case "IMAGE" -> "🖼";
                case "VIDEO" -> "🎬";
                case "AUDIO" -> "🎵";
                case "TEXT" -> "📄";
                default -> "📁";
            };

            assetCards.add(createAssetCard(
                    icon, asset.name, asset.type, asset.size
            ));
        }

        // Search and filter functionality
        Runnable applyFilters = () -> {

            String search = searchField.getText() == null
                    ? "" : searchField.getText().toLowerCase().trim();

            String selectedType = typeFilter.getValue();

            // Clear the old grid positions
            mediaGrid.getChildren().clear();

            int column = 0;
            int row = 0;

            // Add only matching cards
            for (VBox card : assetCards) {

                Label fileName = (Label) card.getChildren().get(1);
                String name = fileName.getText().toLowerCase();

                String type = (String) card.getUserData();

                boolean matchesSearch = name.contains(search);

                boolean matchesType =
                        selectedType.equals("All Types")
                                || type.equals(selectedType);

                if (matchesSearch && matchesType) {

                    mediaGrid.add(card, column, row);

                    column++;

                    // Three cards per row
                    if (column == 3) {
                        column = 0;
                        row++;
                    }
                }
            }
        };

        // Apply filters when searching
        searchField.textProperty().addListener(
                (obs, oldValue, newValue) -> applyFilters.run()
        );

        // Apply filters when changing type
        typeFilter.setOnAction(e -> applyFilters.run());

        // Initial grid layout
        applyFilters.run();

        // Import button handler
        importButton.setOnAction(e ->
                importMedia(assetCards, applyFilters)
        );

        // ScrollPane for the media grid
        ScrollPane mediaScroll = new ScrollPane(mediaGrid);
        mediaScroll.setFitToWidth(true);
        mediaScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        mediaScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        mediaScroll.setStyle(
                "-fx-background: #10121A;" +
                        "-fx-background-color: #10121A;"
        );

        VBox.setVgrow(mediaScroll, Priority.ALWAYS);

        // Add everything to the page
        content.getChildren().addAll(
                heading, filters, mediaScroll
        );
    }


    private void importMedia(List<VBox> assetCards, Runnable applyFilters) {

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Import Media");

        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter(
                        "All Media Files",
                        "*.png", "*.jpg", "*.jpeg", "*.gif",
                        "*.mp4", "*.mov", "*.avi",
                        "*.mp3", "*.wav",
                        "*.txt"
                ),
                new FileChooser.ExtensionFilter(
                        "All Files", "*.*"
                )
        );

        List<File> selectedFiles = fileChooser.showOpenMultipleDialog(
                content.getScene().getWindow()
        );

        if (selectedFiles == null) {
            return;
        }

        for (File file : selectedFiles) {

            // Detect file type
            String type = getMediaType(file);

            // Reject unsupported formats
            if (type == null) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Unsupported File");
                alert.setHeaderText("Cannot import this file");
                alert.setContentText(
                        file.getName() + " is not a supported media format."
                );
                alert.showAndWait();
                continue;
            }

            // Select icon based on file type
            String icon;

            switch (type) {
                case "IMAGE":
                    icon = "🖼";
                    break;
                case "VIDEO":
                    icon = "🎬";
                    break;
                case "AUDIO":
                    icon = "🎵";
                    break;
                case "TEXT":
                    icon = "📄";
                    break;
                default:
                    icon = "📁";
                    break;
            }

            // Get file information
            String fileName = file.getName();
            String fileSize = formatFileSize(file.length());
            String filePath = file.getAbsolutePath();

            // Save the asset in the shared list
            AssetItem asset = new AssetItem(
                    fileName,
                    type,
                    fileSize,
                    filePath
            );

            assetList.add(asset);

            // Create the asset card
            VBox card = createAssetCard(
                    icon,
                    fileName,
                    type,
                    fileSize
            );

            // Display actual image preview for image files
            if (type.equals("IMAGE")) {

                try {
                    VBox previewBox = (VBox) card.getChildren().get(0);

                    Image image = new Image(
                            file.toURI().toString(),
                            184, 115, true, true
                    );

                    ImageView imageView = new ImageView(image);
                    imageView.setFitWidth(184);
                    imageView.setFitHeight(115);
                    imageView.setPreserveRatio(true);

                    previewBox.getChildren().clear();
                    previewBox.getChildren().add(imageView);

                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }

            // Add the card to the displayed asset cards
            assetCards.add(card);
        }

        // Refresh the grid and apply current filters
        applyFilters.run();
    }


    private VBox createAssetCard(String icon, String name,
                                 String type, String size) {

        VBox card = new VBox(12);
        card.setUserData(type);

        card.setPadding(new Insets(18));
        card.setPrefWidth(220);
        card.setStyle(
                "-fx-background-color: " + PANEL + ";" +
                        "-fx-background-radius: 12px;" +
                        "-fx-border-color: #292D3A;" +
                        "-fx-border-radius: 12px;"
        );

        Label preview = new Label(icon);
        preview.setStyle("-fx-font-size: 42px;");

        VBox previewBox = new VBox(preview);
        previewBox.setAlignment(Pos.CENTER);
        previewBox.setPrefHeight(115);
        previewBox.setMaxWidth(Double.MAX_VALUE);
        previewBox.setStyle(
                "-fx-background-color: #222536;" +
                        "-fx-background-radius: 8px;"
        );

        Label fileName = new Label(name);
        fileName.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;"
        );

        Label fileInfo = new Label(type + "  •  " + size);
        fileInfo.setStyle(
                "-fx-text-fill: " + MUTED + ";" +
                        "-fx-font-size: 11px;"
        );

        card.getChildren().addAll(
                previewBox, fileName, fileInfo
        );

        return card;
    }


    private String getMediaType(File file) {

        String name = file.getName().toLowerCase();

        if (name.endsWith(".png") ||
                name.endsWith(".jpg") ||
                name.endsWith(".jpeg") ||
                name.endsWith(".gif")) {
            return "IMAGE";
        }

        if (name.endsWith(".mp4") ||
                name.endsWith(".mov") ||
                name.endsWith(".avi")) {
            return "VIDEO";
        }

        if (name.endsWith(".mp3") ||
                name.endsWith(".wav") ||
                name.endsWith(".aac")) {
            return "AUDIO";
        }

        if (name.endsWith(".txt")) {
            return "TEXT";
        }

        return null;
    }

    private String formatFileSize(long bytes) {

        if (bytes < 1024) {
            return bytes + " B";
        }

        if (bytes < 1024 * 1024) {
            return String.format("%.1f KB", bytes / 1024.0);
        }

        return String.format(
                "%.1f MB",
                bytes / (1024.0 * 1024.0)
        );
    }


    private void showEditor() {
        content.getChildren().clear();

        // Page heading
        Label title = new Label("Editor");
        title.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 26px;" +
                        "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(
                "Edit your media, arrange clips, and create your composition."
        );
        subtitle.setStyle("-fx-text-fill: " + MUTED + ";");

        VBox heading = new VBox(8, title, subtitle);
        heading.setMinHeight(Region.USE_PREF_SIZE);


        HBox editorToolbar = new HBox(12);
        editorToolbar.setAlignment(Pos.CENTER_LEFT);
        editorToolbar.setPadding(new Insets(12, 16, 12, 16));
        editorToolbar.setStyle(
                "-fx-background-color: " + PANEL + ";" +
                        "-fx-background-radius: 10px;"
        );

        Label projectName = new Label("Summer Campaign");
        projectName.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;"
        );

        Button undoButton = createEditorToolButton("↶  Undo");
        Button redoButton = createEditorToolButton("↷  Redo");

        Region toolbarSpacer = new Region();
        HBox.setHgrow(toolbarSpacer, Priority.ALWAYS);

        Button playButton = createEditorToolButton("▶  Play");

        Label durationLabel = new Label("00:00 / 00:30");
        durationLabel.setStyle(
                "-fx-text-fill: " + MUTED + ";" +
                        "-fx-font-size: 12px;"
        );

        editorToolbar.getChildren().addAll(
                projectName,
                undoButton,
                redoButton,
                toolbarSpacer,
                playButton,
                durationLabel
        );


        // Main editing workspace
        VBox editorWorkspace = new VBox(15);
        editorWorkspace.setPadding(new Insets(15));
        editorWorkspace.setStyle(
                "-fx-background-color: " + PANEL + ";" +
                        "-fx-background-radius: 14px;"
        );
        editorWorkspace.setStyle(
                "-fx-background-color: " + PANEL + ";" +
                        "-fx-background-radius: 14px;"
        );
        editorWorkspace.setMinHeight(Region.USE_PREF_SIZE);
        editorWorkspace.setMaxWidth(Double.MAX_VALUE);

        // Preview area
        VBox previewArea = new VBox(12);
        previewArea.setAlignment(Pos.CENTER);
        previewArea.setStyle(
                "-fx-background-color: #10121A;" +
                        "-fx-background-radius: 10px;"
        );
        previewArea.setMinHeight(280);

        Label previewIcon = new Label("▶");
        previewIcon.setStyle(
                "-fx-text-fill: " + ACCENT + ";" +
                        "-fx-font-size: 48px;"
        );

        Label previewText = new Label("Media Preview");
        previewText.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;"
        );

        Label previewHint = new Label(
                "Select a clip from your timeline to preview it here."
        );
        previewHint.setStyle("-fx-text-fill: " + MUTED + ";");

        previewArea.getChildren().addAll(
                previewIcon, previewText, previewHint
        );


        // Editing tools panel
        VBox toolsPanel = new VBox(15);
        toolsPanel.setPadding(new Insets(18));
        toolsPanel.setPrefWidth(200);
        toolsPanel.setStyle(
                "-fx-background-color: #191C28;" +
                        "-fx-background-radius: 10px;"
        );

        Label toolsTitle = new Label("Editing Tools");
        toolsTitle.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;"
        );

        Label transformLabel = new Label("TRANSFORM");
        transformLabel.setStyle(
                "-fx-text-fill: " + MUTED + ";" +
                        "-fx-font-size: 10px;" +
                        "-fx-font-weight: bold;"
        );

        Button cropButton = createEditorToolButton("Crop");
        Button rotateButton = createEditorToolButton("Rotate");

        Label audioLabel = new Label("AUDIO");
        audioLabel.setStyle(
                "-fx-text-fill: " + MUTED + ";" +
                        "-fx-font-size: 10px;" +
                        "-fx-font-weight: bold;"
        );

        Button volumeButton = createEditorToolButton("Adjust Volume");

        Label overlayLabel = new Label("OVERLAYS & EFFECTS");
        overlayLabel.setStyle(
                "-fx-text-fill: " + MUTED + ";" +
                        "-fx-font-size: 10px;" +
                        "-fx-font-weight: bold;"
        );

        Button textButton = createEditorToolButton("Text Overlay");
        Button effectsButton = createEditorToolButton("Effects");

        toolsPanel.getChildren().addAll(
                toolsTitle,
                transformLabel,
                cropButton,
                rotateButton,
                audioLabel,
                volumeButton,
                overlayLabel,
                textButton,
                effectsButton
        );


        // Timeline section
        VBox timeline = new VBox(12);
        timeline.setPadding(new Insets(15, 20, 20, 20));
        timeline.setStyle(
                "-fx-background-color: #151824;" +
                        "-fx-background-radius: 10px;"
        );

        // Timeline heading
        Label timelineTitle = new Label("Timeline");
        timelineTitle.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;"
        );

        // Time ruler
        HBox ruler = new HBox(45);
        ruler.setPadding(new Insets(5, 0, 5, 90));

        for (String time : new String[]{
                "00:00", "00:05", "00:10", "00:15", "00:20"
        }) {
            Label timeLabel = new Label(time);
            timeLabel.setStyle(
                    "-fx-text-fill: " + MUTED + ";" +
                            "-fx-font-size: 11px;"
            );
            ruler.getChildren().add(timeLabel);
        }

        // Video track
        HBox videoTrack = createTimelineTrack(
                "Video 1", "Summer Beach", "#7562C7", 220
        );

        // Audio track
        HBox audioTrack = createTimelineTrack(
                "Audio 1", "Background Music", "#3D8B83", 300
        );

        // Text track
        HBox textTrack = createTimelineTrack(
                "Text 1", "Title Overlay", "#B77A4D", 160
        );

        timeline.getChildren().addAll(
                timelineTitle,
                ruler,
                videoTrack,
                audioTrack,
                textTrack
        );

        HBox upperWorkspace = new HBox(15);
        upperWorkspace.setAlignment(Pos.TOP_LEFT);

        upperWorkspace.setMinHeight(320);
        upperWorkspace.setMaxWidth(Double.MAX_VALUE);

        VBox.setVgrow(upperWorkspace, Priority.ALWAYS);

        timeline.setMinHeight(190);
        timeline.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(previewArea, Priority.ALWAYS);
        previewArea.setMaxWidth(Double.MAX_VALUE);

        toolsPanel.setPrefWidth(210);
        toolsPanel.setMinWidth(210);

        upperWorkspace.getChildren().addAll(
                previewArea,
                toolsPanel
        );

        editorWorkspace.getChildren().addAll(
                upperWorkspace,
                timeline
        );

        content.getChildren().addAll(
                heading,
                editorToolbar,
                editorWorkspace
        );
    }


    private Button createEditorToolButton(String text) {
        Button button = new Button(text);

        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(10, 12, 10, 12));

        button.setStyle(
                "-fx-background-color: #25293A;" +
                        "-fx-background-radius: 7px;" +
                        "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 12px;" +
                        "-fx-cursor: hand;"
        );

        return button;
    }



    private HBox createTimelineTrack(
            String trackName,
            String clipName,
            String clipColor,
            double clipWidth) {

        HBox track = new HBox(10);
        track.setAlignment(Pos.CENTER_LEFT);

        Label name = new Label(trackName);
        name.setPrefWidth(80);
        name.setStyle(
                "-fx-text-fill: " + MUTED + ";" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;"
        );

        Label clip = new Label(clipName);
        clip.setPrefWidth(clipWidth);
        clip.setPrefHeight(32);
        clip.setAlignment(Pos.CENTER_LEFT);
        clip.setPadding(new Insets(0, 10, 0, 10));
        clip.setStyle(
                "-fx-background-color: " + clipColor + ";" +
                        "-fx-background-radius: 5px;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;"
        );

        track.getChildren().addAll(name, clip);

        return track;
    }



    public static void main(String[] args) {
        launch(args);
    }
}
