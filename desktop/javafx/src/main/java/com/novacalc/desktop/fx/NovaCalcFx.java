package com.novacalc.desktop.fx;

import com.novacalc.app.math.CalculatorProfile;
import com.novacalc.desktop.SwingLauncher;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Application;
import javafx.embed.swing.SwingNode;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javax.swing.SwingUtilities;
import javax.swing.JPanel;

/**
 * Optional JavaFX integration: embeds the very same painted physical face in a SwingNode.
 * No separate parser, key artwork, or calculator state. OpenJFX SDK 17+ needed.
 * JavaFX packaging / native Linux and Windows run-time checks remain unverified.
 */
public final class NovaCalcFx extends Application {
    private SwingLauncher ui;
    @Override public void start(Stage stage) throws Exception {
        AtomicReference<SwingLauncher> launcher=new AtomicReference<>();
        SwingUtilities.invokeAndWait(()->launcher.set(new SwingLauncher()));
        ui=launcher.get();
        // Swing and JavaFX share ONE surface: face plus any inline mode editor.
        // Detach it from the hidden Swing frame before hosting in SwingNode.
        SwingUtilities.invokeAndWait(()->ui.frame().setContentPane(new JPanel()));
        SwingNode face=new SwingNode();
        face.setContent(ui.desktopSurface());
        VBox root=new VBox(5);
        root.setStyle("-fx-background-color:#1e2226;");
        HBox toolbar=new HBox(8);
        toolbar.setAlignment(Pos.CENTER_LEFT);toolbar.setPadding(new Insets(8));
        Button choose=new Button("Select profile");choose.setOnAction(e->profileCards(stage));
        Button workspace=new Button("Workspace (F5)");workspace.setOnAction(e->SwingUtilities.invokeLater(()->ui.pressKey("WORKSPACE")));
        Button result=new Button("Full result (Ctrl+L)");result.setOnAction(e->SwingUtilities.invokeLater(()->ui.pressKey("LCD")));
        toolbar.getChildren().addAll(choose,workspace,result);
        root.getChildren().addAll(toolbar,face);VBox.setVgrow(face,Priority.ALWAYS);
        Scene scene=new Scene(root,925,950);
        scene.setOnKeyPressed(e->{
            String key=null;
            switch(e.getCode()){
                case ENTER:key="EXE";break;case BACK_SPACE:key="DEL";break;
                case ESCAPE:key="AC";break;case UP:key="UP";break;case DOWN:key="DOWN";break;
                case LEFT:key="LEFT";break;case RIGHT:key="RIGHT";break;
                case F1:key="HOME";break;case F2:key="SHIFT";break;case F3:key="ALPHA";break;
                case F4:key="SETTINGS";break;case F5:key="WORKSPACE";break;
                default:break;
            }
            if(e.isControlDown()&&e.getCode().toString().equals("L"))key="LCD";
            if(key==null&&e.getText()!=null&&e.getText().matches("[0-9.+*/()^\\-]"))key=e.getText();
            if(key!=null){
                final String selectedKey=key;
                SwingUtilities.invokeLater(()->ui.pressKey(selectedKey));e.consume();
            }
        });
        stage.setTitle("NovaCalc Desktop v4.21.1 • JavaFX wrapper / shared Java2D face");
        stage.setMinWidth(760);stage.setMinHeight(740);
        stage.setScene(scene);stage.show();
        profileCards(stage);
    }
    /** Three separate profile cards; Enhanced is distinctly a NovaCalc extension. */
    private void profileCards(Stage owner){
        Stage dialog=new Stage();dialog.initOwner(owner);
        HBox cards=new HBox(9);cards.setPadding(new Insets(14));
        for(CalculatorProfile profile:CalculatorProfile.values()){
            String title=profile==CalculatorProfile.ES?"fx-991ES":
                profile==CalculatorProfile.CW?"fx-991CW":"Enhanced";
            String detail=profile==CalculatorProfile.ES?"8 physical modes":
                profile==CalculatorProfile.CW?"13 apps":"NovaCalc extended tools";
            VBox content=new VBox(9,new Label(title),new Label(detail));
            content.setPadding(new Insets(16));
            Button select=new Button("Use "+title);
            select.setOnAction(e->{
                SwingUtilities.invokeLater(()->{
                    ui.selectProfile(profile);
                });dialog.close();
            });content.getChildren().add(select);cards.getChildren().add(content);
        }
        Scene scene=new Scene(cards);dialog.setScene(scene);dialog.setTitle("Calculator profiles");dialog.show();
    }
    public static void main(String[] args){launch(args);}
}
