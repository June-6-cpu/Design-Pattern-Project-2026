
package com.digitalmedia;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.control.Slider;
import javafx.stage.Stage;
import javafx.stage.FileChooser;
import javafx.scene.layout.Region;
import javafx.scene.layout.Pane;
import javafx.scene.control.Tooltip;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import javafx.scene.control.ProgressBar;

import com.digitalmedia.studio.DigitalMediaStudio;
import com.digitalmedia.model.Role;
import com.digitalmedia.model.User;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import javax.imageio.ImageIO;

import com.digitalmedia.Command.Editor;
import com.digitalmedia.Command.CropCommand;
import com.digitalmedia.Command.RotateCommand;
import com.digitalmedia.Command.ApplyEffectCommand;
import com.digitalmedia.Command.AddTextCommand;
import com.digitalmedia.Decorator.OriginalMedia;
import com.digitalmedia.Decorator.Rendering.ImageRenderer;
import com.digitalmedia.export.ExportJob;
import com.digitalmedia.export.ExportStatus;

import com.digitalmedia.export.ExportJob;
import com.digitalmedia.export.ExportStatus;
import com.digitalmedia.export.SocialExportStrategy;
import com.digitalmedia.export.WebExportStrategy;
import com.digitalmedia.export.ArchiveExportStrategy;
import com.digitalmedia.export.ProjectExportInfo;
import com.digitalmedia.export.ProgressObserver;
import com.digitalmedia.export.NotificationObserver;
import com.digitalmedia.export.JobHistoryObserver;

import com.digitalmedia.assets.Asset;
import com.digitalmedia.importers.ImageImporter;
import com.digitalmedia.importers.VideoImporter;
import com.digitalmedia.importers.AudioImporter;
import com.digitalmedia.importers.TextImporter;

import com.digitalmedia.composition.CompositionManager;
import com.digitalmedia.composition.Track;
import com.digitalmedia.composition.Layer;
import com.digitalmedia.composition.Clip;

import java.util.LinkedHashMap;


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
    private final DigitalMediaStudio studio = new DigitalMediaStudio();
    private Editor activeEditor;
    private ImageView editorPreview;
    private MediaView editorVideoPreview;
    private MediaPlayer activeMediaPlayer;
    // Timeline-driven preview players are separate from the standalone media player.
    private MediaPlayer timelineVideoPlayer;
    private MediaPlayer timelineAudioPlayer;
    private Clip timelineVideoClip;
    private Clip timelineAudioClip;
    private boolean timelineIsPlaying;
    private Timeline timelinePlaybackClock;
    private Slider timelinePlayheadSlider;
    private Label timelinePlayheadLabel;
    private StackPane editorPreviewPane;
    private Button sharedPlayButton;
    private Button sharedPauseButton;
    private Button sharedStopButton;
    private boolean timelineMode;
    private TreeView<String> compositionTree;
    private final Map<Clip, TreeItem<String>> compositionTreeClipItems = new LinkedHashMap<>();
    private boolean syncingTreeAndTimeline;
    private Label editorAudioPreviewLabel;
    private Slider editorSeekSlider;
    private Slider editorVolumeSlider;
    private Label volumeLabel;
    private Label editorStatus;
    private final ImageRenderer imageRenderer = new ImageRenderer();
    private File currentImageFile;
    // Composite Pattern: editor timeline
    private CompositionManager compositionManager;
    private com.digitalmedia.composition.Scene editorScene;

    private final Map<String, Layer> timelineLayers = new LinkedHashMap<>();
    private final Map<Clip, Layer> timelineClipLayers = new LinkedHashMap<>();

    private VBox timelineContainer;
    private HBox timelineTransport;
    private ComboBox<AssetItem> timelineMediaSelector;
    private ComboBox<Clip> timelineClipSelector;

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
        String id;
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
            this(null, name, description, type, status, owner, color);
        }

        ProjectItem(String id, String name, String description, String type,
                    String status, String owner, String color) {
            this.id = id;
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

        // Load projects from the backend
        projectList.clear();

        for (var project : studio.getAllProjects()) {

            projectList.add(new ProjectItem(
                    project.getId(),
                    project.getName(),
                    project.getDescription(),
                    "VIDEO",
                    "In Progress",
                    project.getOwner().getName(),
                    ACCENT
            ));
        }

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

        Label title = new Label("Reviews");
        title.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 27px;" +
                        "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(
                "Review feedback and track the approval status of your projects."
        );
        subtitle.setStyle("-fx-text-fill: " + MUTED + ";");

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

        pendingCount = (Label) pendingStat.getChildren().get(1);
        approvedCount = (Label) approvedStat.getChildren().get(1);
        changesCount = (Label) changesStat.getChildren().get(1);

        stats.getChildren().addAll(
                pendingStat, approvedStat, changesStat
        );

        Label sectionTitle = new Label("Project Reviews");
        sectionTitle.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 19px;" +
                        "-fx-font-weight: bold;"
        );

        VBox reviewsList = new VBox(15);
        reviewsListCards.clear();

        for (var project : studio.getAllProjects()) {

            String status = "Not Submitted";
            String feedback = "This project has not been submitted for review.";

            try {
                var workflow = studio.getReviewWorkflow(project.getId());
                status = workflow.getState().name();

                if (!workflow.getComments().isEmpty()) {
                    feedback = String.join("\n", workflow.getComments());
                }

            } catch (IllegalArgumentException ignored) {
                // No review workflow exists yet.
            }

            VBox card = new VBox(12);
            card.setPadding(new Insets(20));
            card.setStyle(cardStyle());

            Label name = new Label(project.getName());
            name.setStyle(
                    "-fx-text-fill: " + TEXT + ";" +
                            "-fx-font-size: 16px;" +
                            "-fx-font-weight: bold;"
            );

            Label owner = new Label(
                    "Created by: " + project.getOwner().getName()
            );
            owner.setStyle("-fx-text-fill: " + MUTED + ";");

            Label statusLabel = new Label(status);
            statusLabel.setPadding(new Insets(6, 10, 6, 10));
            statusLabel.setStyle(getReviewStatusStyle(status));

            Label feedbackLabel = new Label(feedback);
            feedbackLabel.setWrapText(true);
            feedbackLabel.setStyle("-fx-text-fill: " + MUTED + ";");

            Button submitButton = actionButton("Submit for Review");
            Button approveButton = actionButton("Approve");
            Button rejectButton = createEditorToolButton("Request Changes");
            Button publishButton = actionButton("Publish");

            HBox actions = new HBox(10);

            List<User> users = studio.getAllUsers();

            User creator = project.getOwner();

            User reviewer = users.stream()
                    .filter(u -> u.getRole() == Role.REVIEWER)
                    .findFirst()
                    .orElse(null);

            User publisher = users.stream()
                    .filter(u -> u.getRole() == Role.PUBLISHER)
                    .findFirst()
                    .orElse(null);

            submitButton.setOnAction(e -> {
                try {
                    studio.createReviewWorkflow(
                            project.getId(), creator.getId()
                    );

                    studio.submitForReview(
                            project.getId(), creator.getId()
                    );

                    showReviews();

                } catch (RuntimeException ex) {
                    showAlert("Unable to Submit Project", ex.getMessage());
                }
            });

            approveButton.setOnAction(e -> {
                if (reviewer == null) {
                    showAlert(
                            "No Reviewer Account",
                            "Register a user with the Reviewer role first."
                    );
                    return;
                }

                try {
                    studio.approveProject(
                            project.getId(),
                            reviewer.getId(),
                            "Approved successfully."
                    );

                    showReviews();

                } catch (RuntimeException ex) {
                    showAlert("Unable to Approve Project", ex.getMessage());
                }
            });

            rejectButton.setOnAction(e -> {
                if (reviewer == null) {
                    showAlert(
                            "No Reviewer Account",
                            "Register a user with the Reviewer role first."
                    );
                    return;
                }

                TextInputDialog dialog = new TextInputDialog();
                dialog.setTitle("Request Changes");
                dialog.setHeaderText("Feedback for " + project.getName());
                dialog.setContentText("Enter the required changes:");

                dialog.showAndWait().ifPresent(comment -> {
                    if (comment.isBlank()) {
                        showAlert(
                                "Missing Feedback",
                                "Please enter feedback before requesting changes."
                        );
                        return;
                    }

                    try {
                        studio.rejectProject(
                                project.getId(),
                                reviewer.getId(),
                                comment
                        );

                        showReviews();

                    } catch (RuntimeException ex) {
                        showAlert("Unable to Request Changes", ex.getMessage());
                    }
                });
            });

            publishButton.setOnAction(e -> {
                if (publisher == null) {
                    showAlert(
                            "No Publisher Account",
                            "Register a user with the Publisher role first."
                    );
                    return;
                }

                try {
                    studio.publishProject(
                            project.getId(), publisher.getId()
                    );

                    showReviews();

                } catch (RuntimeException ex) {
                    showAlert("Unable to Publish Project", ex.getMessage());
                }
            });

            if (status.equals("Not Submitted") || status.equals("REJECTED")) {
                actions.getChildren().add(submitButton);
            } else if (status.equals("PENDING_REVIEW")) {
                actions.getChildren().addAll(approveButton, rejectButton);
            } else if (status.equals("APPROVED")) {
                actions.getChildren().add(publishButton);
            }

            card.getChildren().addAll(
                    name, owner, statusLabel, feedbackLabel, actions
            );

            reviewsList.getChildren().add(card);
            reviewsListCards.add(card);
        }

        if (reviewsList.getChildren().isEmpty()) {
            Label empty = new Label("No projects have been created yet.");
            empty.setStyle("-fx-text-fill: " + MUTED + ";");
            reviewsList.getChildren().add(empty);
        }

        updateReviewStats();

        content.getChildren().addAll(
                new VBox(8, title, subtitle),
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
                case "PENDING_REVIEW":
                    pending++;
                    break;

                case "APPROVED":
                    approved++;
                    break;

                case "REJECTED":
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
                showAlert("Missing Collaborator", "Enter a collaborator name.");
                return;
            }

            // Find the collaborator in registered accounts
            User collaboratorUser = studio.getAllUsers().stream()
                    .filter(user -> user.getName().equalsIgnoreCase(name))
                    .findFirst()
                    .orElse(null);

            if (collaboratorUser == null) {
                showAlert(
                        "User Not Found",
                        "Register this user in Accounts before assigning them."
                );
                return;
            }

            // Ensure the selected role matches the registered account's role
            Role selectedRole = Role.valueOf(
                    roleSelector.getValue().toUpperCase()
            );

            if (collaboratorUser.getRole() != selectedRole) {
                showAlert(
                        "Role Mismatch",
                        "This user's registered role is "
                                + collaboratorUser.getRole()
                                + ". Select that role instead."
                );
                return;
            }

            // Find the project owner
            User projectOwner = studio.getAllUsers().stream()
                    .filter(user -> user.getName().equalsIgnoreCase(project.owner))
                    .findFirst()
                    .orElse(null);

            if (projectOwner == null) {
                showAlert("Owner Not Found", "The project owner account could not be found.");
                return;
            }

            try {
                // Assign collaborator through the backend
                studio.assignCollaborator(
                        project.id,
                        projectOwner.getId(),
                        collaboratorUser.getId()
                );

                project.collaborators.add(collaboratorUser.getName());
                project.collaboratorRoles.put(
                        collaboratorUser.getName(),
                        collaboratorUser.getRole().name().substring(0, 1)
                                + collaboratorUser.getRole().name().substring(1).toLowerCase()
                );

                collaboratorInput.clear();
                refreshCollaboratorList(project, collaboratorList);

            } catch (RuntimeException ex) {
                showAlert("Unable to Assign Collaborator", ex.getMessage());
            }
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
                showAlert("No Asset Selected", "Select an asset to add.");
                return;
            }

            if (selectedAsset.path == null || selectedAsset.path.isBlank()) {
                showAlert(
                        "Sample Asset",
                        "This is a sample item. Import a real media file first."
                );
                return;
            }

            if (project.assets.contains(selectedAsset)) {
                showAlert(
                        "Asset Already Added",
                        "This asset is already assigned to the project."
                );
                return;
            }

            try {
                User projectOwner = studio.getAllUsers().stream()
                        .filter(user -> user.getName().equalsIgnoreCase(project.owner))
                        .findFirst()
                        .orElseThrow(() ->
                                new IllegalStateException("Project owner account not found."));

                // Import and attach the asset through the backend
                studio.importAsset(
                        project.id,
                        projectOwner.getId(),
                        selectedAsset.path
                );

                project.assets.add(selectedAsset);
                refreshProjectAssetList(project, projectAssetList);
                assetSelector.setValue(null);

            } catch (RuntimeException ex) {
                showAlert("Unable to Import Asset", ex.getMessage());
            }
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

        try {
            User projectOwner = studio.getAllUsers().stream()
                    .filter(user -> user.getName().equalsIgnoreCase(project.owner))
                    .findFirst()
                    .orElseThrow(() ->
                            new IllegalStateException("Project owner account not found."));

            // Always reload collaborators from the backend
            var backendProject = studio.getProject(
                    project.id,
                    projectOwner.getId()
            );

            project.collaborators.clear();
            project.collaboratorRoles.clear();

            for (User user : backendProject.getCollaborators()) {
                project.collaborators.add(user.getName());

                String role = user.getRole().name();
                role = role.substring(0, 1)
                        + role.substring(1).toLowerCase();

                project.collaboratorRoles.put(user.getName(), role);
            }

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

                Label roleLabel = new Label(
                        project.collaboratorRoles.get(collaborator)
                );
                roleLabel.setStyle(
                        "-fx-text-fill: " + MUTED + ";" +
                                "-fx-font-size: 12px;"
                );

                Button removeButton = new Button("Remove");
                removeButton.setStyle(
                        "-fx-background-color: #3A2630;" +
                                "-fx-text-fill: #E58A9A;" +
                                "-fx-background-radius: 6;" +
                                "-fx-cursor: hand;"
                );

                removeButton.setOnAction(e -> {
                    try {
                        User collaboratorUser = studio.getAllUsers().stream()
                                .filter(user ->
                                        user.getName().equalsIgnoreCase(collaborator))
                                .findFirst()
                                .orElseThrow(() ->
                                        new IllegalStateException(
                                                "Collaborator account not found."
                                        ));

                        studio.removeCollaborator(
                                project.id,
                                projectOwner.getId(),
                                collaboratorUser.getId()
                        );

                        refreshCollaboratorList(project, collaboratorList);

                    } catch (RuntimeException ex) {
                        showAlert("Unable to Remove Collaborator", ex.getMessage());
                    }
                });

                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);

                HBox collaboratorRow = new HBox(
                        10, nameLabel, spacer, roleLabel, removeButton
                );

                collaboratorRow.setAlignment(Pos.CENTER_LEFT);
                collaboratorRow.setPadding(new Insets(10));
                collaboratorRow.setStyle(
                        "-fx-background-color: #242837;" +
                                "-fx-background-radius: 8;"
                );

                collaboratorList.getChildren().add(collaboratorRow);
            }

        } catch (RuntimeException ex) {
            showAlert("Unable to Load Collaborators", ex.getMessage());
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

            // Find a registered Creator to own the project
            User owner = studio.getAllUsers().stream()
                    .filter(user -> user.getRole() == Role.CREATOR)
                    .findFirst()
                    .orElse(null);

            if (owner == null) {
                showAlert(
                        "No Creator Account",
                        "Register a user with the Creator role before creating a project."
                );
                return;
            }

            try {
                // Create the project through the backend
                var createdProject = studio.createProject(
                        owner.getId(),
                        name,
                        description
                );

                // Add it to the GUI list
                projectList.add(new ProjectItem(
                        createdProject.getName(),
                        createdProject.getDescription(),
                        "VIDEO",
                        "In Progress",
                        owner.getName(),
                        ACCENT
                ));

                showProjects();

            } catch (RuntimeException ex) {
                showAlert("Unable to Create Project", ex.getMessage());
            }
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

        // Retrieve registered users from the backend
        List<User> users = studio.getAllUsers();

        for (User user : users) {

            Label nameLabel = new Label(user.getName());
            nameLabel.setStyle(
                    "-fx-text-fill: " + TEXT + ";" +
                            "-fx-font-size: 14px;" +
                            "-fx-font-weight: bold;"
            );

            Label emailLabel = new Label(user.getEmail());
            emailLabel.setStyle("-fx-text-fill: " + MUTED + ";");

            ComboBox<String> roleSelector = new ComboBox<>();
            roleSelector.getItems().addAll(
                    "Creator",
                    "Reviewer",
                    "Publisher"
            );

            String currentRole = user.getRole().name();
            roleSelector.setValue(
                    currentRole.substring(0, 1) +
                            currentRole.substring(1).toLowerCase()
            );

            // Update the actual backend user role
            roleSelector.setOnAction(e -> {
                Role newRole = Role.valueOf(
                        roleSelector.getValue().toUpperCase()
                );

                studio.updateUserRole(user.getId(), newRole);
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

        if (users.isEmpty()) {
            Label emptyMessage = new Label("No registered users yet.");
            emptyMessage.setStyle("-fx-text-fill: " + MUTED + ";");
            usersList.getChildren().add(emptyMessage);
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

                try {
                    studio.registerUser(
                            name,
                            email,
                            Role.valueOf(role.toUpperCase())
                    );

                    showUserAccounts();

                } catch (IllegalArgumentException ex) {
                    showAlert("Unable to Add User", ex.getMessage());
                }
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

        for (var project : studio.getAllProjects()) {
            projectSelector.getItems().add(project.getName());
        }

        projectSelector.setPromptText("Choose a project...");
        projectSelector.setMaxWidth(Double.MAX_VALUE);

        // Preset selector
        Label presetLabel = new Label("Export Preset");
        presetLabel.setStyle("-fx-text-fill: " + MUTED + ";");

        Label durationLabel = new Label("Project Duration (seconds)");
        durationLabel.setStyle("-fx-text-fill: " + MUTED + ";");

        TextField durationInput = new TextField();
        durationInput.setPromptText("Enter duration in seconds");
        durationInput.setMaxWidth(Double.MAX_VALUE);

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
            String durationText = durationInput.getText().trim();

            if (selectedProject == null || selectedPreset == null || durationText.isEmpty()) {
                showAlert(
                        "Missing Information",
                        "Please select a project, an export preset, and enter its duration."
                );
                return;
            }

            int durationSeconds;

            try {
                durationSeconds = Integer.parseInt(durationText);

                if (durationSeconds <= 0) {
                    throw new NumberFormatException();
                }

            } catch (NumberFormatException ex) {
                showAlert(
                        "Invalid Duration",
                        "Please enter a positive whole number for the duration."
                );
                return;
            }

            var project = studio.getAllProjects().stream()
                    .filter(p -> p.getName().equals(selectedProject))
                    .findFirst()
                    .orElse(null);

            if (project == null) {
                showAlert("Project Not Found", "The selected project could not be found.");
                return;
            }

            double sourceSizeMb = project.getAssets().stream()
                    .mapToLong(asset -> new java.io.File(asset.getFilePath()).length())
                    .sum() / (1024.0 * 1024.0);

            if (sourceSizeMb <= 0) {
                showAlert(
                        "No Source Files",
                        "This project has no imported files with a measurable size."
                );
                return;
            }

            switch (selectedPreset) {
                case "Social":
                    studio.setExportStrategy(new SocialExportStrategy());
                    break;

                case "Web":
                    studio.setExportStrategy(new WebExportStrategy());
                    break;

                case "Archive":
                    studio.setExportStrategy(new ArchiveExportStrategy());
                    break;
            }

            try {
                ProjectExportInfo exportInfo = new ProjectExportInfo(
                        project,
                        durationSeconds,
                        sourceSizeMb
                );

                studio.enqueueExport(project.getId(), exportInfo);

                showAlert(
                        "Export Queued",
                        selectedProject + " was successfully added to the export queue."
                );

            } catch (RuntimeException ex) {
                showAlert("Unable to Queue Export", ex.getMessage());
            }
        });

        configCard.getChildren().addAll(
                configTitle,
                projectLabel,
                projectSelector,
                presetLabel,
                presetSelector,
                durationLabel,
                durationInput,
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

        List<ExportJob> jobs = studio.getExportJobs();

        if (jobs.isEmpty()) {
            Label emptyLabel = new Label("No export jobs yet.");
            emptyLabel.setStyle("-fx-text-fill: " + MUTED + ";");
            jobsList.getChildren().add(emptyLabel);
            return;
        }

        for (ExportJob job : jobs) {

            VBox jobCard = new VBox(10);
            jobCard.setPadding(new Insets(15));
            jobCard.setStyle(
                    "-fx-background-color: #242438;" +
                            "-fx-background-radius: 10;"
            );

            Label projectLabel = new Label(job.getProjectName());
            projectLabel.setStyle(
                    "-fx-text-fill: " + TEXT + ";" +
                            "-fx-font-size: 14px;" +
                            "-fx-font-weight: bold;"
            );

            Label detailsLabel = new Label(
                    "Preset: " + job.getPresetName() +
                            "     |     Status: " + job.getStatus() +
                            "     |     Progress: " + job.getProgress() + "%"
            );

            detailsLabel.setStyle(
                    "-fx-text-fill: " + MUTED + ";" +
                            "-fx-font-size: 12px;"
            );

            ProgressBar progressBar =
                    new ProgressBar(job.getProgress() / 100.0);

            progressBar.setMaxWidth(Double.MAX_VALUE);

            Button startButton = actionButton("Start Export");
            startButton.setDisable(job.getStatus() != ExportStatus.QUEUED);

            startButton.setOnAction(e -> {
                try {
                    ExportJob completedJob = studio.runNextExport();
                    refreshExportJobs(jobsList);

                    if (completedJob.getStatus() == ExportStatus.COMPLETED) {
                        showAlert(
                                "Export Completed",
                                completedJob.getSummary().toString()
                        );
                    } else {
                        showAlert(
                                "Export Failed",
                                completedJob.getErrorMessage()
                        );
                    }

                } catch (RuntimeException ex) {
                    showAlert("Export Error", ex.getMessage());
                }
            });

            Button errorButton = actionButton("Simulate Error");
            errorButton.setDisable(job.getStatus() != ExportStatus.QUEUED);

            errorButton.setOnAction(e -> {
                try {
                    job.simulateFailureAt(40);
                    showAlert(
                            "Simulation Ready",
                            "The next time this job runs, it will simulate an export failure."
                    );
                } catch (RuntimeException ex) {
                    showAlert("Export Error", ex.getMessage());
                }
            });

            HBox actionButtons = new HBox(8, startButton, errorButton);

            jobCard.getChildren().addAll(
                    projectLabel,
                    detailsLabel,
                    progressBar,
                    actionButtons
            );

            if (job.getStatus() == ExportStatus.COMPLETED) {
                Label summaryLabel = new Label(job.getSummary().toString());
                summaryLabel.setWrapText(true);
                summaryLabel.setStyle(
                        "-fx-text-fill: #75C99B;" +
                                "-fx-font-size: 12px;"
                );
                jobCard.getChildren().add(summaryLabel);
            }

            if (job.getStatus() == ExportStatus.FAILED) {
                Label errorLabel = new Label(job.getErrorMessage());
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

            if (mediaGrid.getChildren().isEmpty()) {
                Label emptyMessage = new Label(
                        assetList.isEmpty()
                                ? "Your Media Library is empty. Click + Import Media to get started."
                                : "No media matches your search or selected filter."
                );

                emptyMessage.setStyle(
                        "-fx-text-fill: " + MUTED + ";" +
                                "-fx-font-size: 14px;"
                );

                mediaGrid.add(emptyMessage, 0, 0, 3, 1);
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

        if (name.endsWith(".mp4")) {
            return "VIDEO";
        }

        if (name.endsWith(".wav")) {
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
        stopActiveMediaPlayer();
        content.getChildren().clear();
        activeEditor = null;
        currentImageFile = null;

        Label title = new Label("Editor");
        title.setStyle("-fx-text-fill: " + TEXT + "; -fx-font-size: 26px; -fx-font-weight: bold;");

        Label subtitle = new Label(
                "Choose Photo, Video, or Audio to preview and work with your media."
        );
        subtitle.setStyle("-fx-text-fill: " + MUTED + ";");

        editorStatus = new Label("Choose a media type and select an imported file.");
        editorStatus.setStyle("-fx-text-fill: " + MUTED + ";");

        editorPreview = new ImageView();
        editorPreview.setPreserveRatio(true);
        editorPreview.setFitWidth(750);
        editorPreview.setFitHeight(430);

        editorVideoPreview = new MediaView();
        editorVideoPreview.setPreserveRatio(true);
        editorVideoPreview.setFitWidth(750);
        editorVideoPreview.setFitHeight(430);

        editorAudioPreviewLabel = new Label("Select a WAV file to play audio.");
        editorAudioPreviewLabel.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;"
        );

        StackPane previewPane = new StackPane(editorPreview);
        editorPreviewPane = previewPane;
        previewPane.setMinHeight(450);
        previewPane.setStyle(
                "-fx-background-color: #10121A;" +
                        "-fx-background-radius: 10px;"
        );

        ComboBox<String> mediaModeSelector = new ComboBox<>();
        mediaModeSelector.getItems().addAll("Photo", "Video", "Audio");
        mediaModeSelector.setValue("Photo");
        mediaModeSelector.setPromptText("Media type");

        ComboBox<AssetItem> mediaSelector = new ComboBox<>();
        mediaSelector.setMaxWidth(300);
        mediaSelector.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(AssetItem asset) {
                return asset == null ? "" : asset.name;
            }

            @Override
            public AssetItem fromString(String value) {
                return null;
            }
        });

        Button loadButton = createEditorToolButton("Load Selected Media");
        Button cropButton = createEditorToolButton("Crop");
        Button rotateButton = createEditorToolButton("Rotate 90°");
        Button effectButton = createEditorToolButton("Grayscale");
        Button textButton = createEditorToolButton("Text Overlay");
        Button undoButton = createEditorToolButton("Undo");
        Button redoButton = createEditorToolButton("Redo");
        Button saveButton = createEditorToolButton("Export");

        sharedPlayButton = createEditorToolButton("Play");
        sharedPauseButton = createEditorToolButton("Pause");
        sharedStopButton = createEditorToolButton("Return to beginning");

        sharedPlayButton.setDisable(true);
        sharedPauseButton.setDisable(true);
        sharedStopButton.setDisable(true);

        sharedPlayButton.setText("\u25B6");   // Play ▶
        sharedPauseButton.setText("||");      // Pause
        sharedStopButton.setText("\u21B6");   // Return to beginning ↶

        sharedPlayButton.setPrefWidth(38);
        sharedPauseButton.setPrefWidth(38);
        sharedStopButton.setPrefWidth(38);

        sharedPlayButton.setTooltip(new Tooltip("Play"));
        sharedPauseButton.setTooltip(new Tooltip("Pause"));
        sharedStopButton.setTooltip(new Tooltip("Return to beginning"));

        editorSeekSlider = new Slider(0, 1, 0);
        editorSeekSlider.setPrefWidth(420);
        editorSeekSlider.setDisable(true);

        editorVolumeSlider = new Slider(0, 1, 0.7);
        editorVolumeSlider.setPrefWidth(120);

        volumeLabel = new Label("\uD83D\uDD0A");
        volumeLabel.setStyle("-fx-font-size: 18px;");
        volumeLabel.setMinWidth(Region.USE_PREF_SIZE);
        volumeLabel.setPrefWidth(28);
        volumeLabel.setTooltip(new Tooltip("Volume"));

        VBox imageTools = new VBox(
                12, new Label("PHOTO EDITING"),
                cropButton, rotateButton, effectButton, textButton
        );
        imageTools.setPadding(new Insets(18));
        imageTools.setMinWidth(230);
        imageTools.setPrefWidth(250);
        imageTools.setMaxWidth(250);
        imageTools.setStyle(
                "-fx-background-color: #191C28;" +
                        "-fx-background-radius: 10px;"
        );

        VBox mediaTools = new VBox(
                12,
                new Label("MEDIA PLAYBACK"),
                new Label("MP4 video and WAV audio are supported.")
        );
        mediaTools.setPadding(new Insets(18));
        mediaTools.setPrefWidth(200);
        mediaTools.setStyle(
                "-fx-background-color: #191C28;" +
                        "-fx-background-radius: 10px;"
        );
        mediaTools.setVisible(false);
        mediaTools.setManaged(false);

        for (VBox panel : List.of(imageTools, mediaTools)) {
            for (javafx.scene.Node node : panel.getChildren()) {
                if (node instanceof Label label) {
                    label.setStyle(
                            "-fx-text-fill: " + MUTED + ";" +
                                    "-fx-font-weight: bold;"
                    );
                }
            }
        }

        mediaTools.setMinWidth(230);
        mediaTools.setPrefWidth(250);
        mediaTools.setMaxWidth(250);

        Runnable refreshAssetChoices = () -> {
            String selectedMode = mediaModeSelector.getValue();
            String requiredType = "Photo".equals(selectedMode) ? "IMAGE"
                    : "Video".equals(selectedMode) ? "VIDEO" : "AUDIO";

            mediaSelector.getItems().setAll(
                    assetList.stream()
                            .filter(asset -> requiredType.equalsIgnoreCase(asset.type))
                            .filter(asset -> asset.path != null && !asset.path.isBlank())
                            .filter(asset -> new File(asset.path).isFile())
                            .filter(asset -> {
                                String lower = asset.path.toLowerCase();
                                if ("VIDEO".equals(requiredType)) return lower.endsWith(".mp4");
                                if ("AUDIO".equals(requiredType)) return lower.endsWith(".wav");
                                return lower.endsWith(".png") || lower.endsWith(".jpg")
                                        || lower.endsWith(".jpeg") || lower.endsWith(".gif");
                            })
                            .toList()
            );
            mediaSelector.setValue(null);
            mediaSelector.setPromptText("Select imported " + selectedMode.toLowerCase());
        };

        mediaModeSelector.setOnAction(e -> {
            stopActiveMediaPlayer();
            timelineMode = false;
            setSharedPlaybackEnabled(false);
            activeEditor = null;
            editorPreview.setImage(null);
            previewPane.getChildren().clear();
            previewPane.getChildren().add(editorPreview);

            boolean photoMode = "Photo".equals(mediaModeSelector.getValue());

            imageTools.setVisible(photoMode);
            imageTools.setManaged(photoMode);

            mediaTools.setVisible(!photoMode);
            mediaTools.setManaged(!photoMode);

            timelineTransport.setVisible(!photoMode);
            timelineTransport.setManaged(!photoMode);

            refreshAssetChoices.run();
            editorStatus.setText("Select an imported " +
                    mediaModeSelector.getValue().toLowerCase() + " file.");
        });

        refreshAssetChoices.run();

        loadButton.setOnAction(e -> {
            AssetItem selectedAsset = mediaSelector.getValue();
            if (selectedAsset == null) {
                showAlert("No Media Selected",
                        "Import a supported file through Media Library, then select it here.");
                return;
            }

            File selectedFile = new File(selectedAsset.path);
            if (!selectedFile.isFile()) {
                showAlert("File Not Found", "The selected media file could not be found.");
                return;
            }

            String selectedMode = mediaModeSelector.getValue();
            timelineMode = false;

            if ("Photo".equals(selectedMode)) {
                try {
                    stopActiveMediaPlayer();
                    activeEditor = new Editor(
                            new OriginalMedia(selectedFile.toPath(), "IMAGE")
                    );
                    currentImageFile = selectedFile;
                    previewPane.getChildren().setAll(editorPreview);
                    refreshEditorPreview();
                    editorStatus.setText("Editing photo: " + selectedAsset.name);
                } catch (Exception ex) {
                    showAlert("Unable to Load Photo", ex.getMessage());
                }
                return;
            }

            try {
                stopActiveMediaPlayer();

                Media media = new Media(selectedFile.toURI().toString());
                MediaPlayer player = new MediaPlayer(media);
                activeMediaPlayer = player;
                player.setVolume(editorVolumeSlider.getValue());

                if ("Video".equals(selectedMode)) {
                    editorVideoPreview.setMediaPlayer(player);
                    previewPane.getChildren().setAll(editorVideoPreview);
                } else {
                    editorAudioPreviewLabel.setText(selectedAsset.name);
                    previewPane.getChildren().setAll(editorAudioPreviewLabel);
                }

                editorSeekSlider.setValue(0);
                setSharedPlaybackEnabled(true);
                editorSeekSlider.setDisable(true);

                player.setOnReady(() -> {
                    javafx.util.Duration total = player.getTotalDuration();
                    if (total != null && !total.isUnknown() && total.toSeconds() > 0) {
                        editorSeekSlider.setMin(0);
                        editorSeekSlider.setMax(total.toSeconds());
                        editorSeekSlider.setDisable(false);
                    }
                    editorStatus.setText("Ready: " + selectedAsset.name);
                });

                player.currentTimeProperty().addListener((obs, oldTime, newTime) -> {
                    if (!editorSeekSlider.isValueChanging()) {
                        editorSeekSlider.setValue(newTime.toSeconds());
                    }
                });

                player.setOnEndOfMedia(() -> {
                    player.seek(javafx.util.Duration.ZERO);
                    player.pause();
                });

                player.setOnError(() -> {
                    String message = player.getError() == null
                            ? "JavaFX could not play this media file."
                            : player.getError().getMessage();
                    editorStatus.setText("Playback error: " + message);
                });

                media.setOnError(() -> {
                    String message = media.getError() == null
                            ? "The media file could not be opened."
                            : media.getError().getMessage();
                    editorStatus.setText("Media error: " + message);
                });

                editorStatus.setText("Loading " + selectedMode.toLowerCase()
                        + ": " + selectedAsset.name);
            } catch (Exception ex) {
                stopActiveMediaPlayer();
                showAlert("Unable to Load Media", ex.getMessage());
            }
        });

        sharedPlayButton.setOnAction(e -> {
            if (timelineMode) {
                startTimelinePlayback();
            } else if (activeMediaPlayer != null) {
                activeMediaPlayer.play();
            } else {
                editorStatus.setText("Load media or select a timeline clip first.");
            }
        });
        sharedPauseButton.setOnAction(e -> {
            if (timelineMode) pauseTimelinePlayback();
            else if (activeMediaPlayer != null) activeMediaPlayer.pause();
        });
        sharedStopButton.setOnAction(e -> {
            if (timelineMode) resetTimelinePlayback();
            else if (activeMediaPlayer != null) {
                activeMediaPlayer.stop();
                editorSeekSlider.setValue(0);
            }
        });

        editorVolumeSlider.valueProperty().addListener((obs, oldValue, newValue) -> {
            if (activeMediaPlayer != null) {
                activeMediaPlayer.setVolume(newValue.doubleValue());
            }
            if (timelineAudioPlayer != null) {
                timelineAudioPlayer.setVolume(newValue.doubleValue());
            }
        });

        editorSeekSlider.setOnMouseReleased(e -> {
            if (editorSeekSlider.isDisabled()) return;
            if (timelineMode) {
                updateTimelinePreview(editorSeekSlider.getValue(), timelineIsPlaying);
            } else if (activeMediaPlayer != null) {
                activeMediaPlayer.seek(Duration.seconds(editorSeekSlider.getValue()));
            }
        });

        cropButton.setOnAction(e -> {
            if (!requireEditorImage()) return;
            TextInputDialog dialog = new TextInputDialog("0,0,500,500");
            dialog.setTitle("Crop Image");
            dialog.setHeaderText("Enter crop coordinates");
            dialog.setContentText("x, y, width, height:");
            dialog.showAndWait().ifPresent(value -> {
                try {
                    String[] parts = value.split(",");
                    if (parts.length != 4) {
                        throw new IllegalArgumentException(
                                "Enter exactly four values: x,y,width,height."
                        );
                    }
                    int x = Integer.parseInt(parts[0].trim());
                    int y = Integer.parseInt(parts[1].trim());
                    int width = Integer.parseInt(parts[2].trim());
                    int height = Integer.parseInt(parts[3].trim());
                    activeEditor.executeCommand(
                            new CropCommand(activeEditor, x, y, width, height)
                    );
                    refreshEditorPreview();
                    editorStatus.setText("Crop applied.");
                } catch (Exception ex) {
                    showAlert("Crop Failed", ex.getMessage());
                }
            });
        });

        rotateButton.setOnAction(e -> {
            if (!requireEditorImage()) return;
            try {
                activeEditor.executeCommand(new RotateCommand(activeEditor, 90));
                refreshEditorPreview();
                editorStatus.setText("Image rotated 90 degrees.");
            } catch (Exception ex) {
                showAlert("Rotation Failed", ex.getMessage());
            }
        });

        effectButton.setOnAction(e -> {
            if (!requireEditorImage()) return;
            try {
                activeEditor.executeCommand(
                        new ApplyEffectCommand(activeEditor, "grayscale")
                );
                refreshEditorPreview();
                editorStatus.setText("Grayscale effect applied.");
            } catch (Exception ex) {
                showAlert("Effect Failed", ex.getMessage());
            }
        });

        textButton.setOnAction(e -> {
            if (!requireEditorImage()) return;
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Text Overlay");
            dialog.setHeaderText("Add text to your image");
            dialog.setContentText("Enter text:");
            dialog.showAndWait().ifPresent(value -> {
                if (value.isBlank()) return;
                try {
                    activeEditor.executeCommand(
                            new AddTextCommand(activeEditor, value, 40, 60)
                    );
                    refreshEditorPreview();
                    editorStatus.setText("Text overlay added.");
                } catch (Exception ex) {
                    showAlert("Text Overlay Failed", ex.getMessage());
                }
            });
        });

        undoButton.setOnAction(e -> {
            if (!requireEditorImage()) return;
            if (!activeEditor.getHistory().canUndo()) {
                editorStatus.setText("Nothing to undo.");
                return;
            }
            activeEditor.undo();
            refreshEditorPreview();
            editorStatus.setText("Last edit undone.");
        });

        redoButton.setOnAction(e -> {
            if (!requireEditorImage()) return;
            if (!activeEditor.getHistory().canRedo()) {
                editorStatus.setText("Nothing to redo.");
                return;
            }
            activeEditor.redo();
            refreshEditorPreview();
            editorStatus.setText("Edit restored.");
        });

        saveButton.setOnAction(e -> {
            if (timelineMode) {
                showAlert("Timeline Export Not Available",
                        "This version previews and edits timeline arrangements but does not render them into a combined video/audio file. Select a source asset to export it individually.");
                return;
            }

            if (activeEditor != null && currentImageFile != null) {
                FileChooser chooser = new FileChooser();
                chooser.setTitle("Export Edited Image");
                chooser.setInitialFileName("edited-image.png");
                chooser.getExtensionFilters().addAll(
                        new FileChooser.ExtensionFilter("PNG Image", "*.png"),
                        new FileChooser.ExtensionFilter("JPEG Image", "*.jpg", "*.jpeg")
                );
                File destination = chooser.showSaveDialog(root.getScene().getWindow());
                if (destination == null) return;
                try {
                    imageRenderer.renderAndExport(
                            activeEditor.getCurrentMedia(),
                            destination.getAbsolutePath()
                    );
                    editorStatus.setText("Exported image: " + destination.getName());
                } catch (Exception ex) {
                    showAlert("Export Failed", ex.getMessage());
                }
                return;
            }

            if (activeMediaPlayer != null) {
                AssetItem selectedAsset = mediaSelector.getValue();
                if (selectedAsset == null || selectedAsset.path == null) {
                    showAlert("No Media Selected", "Load a video or audio file before exporting.");
                    return;
                }
                File source = new File(selectedAsset.path);
                boolean video = selectedAsset.type.equalsIgnoreCase("VIDEO");
                String extension = video ? "*.mp4" : "*.wav";
                String description = video ? "MP4 Video" : "WAV Audio";
                FileChooser chooser = new FileChooser();
                chooser.setTitle("Export " + description);
                chooser.setInitialFileName(source.getName());
                chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(description, extension));
                File destination = chooser.showSaveDialog(root.getScene().getWindow());
                if (destination == null) return;
                try {
                    Files.copy(source.toPath(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    editorStatus.setText("Exported source media: " + destination.getName());
                } catch (IOException ex) {
                    showAlert("Export Failed", ex.getMessage());
                }
                return;
            }

            showAlert("Nothing to Export", "Load a photo, video, or audio file first.");
        });

        HBox toolbar = new HBox(
                10, mediaModeSelector, mediaSelector, loadButton,
                undoButton, redoButton, saveButton
        );
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(12));
        toolbar.setStyle(
                "-fx-background-color: " + PANEL + ";" +
                        "-fx-background-radius: 10px;"
        );

        // Preview with its playback controls directly underneath
        VBox previewColumn = new VBox(10, previewPane);
        previewColumn.setFillWidth(true);
        VBox.setVgrow(previewPane, Priority.ALWAYS);

        HBox workspace = new HBox(15, previewColumn, imageTools, mediaTools);
        HBox.setHgrow(previewColumn, Priority.ALWAYS);

        VBox timelinePanel = createEditorTimelinePanel();

        timelineTransport.setVisible(false);
        timelineTransport.setManaged(false);

        previewColumn.getChildren().add(timelineTransport);

        VBox editorLayout = new VBox(
                18, title, subtitle, toolbar, workspace,
                editorStatus, timelinePanel
        );
        content.getChildren().add(editorLayout);
    }

    private void setSharedPlaybackEnabled(boolean enabled) {
        if (sharedPlayButton == null) return;
        sharedPlayButton.setDisable(!enabled);
        sharedPauseButton.setDisable(!enabled);
        sharedStopButton.setDisable(!enabled);
    }

    private void enterTimelineMode() {
        timelineMode = true;
        if (activeMediaPlayer != null) {
            activeMediaPlayer.stop();
            activeMediaPlayer.dispose();
            activeMediaPlayer = null;
        }
        setSharedPlaybackEnabled(true);
    }

    private void stopActiveMediaPlayer() {
        stopTimelinePlayback();
        disposeTimelinePlayers();
        if (activeMediaPlayer != null) {
            activeMediaPlayer.stop();
            activeMediaPlayer.dispose();
            activeMediaPlayer = null;
        }
    }

    private VBox createEditorTimelinePanel() {

        // Create a fresh composition for this editing session.
        compositionManager = new CompositionManager("Media Composition");
        editorScene = compositionManager.getRootScene();

        timelineLayers.clear();
        timelineClipLayers.clear();

        // Create the tracks and their layers through CompositionManager.
        Track videoTrack = compositionManager.addTrack(editorScene, "Video Track");
        Track imageTrack = compositionManager.addTrack(editorScene, "Image Track");
        Track audioTrack = compositionManager.addTrack(editorScene, "Audio Track");
        Track textTrack = compositionManager.addTrack(editorScene, "Text Track");

        timelineLayers.put("VIDEO",
                compositionManager.addLayer(videoTrack, "Video Layer"));
        timelineLayers.put("IMAGE",
                compositionManager.addLayer(imageTrack, "Image Layer"));
        timelineLayers.put("AUDIO",
                compositionManager.addLayer(audioTrack, "Audio Layer"));
        timelineLayers.put("TEXT",
                compositionManager.addLayer(textTrack, "Text Layer"));

        Label timelineTitle = new Label("TIMELINE & COMPOSITION");
        timelineTitle.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                        "-fx-font-size: 15px;" +
                        "-fx-font-weight: bold;"
        );

        Label timelineSubtitle = new Label(
                "Arrange imported media into tracks and layers."
        );
        timelineSubtitle.setStyle("-fx-text-fill: " + MUTED + ";");

        timelineMediaSelector = new ComboBox<>();
        timelineMediaSelector.getItems().setAll(
                assetList.stream()
                        .filter(asset -> asset.path != null && !asset.path.isBlank())
                        .filter(asset -> new File(asset.path).isFile())
                        .toList()
        );
        timelineMediaSelector.setPromptText("Select imported media");
        timelineMediaSelector.setPrefWidth(230);

        timelineMediaSelector.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(AssetItem asset) {
                return asset == null ? "" : asset.name + " (" + asset.type + ")";
            }

            @Override
            public AssetItem fromString(String value) {
                return null;
            }
        });

        timelineClipSelector = new ComboBox<>();
        timelineClipSelector.setPromptText("Select a timeline clip");
        timelineClipSelector.setPrefWidth(230);

        timelineClipSelector.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(Clip clip) {
                if (clip == null) return "";

                return clip.getName() + "  [" +
                        String.format("%.1f", clip.getStartTime()) + "s - " +
                        String.format("%.1f", clip.getEndTime()) + "s]";
            }

            @Override
            public Clip fromString(String value) {
                return null;
            }
        });
        timelineClipSelector.setOnAction(e -> {
            Clip selectedClip = timelineClipSelector.getValue();
            if (selectedClip != null && timelinePlayheadSlider != null) {
                enterTimelineMode();
                if (!syncingTreeAndTimeline && compositionTreeClipItems.containsKey(selectedClip)) {
                    syncingTreeAndTimeline = true;
                    compositionTree.getSelectionModel().select(compositionTreeClipItems.get(selectedClip));
                    syncingTreeAndTimeline = false;
                }
                timelinePlayheadSlider.setValue(selectedClip.getStartTime());
                updateTimelinePreview(selectedClip.getStartTime(), false);
            }
        });

        Button addClipButton = createEditorToolButton("Add to Timeline");
        Button moveLeftButton = createEditorToolButton("Move Left");
        Button moveRightButton = createEditorToolButton("Move Right");
        Button trimStartButton = createEditorToolButton("Trim Start");
        Button trimEndButton = createEditorToolButton("Trim End");
        Button removeClipButton = createEditorToolButton("Remove Clip");

        addClipButton.setOnAction(e -> addSelectedMediaToTimeline());

        moveLeftButton.setOnAction(e -> moveSelectedTimelineClip(-1));
        moveRightButton.setOnAction(e -> moveSelectedTimelineClip(1));

        trimStartButton.setOnAction(e -> trimSelectedTimelineClip(true));
        trimEndButton.setOnAction(e -> trimSelectedTimelineClip(false));

        removeClipButton.setOnAction(e -> removeSelectedTimelineClip());

        HBox mediaControls = new HBox(
                10, timelineMediaSelector, addClipButton
        );
        mediaControls.setAlignment(Pos.CENTER_LEFT);

        HBox editControls = new HBox(
                8,
                timelineClipSelector,
                moveLeftButton,
                moveRightButton,
                trimStartButton,
                trimEndButton,
                removeClipButton
        );
        editControls.setAlignment(Pos.CENTER_LEFT);

        timelineContainer = new VBox(10);
        timelineContainer.setPadding(new Insets(10));

        ScrollPane timelineScroll = new ScrollPane(timelineContainer);
        timelineScroll.setFitToWidth(true);
        timelineScroll.setPrefHeight(220);
        timelineScroll.setMaxHeight(250);
        timelineScroll.setStyle(
                "-fx-background: #10121A;" +
                        "-fx-background-color: #10121A;"
        );

        compositionTree = new TreeView<>();
        compositionTree.setShowRoot(true);
        compositionTree.setPrefWidth(230);
        compositionTree.setMinWidth(190);
        compositionTree.getSelectionModel().selectedItemProperty().addListener((obs, oldItem, newItem) -> {
            if (syncingTreeAndTimeline || newItem == null) return;
            Clip selected = compositionTreeClipItems.entrySet().stream()
                    .filter(entry -> entry.getValue() == newItem)
                    .map(Map.Entry::getKey)
                    .findFirst().orElse(null);
            if (selected != null) {
                syncingTreeAndTimeline = true;
                timelineClipSelector.setValue(selected);
                syncingTreeAndTimeline = false;
                enterTimelineMode();
                timelinePlayheadSlider.setValue(selected.getStartTime());
                updateTimelinePreview(selected.getStartTime(), false);
            }
        });
        ScrollPane treeScroll = new ScrollPane(compositionTree);
        treeScroll.setFitToWidth(true);
        treeScroll.setPrefWidth(230);
        treeScroll.setMinWidth(190);
        treeScroll.setPrefHeight(220);
        treeScroll.setMinHeight(180);
        treeScroll.setMaxHeight(Double.MAX_VALUE);

        treeScroll.setStyle(
                "-fx-background: #10121A;" +
                        "-fx-background-color: #10121A;" +
                        "-fx-background-radius: 8px;"
        );

        compositionTree.setStyle(
                "-fx-background-color: #191C28;" +
                        "-fx-control-inner-background: #191C28;" +
                        "-fx-text-fill: " + TEXT + ";" +
                        "-fx-padding: 6px;"
        );

        Label structureTitle = new Label("COMPOSITION STRUCTURE");
        structureTitle.setStyle(
                "-fx-text-fill: " + MUTED + ";" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;"
        );

        VBox treeSidebar = new VBox(
                10,
                structureTitle,
                treeScroll
        );

        treeSidebar.setPadding(new Insets(12));
        treeSidebar.setPrefWidth(250);
        treeSidebar.setMinWidth(210);

        treeSidebar.setStyle(
                "-fx-background-color: #191C28;" +
                        "-fx-background-radius: 12px;"
        );

        VBox.setVgrow(treeScroll, Priority.ALWAYS);

        HBox compositionWorkspace = new HBox(
                12,
                treeSidebar,
                timelineScroll
        );

        HBox.setHgrow(timelineScroll, Priority.ALWAYS);

        VBox.setVgrow(timelineScroll, Priority.ALWAYS);

        // One shared seek control serves standalone media and the timeline.
        timelinePlayheadSlider = editorSeekSlider;
        timelinePlayheadSlider.setPrefWidth(520);
        timelinePlayheadSlider.setDisable(true);
        timelinePlayheadLabel = new Label("00:00.0");
        timelinePlayheadLabel.setStyle("-fx-text-fill: " + MUTED + ";");
        timelinePlayheadLabel.setMinWidth(75);
        timelinePlayheadLabel.setPrefWidth(75);
        timelinePlayheadLabel.setMaxWidth(75);
        timelinePlayheadLabel.setAlignment(Pos.CENTER);

        timelinePlayheadSlider.valueProperty().addListener((obs, oldValue, newValue) -> {
            if (timelinePlayheadLabel != null) {
                timelinePlayheadLabel.setText(formatTimelineTime(newValue.doubleValue()));
            }
        });
        Label positionLabel = new Label("");
        positionLabel.setMinWidth(65);
        positionLabel.setStyle("-fx-text-fill: " + MUTED + ";");

        timelinePlayheadSlider.setMinWidth(100);
        timelinePlayheadSlider.setPrefWidth(300);
        HBox.setHgrow(timelinePlayheadSlider, Priority.ALWAYS);

        editorVolumeSlider.setMinWidth(80);
        editorVolumeSlider.setPrefWidth(100);

        timelineTransport = new HBox(
                12,
                sharedPlayButton,
                sharedPauseButton,
                sharedStopButton,
                positionLabel,
                timelinePlayheadSlider,
                timelinePlayheadLabel,
                volumeLabel,
                editorVolumeSlider
        );

        timelineTransport.setAlignment(Pos.CENTER_LEFT);
        timelineTransport.setFillHeight(true);
        timelineTransport.setMinWidth(Region.USE_PREF_SIZE);

        VBox panel = new VBox(
                12,
                timelineTitle,
                timelineSubtitle,
                mediaControls,
                editControls,
                compositionWorkspace
        );

        panel.setPadding(new Insets(18));
        panel.setStyle(
                "-fx-background-color: " + PANEL + ";" +
                        "-fx-background-radius: 10px;"
        );

        refreshEditorTimeline();

        return panel;
    }



    private void addSelectedMediaToTimeline() {

        AssetItem selected = timelineMediaSelector.getValue();

        if (selected == null) {
            showAlert("No Media Selected", "Select an imported asset first.");
            return;
        }

        try {
            File file = new File(selected.path);

            if (!file.isFile()) {
                throw new IllegalArgumentException(
                        "The selected media file could not be found."
                );
            }

            Asset asset;

            switch (selected.type.toUpperCase()) {
                case "IMAGE":
                    asset = new ImageImporter().importAsset(selected.path);
                    break;
                case "VIDEO":
                    asset = new VideoImporter().importAsset(selected.path);
                    break;
                case "AUDIO":
                    asset = new AudioImporter().importAsset(selected.path);
                    break;
                case "TEXT":
                    asset = new TextImporter().importAsset(selected.path);
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported media type.");
            }

            Layer layer = timelineLayers.get(selected.type.toUpperCase());

            if (layer == null) {
                throw new IllegalArgumentException(
                        "No timeline layer exists for this media type."
                );
            }

            double duration = switch (selected.type.toUpperCase()) {
                case "VIDEO" -> 10.0;
                case "AUDIO" -> 30.0;
                case "IMAGE", "TEXT" -> 5.0;
                default -> 5.0;
            };

            // Add the clip after the last clip on its own layer.
            double startTime = timelineClipLayers.entrySet()
                    .stream()
                    .filter(entry -> entry.getValue() == layer)
                    .mapToDouble(entry -> entry.getKey().getEndTime())
                    .max()
                    .orElse(0.0);

            Clip clip = compositionManager.addClip(
                    layer,
                    selected.name,
                    asset,
                    startTime,
                    startTime + duration
            );

            timelineClipLayers.put(clip, layer);

            refreshEditorTimeline();
            timelineClipSelector.setValue(clip);
            updateTimelineRange();
            updateTimelinePreview(timelinePlayheadSlider.getValue(), timelineIsPlaying);

        } catch (Exception ex) {
            showAlert(
                    "Unable to Add Clip",
                    ex.getMessage() == null ? "Unknown error." : ex.getMessage()
            );
        }
    }



    private Clip getSelectedTimelineClip() {
        if (timelineClipSelector == null) return null;
        return timelineClipSelector.getValue();
    }



    private void moveSelectedTimelineClip(double offset) {

        Clip clip = getSelectedTimelineClip();

        if (clip == null) {
            showAlert("No Clip Selected",
                    "Select a clip from the timeline first.");
            return;
        }

        try {
            Layer layer = timelineClipLayers.get(clip);

            if (layer == null) {
                throw new IllegalStateException("Clip layer could not be found.");
            }

            double newStart = Math.max(0.0, clip.getStartTime() + offset);

            if (newStart == clip.getStartTime()) {
                editorStatus.setText("Clip is already at the beginning.");
                return;
            }

            compositionManager.moveClip(layer, clip, newStart);

            refreshEditorTimeline();
            timelineClipSelector.setValue(clip);
            updateTimelineRange();
            updateTimelinePreview(timelinePlayheadSlider.getValue(), timelineIsPlaying);

            editorStatus.setText(
                    "Clip moved to " + String.format("%.1f", clip.getStartTime())
                            + " seconds. Duration: "
                            + String.format("%.1f", clip.getDuration()) + " seconds."
            );

        } catch (Exception ex) {
            showAlert("Unable to Move Clip", ex.getMessage());
        }
    }




    private void trimSelectedTimelineClip(boolean trimStart) {

        Clip clip = getSelectedTimelineClip();

        if (clip == null) {
            showAlert("No Clip Selected",
                    "Select a clip from the timeline first.");
            return;
        }

        double currentStart = clip.getStartTime();
        double currentEnd = clip.getEndTime();

        TextInputDialog dialog = new TextInputDialog(
                String.format("%.1f",
                        trimStart ? currentStart + 1.0 : currentEnd - 1.0)
        );

        dialog.setTitle(trimStart ? "Trim Clip Start" : "Trim Clip End");

        dialog.setHeaderText(
                trimStart
                        ? "Move the clip's starting point forward."
                        : "Move the clip's ending point backward."
        );

        dialog.setContentText(
                "Enter the new " + (trimStart ? "start" : "end") + " time in seconds:"
        );

        dialog.showAndWait().ifPresent(value -> {

            try {
                double newTime = Double.parseDouble(value.trim());

                if (!Double.isFinite(newTime)) {
                    throw new IllegalArgumentException(
                            "Enter a valid time."
                    );
                }

                if (trimStart) {

                    if (newTime <= currentStart || newTime >= currentEnd) {
                        throw new IllegalArgumentException(
                                "The new start must be after the current start "
                                        + "and before " + currentEnd + " seconds."
                        );
                    }

                    compositionManager.trimClipStart(
                            timelineClipLayers.get(clip),
                            clip,
                            newTime
                    );

                } else {

                    if (newTime >= currentEnd || newTime <= currentStart) {
                        throw new IllegalArgumentException(
                                "The new end must be before the current end "
                                        + "and after " + currentStart + " seconds."
                        );
                    }

                    compositionManager.trimClipEnd(
                            timelineClipLayers.get(clip),
                            clip,
                            newTime
                    );
                }

                refreshEditorTimeline();
                timelineClipSelector.setValue(clip);
                updateTimelineRange();
                updateTimelinePreview(timelinePlayheadSlider.getValue(), timelineIsPlaying);

                editorStatus.setText(
                        "Clip trimmed. New duration: "
                                + String.format("%.1f", clip.getDuration())
                                + " seconds."
                );

            } catch (Exception ex) {
                showAlert("Unable to Trim Clip", ex.getMessage());
            }
        });
    }



    private void removeSelectedTimelineClip() {

        Clip clip = getSelectedTimelineClip();

        if (clip == null) {
            showAlert("No Clip Selected",
                    "Select a clip to remove.");
            return;
        }

        Layer layer = timelineClipLayers.get(clip);

        compositionManager.removeClip(layer, clip);
        timelineClipLayers.remove(clip);

        refreshEditorTimeline();
        updateTimelineRange();
        updateTimelinePreview(timelinePlayheadSlider.getValue(), timelineIsPlaying);
    }



    private void refreshEditorTimeline() {

        if (timelineContainer == null) return;

        timelineContainer.getChildren().clear();

        final double PIXELS_PER_SECOND = 20.0;

        // Preserve the selected clip when refreshing.
        Clip previouslySelected = timelineClipSelector.getValue();

        List<Clip> allClips = timelineClipLayers.keySet()
                .stream()
                .sorted(java.util.Comparator.comparingDouble(
                        Clip::getStartTime
                ))
                .toList();

        timelineClipSelector.getItems().setAll(allClips);

        if (previouslySelected != null && allClips.contains(previouslySelected)) {
            timelineClipSelector.setValue(previouslySelected);
        }

        String[] types = {"VIDEO", "IMAGE", "AUDIO", "TEXT"};

        for (String type : types) {

            Layer layer = timelineLayers.get(type);

            if (layer == null) continue;

            Label trackName = new Label(type + " TRACK");
            trackName.setMinWidth(100);
            trackName.setStyle(
                    "-fx-text-fill: " + TEXT + ";" +
                            "-fx-font-weight: bold;"
            );

            CheckBox enabledCheck = new CheckBox("Enabled");
            enabledCheck.setSelected(layer.isEnabled());
            enabledCheck.setStyle("-fx-text-fill: " + MUTED + ";");

            enabledCheck.setOnAction(e -> {
                compositionManager.setLayerEnabled(layer, enabledCheck.isSelected());
                refreshCompositionTree();
                updateTimelinePreview(timelinePlayheadSlider.getValue(), timelineIsPlaying);
            });

            List<Clip> clips = timelineClipLayers.entrySet()
                    .stream()
                    .filter(entry -> entry.getValue() == layer)
                    .map(Map.Entry::getKey)
                    .sorted(java.util.Comparator.comparingDouble(
                            Clip::getStartTime
                    ))
                    .toList();

            double latestEnd = clips.stream()
                    .mapToDouble(Clip::getEndTime)
                    .max()
                    .orElse(0.0);

            double requiredWidth = Math.max(
                    600.0,
                    latestEnd * PIXELS_PER_SECOND + 40.0
            );

            Pane clipsPane = new Pane();
            clipsPane.setMinWidth(requiredWidth);
            clipsPane.setPrefWidth(requiredWidth);
            clipsPane.setMinHeight(66);
            clipsPane.setPrefHeight(66);
            clipsPane.setStyle(
                    "-fx-background-color: #222536;" +
                            "-fx-background-radius: 7px;"
            );

            if (clips.isEmpty()) {

                Label empty = new Label("No clips");
                empty.setLayoutX(10);
                empty.setLayoutY(23);
                empty.setStyle("-fx-text-fill: " + MUTED + ";");

                clipsPane.getChildren().add(empty);

            } else {

                for (Clip clip : clips) {

                    Label clipLabel = new Label(
                            clip.getName() + "\n"
                                    + String.format("%.1fs - %.1fs",
                                    clip.getStartTime(), clip.getEndTime())
                    );

                    double x = clip.getStartTime() * PIXELS_PER_SECOND;
                    double width = Math.max(
                            40.0,
                            clip.getDuration() * PIXELS_PER_SECOND
                    );

                    clipLabel.setLayoutX(x);
                    clipLabel.setLayoutY(8);
                    clipLabel.setMinWidth(width);
                    clipLabel.setPrefWidth(width);
                    clipLabel.setMaxWidth(width);
                    clipLabel.setMinHeight(50);
                    clipLabel.setAlignment(Pos.CENTER);
                    clipLabel.setWrapText(true);

                    clipLabel.setStyle(
                            "-fx-text-fill: white;" +
                                    "-fx-background-color: #343B55;" +
                                    "-fx-background-radius: 7px;" +
                                    "-fx-padding: 5px;" +
                                    "-fx-font-size: 10px;"
                    );

                    clipLabel.setOnMouseClicked(e -> {
                        enterTimelineMode();
                        timelineClipSelector.setValue(clip);
                        double previewAt = Math.max(clip.getStartTime(),
                                Math.min(clip.getEndTime() - 0.01, timelinePlayheadSlider.getValue()));
                        timelinePlayheadSlider.setValue(previewAt);
                        updateTimelinePreview(previewAt, timelineIsPlaying);
                    });

                    clipsPane.getChildren().add(clipLabel);
                }
            }

            VBox trackContent = new VBox(5, enabledCheck, clipsPane);
            HBox.setHgrow(trackContent, Priority.ALWAYS);

            HBox trackRow = new HBox(
                    12,
                    trackName,
                    trackContent
            );

            trackRow.setAlignment(Pos.CENTER_LEFT);
            trackRow.setPadding(new Insets(9));
            trackRow.setStyle(
                    "-fx-background-color: #191C28;" +
                            "-fx-background-radius: 8px;"
            );

            timelineContainer.getChildren().add(trackRow);
        }

        refreshCompositionTree();
        updateTimelineRange();
    }

    private void refreshCompositionTree() {
        if (compositionTree == null) return;
        compositionTreeClipItems.clear();

        TreeItem<String> rootItem = new TreeItem<>("Media Composition");
        rootItem.setExpanded(true);
        TreeItem<String> sceneItem = new TreeItem<>("Scene");
        sceneItem.setExpanded(true);
        rootItem.getChildren().add(sceneItem);

        String[][] tracks = {
                {"VIDEO", "Video Track", "Video Layer"},
                {"IMAGE", "Image Track", "Image Layer"},
                {"AUDIO", "Audio Track", "Audio Layer"},
                {"TEXT", "Text Track", "Text Layer"}
        };

        for (String[] trackInfo : tracks) {
            Layer layer = timelineLayers.get(trackInfo[0]);
            if (layer == null) continue;
            TreeItem<String> trackItem = new TreeItem<>(trackInfo[1]);
            trackItem.setExpanded(true);
            TreeItem<String> layerItem = new TreeItem<>(
                    trackInfo[2] + (layer.isEnabled() ? " (Enabled)" : " (Disabled)")
            );
            layerItem.setExpanded(true);
            trackItem.getChildren().add(layerItem);

            timelineClipLayers.entrySet().stream()
                    .filter(entry -> entry.getValue() == layer)
                    .map(Map.Entry::getKey)
                    .sorted(java.util.Comparator.comparingDouble(Clip::getStartTime))
                    .forEach(clip -> {
                        TreeItem<String> clipItem = new TreeItem<>(
                                clip.getName() + " [" + formatTimelineTime(clip.getStartTime())
                                        + " - " + formatTimelineTime(clip.getEndTime()) + "]"
                        );
                        layerItem.getChildren().add(clipItem);
                        compositionTreeClipItems.put(clip, clipItem);
                    });
            sceneItem.getChildren().add(trackItem);
        }
        compositionTree.setRoot(rootItem);
        Clip selectedClip = timelineClipSelector == null ? null : timelineClipSelector.getValue();
        if (selectedClip != null && compositionTreeClipItems.containsKey(selectedClip)) {
            syncingTreeAndTimeline = true;
            compositionTree.getSelectionModel().select(compositionTreeClipItems.get(selectedClip));
            syncingTreeAndTimeline = false;
        }
    }

    private String formatTimelineTime(double seconds) {
        int minutes = (int) (seconds / 60.0);
        double remaining = seconds - minutes * 60.0;
        return String.format("%02d:%04.1f", minutes, remaining);
    }

    private void updateTimelineRange() {
        if (timelinePlayheadSlider == null || timelineClipLayers.isEmpty()) {
            if (timelinePlayheadSlider != null) {
                timelinePlayheadSlider.setMin(0);
                timelinePlayheadSlider.setMax(1);
                timelinePlayheadSlider.setDisable(true);
            }
            if (activeMediaPlayer == null) setSharedPlaybackEnabled(false);
            return;
        }
        double end = timelineClipLayers.keySet().stream()
                .mapToDouble(Clip::getEndTime).max().orElse(1.0);
        double max = Math.max(1.0, end);
        timelinePlayheadSlider.setMax(max);
        timelinePlayheadSlider.setDisable(false);
        setSharedPlaybackEnabled(true);
        if (timelinePlayheadSlider.getValue() > max) timelinePlayheadSlider.setValue(max);
    }

    private List<Clip> getActiveTimelineClips(double time, String type) {
        Layer layer = timelineLayers.get(type);
        if (layer == null || !layer.isEnabled()) return List.of();
        return timelineClipLayers.entrySet().stream()
                .filter(entry -> entry.getValue() == layer)
                .map(Map.Entry::getKey)
                .filter(clip -> time >= clip.getStartTime() && time < clip.getEndTime())
                .sorted(java.util.Comparator.comparingDouble(Clip::getStartTime))
                .toList();
    }

    private void updateTimelinePreview(double time, boolean shouldPlay) {
        if (editorPreviewPane == null) return;

        Clip videoClip = getActiveTimelineClips(time, "VIDEO").stream().findFirst().orElse(null);
        Clip imageClip = getActiveTimelineClips(time, "IMAGE").stream().findFirst().orElse(null);
        Clip audioClip = getActiveTimelineClips(time, "AUDIO").stream().findFirst().orElse(null);
        Clip textClip = getActiveTimelineClips(time, "TEXT").stream().findFirst().orElse(null);

        if (videoClip != null) {
            showTimelineVideo(videoClip, time - videoClip.getStartTime(), shouldPlay);
        } else {
            stopTimelineVideo();
            if (imageClip != null) {
                try {
                    Image image = new Image(new File(imageClip.getAsset().getFilePath()).toURI().toString(),
                            750, 430, true, true);
                    editorPreview.setImage(image);
                    editorPreviewPane.getChildren().setAll(editorPreview);
                } catch (Exception ex) {
                    editorStatus.setText("Image preview error: " + ex.getMessage());
                }
            } else if (textClip != null) {
                editorPreview.setImage(null);
                Label textPreview = new Label(textClip.getName());
                textPreview.setWrapText(true);
                textPreview.setStyle("-fx-text-fill: " + TEXT + "; -fx-font-size: 26px; -fx-font-weight: bold;");
                editorPreviewPane.getChildren().setAll(textPreview);
            } else {
                editorPreview.setImage(null);
                Label empty = new Label("No active clip at " + formatTimelineTime(time));
                empty.setStyle("-fx-text-fill: " + MUTED + "; -fx-font-size: 16px;");
                editorPreviewPane.getChildren().setAll(empty);
            }
        }

        if (audioClip != null) {
            showTimelineAudio(audioClip, time - audioClip.getStartTime(), shouldPlay);
        } else {
            stopTimelineAudio();
        }
        if (editorStatus != null) {
            editorStatus.setText("Timeline preview: " + formatTimelineTime(time)
                    + (videoClip != null ? " • " + videoClip.getName() : "")
                    + (imageClip != null && videoClip == null ? " • " + imageClip.getName() : ""));
        }
    }

    private void showTimelineVideo(Clip clip, double offset, boolean shouldPlay) {
        if (timelineVideoClip != clip || timelineVideoPlayer == null) {
            stopTimelineVideo();
            try {
                Media media = new Media(new File(clip.getAsset().getFilePath()).toURI().toString());
                MediaPlayer player = new MediaPlayer(media);
                timelineVideoPlayer = player;
                timelineVideoClip = clip;
                MediaView view = new MediaView(player);
                view.setPreserveRatio(true);
                view.setFitWidth(750);
                view.setFitHeight(430);
                editorPreviewPane.getChildren().setAll(view);
                player.setOnReady(() -> {
                    double target = Math.max(0, offset);
                    if (player.getTotalDuration() != null && !player.getTotalDuration().isUnknown()) {
                        target = Math.min(target, Math.max(0, player.getTotalDuration().toSeconds() - 0.05));
                    }
                    player.seek(Duration.seconds(target));
                    if (shouldPlay) player.play();
                });
                player.setOnError(() -> {
                    if (editorStatus != null && player.getError() != null)
                        editorStatus.setText("Timeline video error: " + player.getError().getMessage());
                });
            } catch (Exception ex) {
                editorStatus.setText("Unable to preview timeline video: " + ex.getMessage());
            }
        } else if (timelineVideoPlayer.getStatus() != MediaPlayer.Status.DISPOSED
                && timelineVideoPlayer.getStatus() != MediaPlayer.Status.HALTED) {
            if (!shouldPlay) timelineVideoPlayer.seek(Duration.seconds(Math.max(0, offset)));
            if (shouldPlay) timelineVideoPlayer.play(); else timelineVideoPlayer.pause();
        }
    }

    private void showTimelineAudio(Clip clip, double offset, boolean shouldPlay) {
        if (timelineAudioClip != clip || timelineAudioPlayer == null) {
            stopTimelineAudio();
            try {
                Media media = new Media(new File(clip.getAsset().getFilePath()).toURI().toString());
                MediaPlayer player = new MediaPlayer(media);
                timelineAudioPlayer = player;
                timelineAudioClip = clip;
                player.setVolume(editorVolumeSlider == null ? 0.7 : editorVolumeSlider.getValue());
                player.setOnReady(() -> {
                    double target = Math.max(0, offset);
                    if (player.getTotalDuration() != null && !player.getTotalDuration().isUnknown()) {
                        target = Math.min(target, Math.max(0, player.getTotalDuration().toSeconds() - 0.05));
                    }
                    player.seek(Duration.seconds(target));
                    if (shouldPlay) player.play();
                });
                player.setOnError(() -> {
                    if (editorStatus != null && player.getError() != null)
                        editorStatus.setText("Timeline audio error: " + player.getError().getMessage());
                });
            } catch (Exception ex) {
                editorStatus.setText("Unable to preview timeline audio: " + ex.getMessage());
            }
        } else if (timelineAudioPlayer.getStatus() != MediaPlayer.Status.DISPOSED
                && timelineAudioPlayer.getStatus() != MediaPlayer.Status.HALTED) {
            if (!shouldPlay) timelineAudioPlayer.seek(Duration.seconds(Math.max(0, offset)));
            if (shouldPlay) timelineAudioPlayer.play(); else timelineAudioPlayer.pause();
        }
    }

    private void stopTimelineVideo() {
        if (timelineVideoPlayer != null) {
            timelineVideoPlayer.stop();
            timelineVideoPlayer.dispose();
            timelineVideoPlayer = null;
        }
        timelineVideoClip = null;
    }

    private void stopTimelineAudio() {
        if (timelineAudioPlayer != null) {
            timelineAudioPlayer.stop();
            timelineAudioPlayer.dispose();
            timelineAudioPlayer = null;
        }
        timelineAudioClip = null;
    }

    private void disposeTimelinePlayers() {
        stopTimelineVideo();
        stopTimelineAudio();
    }

    private void startTimelinePlayback() {
        enterTimelineMode();
        if (timelineClipLayers.isEmpty() || timelinePlayheadSlider == null) {
            showAlert("Empty Timeline", "Add media to the timeline before playing it.");
            return;
        }
        double end = timelineClipLayers.keySet().stream().mapToDouble(Clip::getEndTime).max().orElse(0);
        if (timelinePlayheadSlider.getValue() >= end) timelinePlayheadSlider.setValue(0);
        timelineIsPlaying = true;
        updateTimelinePreview(timelinePlayheadSlider.getValue(), true);
        if (timelinePlaybackClock != null) timelinePlaybackClock.stop();
        timelinePlaybackClock = new Timeline(new KeyFrame(Duration.millis(40), event -> {
            double next = timelinePlayheadSlider.getValue() + 0.04;
            if (next >= end) {
                timelinePlayheadSlider.setValue(end);
                pauseTimelinePlayback();
                updateTimelinePreview(end, false);
                return;
            }
            timelinePlayheadSlider.setValue(next);
            updateTimelinePreview(next, true);
        }));
        timelinePlaybackClock.setCycleCount(Timeline.INDEFINITE);
        timelinePlaybackClock.play();
    }

    private void pauseTimelinePlayback() {
        timelineIsPlaying = false;
        if (timelinePlaybackClock != null) timelinePlaybackClock.stop();
        if (timelineVideoPlayer != null) timelineVideoPlayer.pause();
        if (timelineAudioPlayer != null) timelineAudioPlayer.pause();
    }

    private void stopTimelinePlayback() {
        pauseTimelinePlayback();
        if (timelinePlayheadSlider != null) timelinePlayheadSlider.setValue(0);
    }

    private void resetTimelinePlayback() {
        stopTimelinePlayback();
        updateTimelinePreview(0, false);
    }

    private boolean requireEditorImage() {
        if (activeEditor == null) {
            showAlert("No Image Selected", "Import an image before using editing tools.");
            return false;
        }
        return true;
    }

    private void refreshEditorPreview() {
        if (activeEditor == null || editorPreview == null) return;

        try {
            var rendered = imageRenderer.render(
                    activeEditor.getCurrentMedia()
            );

            ByteArrayOutputStream output = new ByteArrayOutputStream();
            ImageIO.write(rendered, "png", output);

            Image preview = new Image(
                    new ByteArrayInputStream(output.toByteArray())
            );

            editorPreview.setImage(preview);

        } catch (Exception ex) {
            showAlert("Preview Failed", ex.getMessage());
        }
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
